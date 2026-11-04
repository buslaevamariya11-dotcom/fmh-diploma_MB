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

  public NewsFixture(String prefix) {
    if (!prefix.matches("DIPLOMA-[0-9a-f-]{36}"))
      throw new IllegalArgumentException("Unique test prefix required");
    this.prefix = prefix;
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

  public void cleanup() throws Exception {
    for (int page = 1, total = 1; page <= total; page++) {
      HttpURLConnection connection = request("news?pages=" + page, "GET");
      JSONObject response;
      try {
        if (connection.getResponseCode() != 200)
          throw new IOException("Cannot list own cleanup data");
        try (InputStream in = connection.getInputStream()) {
          response = new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
      } finally {
        connection.disconnect();
      }
      total = response.getInt("pages");
      JSONArray items = response.getJSONArray("elements");
      for (int i = 0; i < items.length(); i++) {
        JSONObject item = items.getJSONObject(i);
        String title = item.getString("title");
        if (title.equals(prefix) || title.equals(prefix + "-edited")) {
          HttpURLConnection deletion = request("news/" + item.getInt("id"), "DELETE");
          try {
            int code = deletion.getResponseCode();
            if (code < 200 || code >= 300)
              throw new IOException("Own news cleanup failed: HTTP " + code);
          } finally {
            deletion.disconnect();
          }
        }
      }
    }
  }
}
