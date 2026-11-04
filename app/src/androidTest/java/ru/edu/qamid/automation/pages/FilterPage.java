package ru.edu.qamid.automation.pages;

import static org.junit.Assert.*;

import androidx.test.uiautomator.*;
import io.qameta.allure.kotlin.Allure;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import ru.edu.qamid.automation.support.Screen;

public class FilterPage extends Screen {

  private final boolean panel;

  public FilterPage(boolean panel) {
    this.panel = panel;
  }

  public FilterPage open() {
    shown("filter_news_apply_button");
    return this;
  }

  public void expectControls() {

    shown("filter_news_category_auto_complete");
    shown("filter_news_date_start_edit_text");
    shown("filter_news_date_end_edit_text");
    shown("filter_news_cancel_button");

    assertEquals(panel, device.hasObject(By.res("ru.edu.qamid", "filter_news_active_check_box")));

    assertEquals(panel, device.hasObject(By.res("ru.edu.qamid", "filter_news_inactive_check_box")));
  }

  public void expectDefaultStatus() {
    assertTrue(panel);
    assertTrue(element("filter_news_active_check_box").isChecked());
    assertTrue(element("filter_news_inactive_check_box").isChecked());
  }

  public FilterPage status(boolean active, boolean inactive) {
    setCheck("filter_news_active_check_box", active);
    setCheck("filter_news_inactive_check_box", inactive);
    return this;
  }

  private void setCheck(String id, boolean state) {
    UiObject2 view = element(id);
    if (view.isChecked() != state) view.click();
    assertEquals(state, element(id).isChecked());
  }

  public FilterPage category(String category) {

    Allure.step("Choose filter category: " + category);
    click("text_input_end_icon");
    UiObject2 item =
        device.wait(Until.findObject(By.clazz("android.widget.TextView").text(category)), 5000);
    assertNotNull(item);
    item.click();
    assertEquals(category, element("filter_news_category_auto_complete").getText());
    return this;
  }

  private FilterPage date(String field, LocalDate date) {

    click("filter_news_date_" + field + "_edit_text");
    system("datePicker");

    // Pick a controlled day through the DatePicker widget on the main thread, without coordinates.

    androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom(
                android.widget.DatePicker.class))
        .inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog())
        .perform(
            androidx.test.espresso.contrib.PickerActions.setDate(
                date.getYear(), date.getMonthValue(), date.getDayOfMonth()));

    system("button1").click();
    assertTrue(device.wait(Until.gone(By.res("android", "datePicker")), 5000));

    assertEquals(
        date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),
        element("filter_news_date_" + field + "_edit_text").getText());
    return this;
  }

  public FilterPage start(LocalDate date) {
    return date("start", date);
  }

  public FilterPage end(LocalDate date) {
    return date("end", date);
  }

  public NewsPage apply() {
    click("filter_news_apply_button");
    awaitToolbar();
    return new NewsPage();
  }

  public NewsPage cancel() {
    click("filter_news_cancel_button");
    awaitToolbar();
    return new NewsPage();
  }

  private void awaitToolbar() {
    shown(panel ? "add_news_image_view" : "news_edit_button");
  }

  public void expectInvalidPeriod() {
    click("filter_news_apply_button");
    assertEquals("Неверно указан период", system("message").getText());
    system("button1").click();
    shown("filter_news_apply_button");
  }
}
