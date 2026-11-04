package ru.edu.qamid.automation.support;

import android.content.Context;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.*;
import ru.edu.qamid.BuildConfig;

public final class NewsFixture {

  private final String prefix;

  private Integer seededId;
  private Long publicationDate;
  private boolean saveAttempted;
  private static final java.util.Map<String, NewsFixture> REGISTRY =
      new java.util.concurrent.ConcurrentHashMap<>();

  public static void markSave(String title, boolean attempted) {
    for (NewsFixture fixture : REGISTRY.values())
      if (title.equals(fixture.prefix) || title.equals(fixture.prefix + "-edited"))
        fixture.saveAttempted = attempted;
  }

  public NewsFixture(String prefix) {

    if (!prefix.matches("DIPLOMA-[0-9a-f-]{36}"))
      throw new IllegalArgumentException("Unique test prefix required");

    this.prefix = prefix;
    REGISTRY.put(prefix, this);
  }

  private HttpURLConnection request(String path, String method) throws IOException {

    Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

    String token = context.getSharedPreferences("auth", 0).getString("access", null);

    if (token == null) throw new IOException("Cleanup requires authenticated session");

    HttpURLConnection connection =
        (HttpURLConnection) new URL(BuildConfig.BASE_URL + path).openConnection();

    connection.setConnectTimeout(15000);

    connection.setReadTimeout(15000);

    connection.setRequestMethod(method);

    connection.setRequestProperty("Authorization", token);

    return connection;
  }

  public String title() {
    return prefix;
  }

  public void seed(int category, boolean active, long publishDate) throws Exception {

    io.qameta.allure.kotlin.Allure.step("Prepare own fixture: " + prefix);

    Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();

    ru.edu.qamid.dto.User user =
        dagger.hilt.EntryPoints.get(
                context.getApplicationContext(), ru.edu.qamid.testing.AuthEntryPoint.class)
            .users()
            .getCurrentUser();

    JSONObject body =
        new JSONObject()
            .put("newsCategoryId", category)
            .put("title", prefix)
            .put("description", "Fixture description: " + prefix)
            .put("creatorId", user.getId())
            .put("creatorName", user.getLastName())
            .put("createDate", java.time.Instant.now().getEpochSecond())
            .put("publishDate", publishDate)
            .put("publishEnabled", active);

    HttpURLConnection connection = request("news", "POST");
    connection.setDoOutput(true);
    connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

    try {

      try (OutputStream out = connection.getOutputStream()) {
        out.write(body.toString().getBytes(StandardCharsets.UTF_8));
      }

      int code = connection.getResponseCode();
      if (code < 200 || code >= 300) throw new IOException("Fixture creation failed: HTTP " + code);

      try (InputStream in = connection.getInputStream()) {
        JSONObject saved = new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        org.junit.Assert.assertEquals(prefix, saved.getString("title"));
        seededId = saved.getInt("id");
        publicationDate = publishDate;
        org.junit.Assert.assertEquals(
            "Fixture active status differs", active, saved.getBoolean("publishEnabled"));
        org.junit.Assert.assertEquals(
            "Fixture category differs", category, saved.getInt("newsCategoryId"));
        org.junit.Assert.assertEquals(
            "Fixture publication time differs", publishDate, saved.getLong("publishDate"));
      }

    } finally {
      connection.disconnect();
    }
  }

  public boolean exists() throws Exception {
    return count() > 0;
  }

