package ru.edu.qamid.automation;

import static org.junit.Assert.*;

import io.qameta.allure.android.runners.AllureAndroidJUnit4;
import io.qameta.allure.kotlin.*;
import io.qameta.allure.kotlin.junit4.DisplayName;
import java.time.*;
import java.util.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import ru.edu.qamid.automation.pages.*;
import ru.edu.qamid.automation.support.*;

@RunWith(AllureAndroidJUnit4.class)
@Epic("Mobile hospice")
@Feature("News form validation")
public class NewsFormTest extends BaseTest {

  @Test
  @DisplayName("TC-022: New form is empty and active switch is locked")
  @Description(
      "New form is empty and active switch is locked; independent fixture and observable UI"
          + " assertion")
  public void newFormHasEmptyFieldsAndLockedActiveState() throws Exception {

    login();
    new HomePage().open().news().panel().create().expectNewForm();
  }

  @Test
  @DisplayName("TC-024: Required category cannot be omitted")
  @Description(
      "Required category cannot be omitted; independent fixture and observable UI assertion")
  public void missingCategoryRejected() throws Exception {

    login();
    NewsFormPage form =
        new HomePage()
            .open()
            .news()
            .panel()
            .create()
            .content(ownNewsTitle(), "Required-field check")
            .clearField("category");
    form.saveEmptyAndExpectValidation();
    form.expectEmpty("category");
  }

  @Test
  @DisplayName("TC-025: Required title cannot be omitted")
  @Description("Required title cannot be omitted; independent fixture and observable UI assertion")
  public void missingTitleRejected() throws Exception {

    login();
    NewsFormPage form =
        new HomePage()
            .open()
            .news()
            .panel()
            .create()
            .content(ownNewsTitle(), "Required-field check")
            .clearField("title");
    form.saveEmptyAndExpectValidation();
    form.expectEmpty("title");
  }

  @Test
  @DisplayName("TC-028: Required description cannot be omitted")
  @Description(
      "Required description cannot be omitted; independent fixture and observable UI assertion")
  public void missingDescriptionRejected() throws Exception {

    login();
    NewsFormPage form =
        new HomePage()
            .open()
            .news()
            .panel()
            .create()
            .content(ownNewsTitle(), "Required-field check")
            .clearField("description");
    form.saveEmptyAndExpectValidation();
    form.expectEmpty("description");
  }

  @Test
  @DisplayName("TC-026: Required publication date cannot be omitted")
  @Description(
      "Required publication date cannot be omitted; independent fixture and observable UI"
          + " assertion")
  public void missingPublicationDateRejected() throws Exception {

    login();
    NewsFormPage form =
        new HomePage()
            .open()
            .news()
            .panel()
            .create()
            .text("Объявление", ownNewsTitle(), "Missing date")
            .timeNoon();
    form.saveEmptyAndExpectValidation();
    form.expectEmpty("publish_date");
  }

  @Test
  @DisplayName("TC-027: Required publication time cannot be omitted")
  @Description(
      "Required publication time cannot be omitted; independent fixture and observable UI"
          + " assertion")
  public void missingPublicationTimeRejected() throws Exception {

    login();
    NewsFormPage form =
        new HomePage()
            .open()
            .news()
            .panel()
            .create()
            .text("Объявление", ownNewsTitle(), "Missing time")
            .dateToday();
    form.saveEmptyAndExpectValidation();
    form.expectEmpty("publish_time");
  }

  @Test
  @DisplayName("TC-029: Category fills an empty title")
  @Description("Category fills an empty title; independent fixture and observable UI assertion")
  public void categoryPopulatesEmptyTitle() throws Exception {

    login();
    NewsFormPage form = new HomePage().open().news().panel().create().category("Объявление");
    form.expectTitle("Объявление");
  }

  @Test
  @DisplayName("TC-030: Changing category preserves a custom title")
  @Description(
      "Changing category preserves a custom title; independent fixture and observable UI assertion")
  public void categoryPreservesCustomTitle() throws Exception {

    login();
    String title = ownNewsTitle();
    NewsFormPage form =
        new HomePage().open().news().panel().create().text("", title, "").category("Объявление");
    form.expectTitle(title);
  }

  @Test
  @DisplayName("TC-031: Confirmed cancellation does not create news")
  @Description(
      "Confirmed cancellation does not create news; independent fixture and observable UI"
          + " assertion")
  public void confirmedCancellationDoesNotSave() throws Exception {

    login();
    String title = ownNewsTitle();
    NewsPage panel = new HomePage().open().news().panel();
    panel.create().content(title, "Cancelled draft").cancel();
    panel.expectAbsent(title);
  }

  @Test
  @DisplayName("TC-032: Dismissing cancellation preserves all draft fields")
  @Description(
      "Dismissing cancellation preserves all draft fields; independent fixture and observable UI"
          + " assertion")
  public void dismissedCancellationPreservesDraft() throws Exception {

    login();
    String title = ownNewsTitle();
    NewsFormPage form =
        new HomePage().open().news().panel().create().content(title, "Preserved draft");
    form.dismissCancelAndExpectContent(title, "Preserved draft");
    form.expectAllContent(title, "Preserved draft");
  }
}
