package ru.edu.qamid.automation.pages;

import static org.junit.Assert.*;

import androidx.test.uiautomator.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import ru.edu.qamid.automation.support.Screen;

public class NewsFormPage extends Screen {

  public NewsFormPage open() {

    shown("news_save_button");

    return this;
  }

  public NewsFormPage content(String title, String description) {

    fill("news_category_auto_complete", "Объявление");

    fill("news_title_edit_text", title);

    LocalDate date = LocalDate.now();

    click("news_publish_date_edit_text");

    system("datePicker");

    system("button1").click();

    device.wait(Until.gone(By.res("android", "datePicker")), 5000);

    assertEquals(
        date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
        element("news_publish_date_edit_text").getText());

    click("news_publish_time_edit_text");

    system("toggle_mode").click();

    system("input_hour").setText("12");

    system("input_minute").setText("00");

    system("button1").click();

    device.wait(Until.gone(By.res("android", "timePicker")), 5000);

    assertEquals("12:00", element("news_publish_time_edit_text").getText());

    fill("news_description_edit_text", description);

    return this;
  }

  public NewsFormPage replaceText(String title, String description) {

    fill("news_title_edit_text", title);

    fill("news_description_edit_text", description);

    return this;
  }

  public NewsPage save() {
    ru.edu.qamid.automation.support.NewsFixture.markSave(
        element("news_title_edit_text").getText(), true);

    click("news_save_button");

    NewsPage page = new NewsPage();

    page.shown("add_news_image_view");

    return page;
  }

  public void expectContent(String title, String description) {

    assertEquals(title, element("news_title_edit_text").getText());

    assertEquals(description, element("news_description_edit_text").getText());
  }

  public void saveEmptyAndExpectValidation() {
    String attemptedTitle = element("news_title_edit_text").getText();
    ru.edu.qamid.automation.support.NewsFixture.markSave(attemptedTitle, true);

    try {

      androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
          .getUiAutomation()
          .executeAndWaitForEvent(
              () -> element("news_save_button").click(),
              event ->
                  event.getEventType()
                          == android.view.accessibility.AccessibilityEvent
                              .TYPE_NOTIFICATION_STATE_CHANGED
                      && event.getText().toString().contains("Заполните пустые поля"),
              5000);

    } catch (java.util.concurrent.TimeoutException error) {

      throw new AssertionError("Empty-field validation message missing", error);
    }

    shown("news_save_button");
    ru.edu.qamid.automation.support.NewsFixture.markSave(attemptedTitle, false);
  }

  public void cancel() {

    click("news_cancel_button");

    UiObject2 ok = device.wait(Until.findObject(By.res("android", "button1")), 5000);

    assertNotNull(ok);

    ok.click();

    shown("add_news_image_view");
  }

  public NewsFormPage text(String category, String title, String description) {

    fill("news_category_auto_complete", category);
    fill("news_title_edit_text", title);
    fill("news_description_edit_text", description);
    return this;
  }

  public NewsFormPage dateToday() {

    click("news_publish_date_edit_text");
    system("datePicker");
    system("button1").click();

    assertTrue(device.wait(Until.gone(By.res("android", "datePicker")), 5000));

    assertEquals(
        LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
        element("news_publish_date_edit_text").getText());
    return this;
  }

  public NewsFormPage timeNoon() {

    click("news_publish_time_edit_text");
    system("toggle_mode").click();
    system("input_hour").setText("12");
    system("input_minute").setText("00");
    system("button1").click();

    assertTrue(device.wait(Until.gone(By.res("android", "timePicker")), 5000));
    assertEquals("12:00", element("news_publish_time_edit_text").getText());
    return this;
  }

  public NewsFormPage clearField(String field) {
    fill("news_" + field + "_" + (field.equals("category") ? "auto_complete" : "edit_text"), "");
    return this;
  }

  public void expectEmpty(String field) {

    String id = "news_" + field + "_" + (field.equals("category") ? "auto_complete" : "edit_text");

    androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withId(
                androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
                    .getTargetContext()
                    .getResources()
                    .getIdentifier(id, "id", "ru.edu.qamid")))
        .check(
            (view, error) -> {
              if (error != null) throw error;
              assertEquals("", ((android.widget.EditText) view).getText().toString());
            });
  }

  public void expectNewForm() {

    for (String field :
        new String[] {"category", "title", "publish_date", "publish_time", "description"})
      expectEmpty(field);

    UiObject2 active = element("news_active_switch");
    assertTrue(active.isChecked());
    assertFalse(active.isEnabled());
  }

  public NewsFormPage category(String name) {

    io.qameta.allure.kotlin.Allure.step("Select category: " + name);
    click("text_input_end_icon");

    UiObject2 option =
        device.wait(Until.findObject(By.clazz("android.widget.TextView").text(name)), 5000);
    assertNotNull("Category option missing", option);
    option.click();

    assertEquals(name, element("news_category_auto_complete").getText());
    return this;
  }

  public void expectTitle(String title) {
    assertEquals(title, element("news_title_edit_text").getText());
  }

  public NewsFormPage active(boolean expected) {

    UiObject2 control = element("news_active_switch");
    if (control.isChecked() != expected) control.click();
    assertEquals(expected, element("news_active_switch").isChecked());
    return this;
  }

  public void expectActive(boolean expected) {
    assertEquals(expected, element("news_active_switch").isChecked());
  }

  public void dismissCancelAndExpectContent(String title, String description) {

    click("news_cancel_button");
    system("button2").click();
    expectContent(title, description);
  }

  public void systemBack() {
    io.qameta.allure.kotlin.Allure.step("System Back from unsaved form");
    device.pressBack();
  }

  public void expectAllContent(String title, String description) {
    checkText("news_category_auto_complete", "Объявление");
    checkText("news_title_edit_text", title);
    checkText("news_description_edit_text", description);

    checkText(
        "news_publish_date_edit_text",
        LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
    checkText("news_publish_time_edit_text", "12:00");
    androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withId(
                ru.edu.qamid.R.id.news_active_switch))
        .check(
            androidx.test.espresso.assertion.ViewAssertions.matches(
                androidx.test.espresso.matcher.ViewMatchers.isChecked()));
  }

  private void checkText(String id, String text) {
    int resource =
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
            .getTargetContext()
            .getResources()
            .getIdentifier(id, "id", "ru.edu.qamid");

    androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withId(resource))
        .check(
            androidx.test.espresso.assertion.ViewAssertions.matches(
                androidx.test.espresso.matcher.ViewMatchers.withText(text)));
  }

  public void saveOfflineAndExpectError() {
    io.qameta.allure.kotlin.Allure.step("Save while offline and verify the error");
    try {
      androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
          .getUiAutomation()
          .executeAndWaitForEvent(
              () -> element("news_save_button").click(),
              event ->
                  event.getEventType()
                          == android.view.accessibility.AccessibilityEvent
                              .TYPE_NOTIFICATION_STATE_CHANGED
                      && event
                          .getText()
                          .toString()
                          .contains("Сохранение не удалось. Попробуйте позднее."),
              10000);
    } catch (java.util.concurrent.TimeoutException error) {
      throw new AssertionError("Save error message missing", error);
    }
    shown("news_save_button");
  }
}
