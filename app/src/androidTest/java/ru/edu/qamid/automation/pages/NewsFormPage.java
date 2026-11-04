package ru.edu.qamid.automation.pages;

import static org.junit.Assert.*;

import androidx.test.uiautomator.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import ru.edu.qamid.automation.support.Screen;

public class NewsFormPage extends Screen {
  private UiObject2 system(String id) {
    UiObject2 view = device.wait(Until.findObject(By.res("android", id)), 5000);
    assertNotNull("System dialog element missing: " + id, view);
    return view;
  }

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
  }

  public void cancel() {
    click("news_cancel_button");
    UiObject2 ok = device.wait(Until.findObject(By.res("android", "button1")), 5000);
    assertNotNull(ok);
    ok.click();
    shown("add_news_image_view");
  }
}
