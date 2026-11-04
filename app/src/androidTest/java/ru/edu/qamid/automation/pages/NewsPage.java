package ru.edu.qamid.automation.pages;

import static org.junit.Assert.*;

import androidx.test.uiautomator.*;
import io.qameta.allure.kotlin.Allure;
import ru.edu.qamid.automation.support.Screen;

public class NewsPage extends Screen {

  public NewsPage open() {

    shown("news_edit_button");

    return this;
  }

  public NewsPage panel() {

    click("news_edit_button");

    shown("add_news_image_view");

    return this;
  }

  public NewsFormPage create() {

    click("add_news_image_view");

    return new NewsFormPage().open();
  }

  private UiObject2 title(String text) {
    awaitRows(
        list -> list.stream().anyMatch(row -> row.title.equals(text)),
        "Own article not loaded: " + text);
    // A partly visible title does not make the card's edit/delete controls visible.
    // Position the whole RecyclerView item before looking up its descendants.
    androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withId(
                ru.edu.qamid.R.id.news_list_recycler_view))
        .perform(
            androidx.test.espresso.contrib.RecyclerViewActions.scrollTo(
                androidx.test.espresso.matcher.ViewMatchers.hasDescendant(
                    androidx.test.espresso.matcher.ViewMatchers.withText(text))));
    return device.wait(
        Until.findObject(By.res("ru.edu.qamid", "news_item_title_text_view").text(text)), 5000);
  }

  public void expectArticle(String text) {

    assertNotNull("Missing article: " + text, title(text));
  }

  public NewsFormPage edit(String text) {

    Allure.step("Edit own article: " + text);

    UiObject2 node = title(text);

    assertNotNull("Own article unavailable", node);

    node.getParent().findObject(By.res("ru.edu.qamid", "news_item_edit_image_view")).click();

    return new NewsFormPage().open();
  }

  public void expectCreationDate(String text, String date) {

    UiObject2 node = title(text);

    assertNotNull("Own article unavailable", node);

    assertEquals(
        "Creation date differs from device date",
        date,
        node.getParent()
            .findObject(By.res("ru.edu.qamid", "news_item_create_date_text_view"))
            .getText());
  }

  public void delete(String text) {

    Allure.step("Delete own article: " + text);

    UiObject2 node = title(text);

    assertNotNull("Own article unavailable", node);

    node.getParent().findObject(By.res("ru.edu.qamid", "news_item_delete_image_view")).click();

    UiObject2 ok = device.wait(Until.findObject(By.res("android", "button1")), 5000);

    assertNotNull(ok);

    ok.click();

    assertTrue("Article not deleted", device.wait(Until.gone(By.text(text)), 15000));
  }

  public static final class Row {

    public final int id, category;
    public final long date;
    public final boolean active;
    public final String title, description;

    Row(int id, int category, long date, boolean active, String title, String description) {
      this.id = id;
      this.category = category;
      this.date = date;
      this.active = active;
      this.title = title;
      this.description = description;
    }
  }

  public java.util.List<Row> rows() {

    java.util.List<Row> result = new java.util.ArrayList<>();

    androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withId(
                ru.edu.qamid.R.id.news_list_recycler_view))
        .check(
            (view, error) -> {
              if (error != null) throw error;

              androidx.recyclerview.widget.ListAdapter<?, ?> adapter =
                  (androidx.recyclerview.widget.ListAdapter<?, ?>)
                      ((androidx.recyclerview.widget.RecyclerView) view).getAdapter();

              for (Object item : adapter.getCurrentList()) {

                if (item instanceof ru.edu.qamid.ui.viewdata.NewsViewData) {

                  ru.edu.qamid.ui.viewdata.NewsViewData n =
                      (ru.edu.qamid.ui.viewdata.NewsViewData) item;

                  result.add(
                      new Row(
                          n.getId(),
                          n.getCategory().getId(),
                          n.getPublishDate(),
                          n.getPublishEnabled(),
                          n.getTitle(),
                          n.getDescription()));

                } else {

                  ru.edu.qamid.dto.NewsWithCategory value =
                      (ru.edu.qamid.dto.NewsWithCategory) item;
                  ru.edu.qamid.dto.News n = value.getNewsItem();

                  result.add(
                      new Row(
                          n.getId(),
                          value.getCategory().getId(),
                          n.getPublishDate(),
                          n.getPublishEnabled(),
                          n.getTitle(),
                          n.getDescription()));
                }
              }
            });
    return result;
  }

  private void awaitRows(
      java.util.function.Predicate<java.util.List<Row>> condition, String message) {

    Boolean ready =
        device.wait(
            new Condition<UiDevice, Boolean>() {
              public Boolean apply(UiDevice ignored) {

                try {
                  return condition.test(rows());
                } catch (androidx.test.espresso.NoMatchingViewException | AssertionError notReady) {
                  return false;
                }
              }
            },
            20000);
    assertTrue(message, Boolean.TRUE.equals(ready));
  }

  public java.util.List<Row> loaded(String... titles) {

    awaitRows(
        list ->
            (titles.length > 0 || !list.isEmpty())
                && java.util.Arrays.stream(titles)
                    .allMatch(title -> list.stream().anyMatch(row -> row.title.equals(title))),
        "Fixture articles not loaded");
    return rows();
  }

  public FilterPage filter() {
    boolean panel = device.hasObject(By.res("ru.edu.qamid", "add_news_image_view"));
    click("news_filter_button");
    return new FilterPage(panel).open();
  }

  public void expectIds(java.util.Set<Integer> expected) {

    awaitRows(list -> ids(list).equals(expected), "Filtered IDs differ from expected set");
    assertEquals(expected, ids(rows()));
  }

  public static java.util.Set<Integer> ids(java.util.List<Row> rows) {

    java.util.Set<Integer> result = new java.util.TreeSet<>();
    for (Row row : rows) result.add(row.id);
    return result;
  }

  public void expectCategory(int category, java.util.Set<Integer> expected) {
    expectIds(expected);
    assertTrue(rows().stream().allMatch(row -> row.category == category));
  }

  public void expectStatus(boolean active, java.util.Set<Integer> expected) {
    expectIds(expected);
    assertFalse("Controlled result must be nonempty", rows().isEmpty());
    assertTrue(rows().stream().allMatch(row -> row.active == active));
  }

  public void expectAbsent(String title) {
    awaitRows(
        list -> list.stream().noneMatch(row -> row.title.equals(title)),
        "Unexpected article: " + title);
    assertFalse(rows().stream().anyMatch(row -> row.title.equals(title)));
  }

  public void expectEmpty() {
    expectIds(java.util.Collections.emptySet());
  }

  public void expectNoPlaceholder() {
    assertFalse(
        "Empty-state placeholder remains",
        device.hasObject(By.res("ru.edu.qamid", "control_panel_empty_news_list_text_view")));
  }

  public void sortBothWays() {

    java.util.List<Row> baseline = rows();
    assertTrue(
        "At least two distinct dates required",
        baseline.stream().map(row -> row.date).distinct().count() > 1);

    java.util.List<Integer> original = new java.util.ArrayList<>();
    for (Row row : baseline) original.add(row.id);

    java.util.List<Integer> reverse = new java.util.ArrayList<>(original);
    java.util.Collections.reverse(reverse);

    click("news_sort_button");
    awaitRows(list -> orderedIds(list).equals(reverse), "First sort did not reverse all rows");
    assertEquals(reverse, orderedIds(rows()));

    click("news_sort_button");
    awaitRows(list -> orderedIds(list).equals(original), "Second sort did not restore all rows");
    assertEquals(original, orderedIds(rows()));
  }

  private java.util.List<Integer> orderedIds(java.util.List<Row> rows) {
    java.util.List<Integer> ids = new java.util.ArrayList<>();
    for (Row row : rows) ids.add(row.id);
    return ids;
  }

  public void expandAndCollapse(String text, String description) {

    UiObject2 node = title(text);
    assertNotNull(node);
    node.click();
    UiObject2 expanded =
        device.wait(
            Until.findObject(
                By.res("ru.edu.qamid", "news_item_description_text_view").text(description)),
            5000);
    assertNotNull("Article description missing", expanded);

    title(text).click();
    assertTrue(
        device.wait(
            Until.gone(By.res("ru.edu.qamid", "news_item_description_text_view").text(description)),
            5000));
  }

  public void cancelDelete(String text) {

    UiObject2 node = title(text);
    assertNotNull(node);
    node.getParent().findObject(By.res("ru.edu.qamid", "news_item_delete_image_view")).click();

    assertTrue(system("message").getText().contains("удалить"));
    system("button2").click();
    expectArticle(text);
  }

  public void expectPanel() {
    shown("add_news_image_view");
    shown("news_filter_button");
    shown("news_sort_button");
  }

  public void refresh() {
    Allure.step("Pull down to refresh news");
    UiObject2 list = element("news_list_recycler_view");
    for (int i = 0; i < 15 && list.scroll(Direction.UP, 1f); i++) {}
    android.graphics.Rect bounds = list.getVisibleBounds();
    device.swipe(
        bounds.centerX(),
        bounds.top + Math.min(40, bounds.height() / 5),
        bounds.centerX(),
        Math.min(device.getDisplayHeight() - 150, bounds.bottom - 20),
        30);
  }

  public java.util.List<Integer> publicIds() {
    loaded();
    return orderedIds(rows());
  }

  public void expectEmptyPlaceholder() {
    shown("control_panel_news_retry_material_button");
    assertEquals(
        "Здесь пока ничего нет…", element("control_panel_empty_news_list_text_view").getText());
  }
}