  public int count() throws Exception {
    Long cutoff = publicationDate;
    if (cutoff == null) cutoff = cachedOwnPublicationDate();
    java.util.Set<Integer> matching = new java.util.HashSet<>();
    for (int page = 1, total = 1; page <= total; page++) {
      // The application's API uses publishDate=false for descending publication order.
      HttpURLConnection connection = request("news?pages=" + page + "&publishDate=false", "GET");
      JSONObject body;
      try {
        if (connection.getResponseCode() != 200)
          throw new IOException("Cannot count owned fixture");
        try (InputStream in = connection.getInputStream()) {
          body = new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
      } finally {
        connection.disconnect();
      }
      total = body.getInt("pages");
      JSONArray items = body.getJSONArray("elements");
      if (items.length() == 0) break;
      long oldest = Long.MAX_VALUE;
      for (int i = 0; i < items.length(); i++) {
        JSONObject item = items.getJSONObject(i);
        oldest = Math.min(oldest, item.getLong("publishDate"));
        if (prefix.equals(item.getString("title"))) matching.add(item.getInt("id"));
      }
      // A retry uses the same asserted date/time. Read past that timestamp bucket,
      // including the next page at ties, rather than assuming a first-page match.
      if (cutoff != null && oldest < cutoff) break;
    }
    return matching.size();
  }

  private Long cachedOwnPublicationDate() {
    android.content.Context context =
        InstrumentationRegistry.getInstrumentation().getTargetContext();
    java.io.File file = context.getDatabasePath("app.db");
    if (!file.exists()) return null;
    try (android.database.sqlite.SQLiteDatabase db =
            android.database.sqlite.SQLiteDatabase.openDatabase(
                file.getAbsolutePath(),
                null,
                android.database.sqlite.SQLiteDatabase.OPEN_READONLY);
        android.database.Cursor cursor =
            db.rawQuery(
                "SELECT publishDate FROM NewsEntity WHERE title = ? OR title = ?",
                new String[] {prefix, prefix + "-edited"})) {
      return cursor.moveToFirst() ? cursor.getLong(0) : null;
    }
  }

  private Integer cachedOwnId() {
    android.content.Context context =
        InstrumentationRegistry.getInstrumentation().getTargetContext();
    java.io.File file = context.getDatabasePath("app.db");
    if (!file.exists()) return null;
    try (android.database.sqlite.SQLiteDatabase db =
            android.database.sqlite.SQLiteDatabase.openDatabase(
                file.getAbsolutePath(),
                null,
                android.database.sqlite.SQLiteDatabase.OPEN_READONLY);
        android.database.Cursor cursor =
            db.rawQuery(
                "SELECT id FROM NewsEntity WHERE title = ? OR title = ?",
                new String[] {prefix, prefix + "-edited"})) {
      return cursor.moveToFirst() ? cursor.getInt(0) : null;
    }
  }

  private void deleteOwnedId(int id) throws Exception {
    HttpURLConnection deletion = request("news/" + id, "DELETE");
    try {
      int code = deletion.getResponseCode();
      if ((code < 200 || code >= 300) && code != 404)
        throw new IOException("Own fixture cleanup failed: HTTP " + code);
    } finally {
      deletion.disconnect();
    }
  }

  public void cleanup() throws Exception {
    try {
      if (seededId != null) {
        deleteOwnedId(seededId);
        return;
      }
      if (!saveAttempted) return; // A draft never submitted cannot have a server-side ID.
      Integer cached = cachedOwnId();
      if (cached != null) {
        deleteOwnedId(cached);
        return;
      }
      for (int page = 1, total = 1; page <= total; page++) {
        HttpURLConnection connection = request("news?pages=" + page + "&publishDate=false", "GET");
        JSONObject response;
        try {
          if (connection.getResponseCode() != 200)
            throw new IOException("Cannot locate own saved news for cleanup");
          try (InputStream in = connection.getInputStream()) {
            response = new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
          }
        } finally {
          connection.disconnect();
        }
        total = response.getInt("pages");
        JSONArray items = response.getJSONArray("elements");
        if (items.length() == 0) break;
        for (int i = 0; i < items.length(); i++) {
          JSONObject item = items.getJSONObject(i);
          String title = item.getString("title");
          if (title.equals(prefix) || title.equals(prefix + "-edited")) {
            deleteOwnedId(item.getInt("id"));
            return;
          }
        }
      }
    } finally {
      REGISTRY.remove(prefix);
    }
  }
}
