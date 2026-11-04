package ru.edu.qamid.automation;

import io.qameta.allure.android.runners.AllureAndroidJUnit4;
import io.qameta.allure.kotlin.*;
import io.qameta.allure.kotlin.junit4.DisplayName;
import org.junit.Test;
import org.junit.runner.RunWith;
import ru.edu.qamid.automation.pages.*;
import ru.edu.qamid.automation.support.BaseTest;

@RunWith(AllureAndroidJUnit4.class)
@Epic("Mobile hospice")
@Feature("News management")
public class NewsTest extends BaseTest {

  @Test
  @DisplayName("TC-023: empty news cannot be saved")
  @Description("Verify: TC-023: empty news cannot be saved")
  public void emptyNewsCannotBeSaved() {

    login();

    new HomePage().open().news().panel().create().saveEmptyAndExpectValidation();
  }

  @Test
  @DisplayName("TC-033: created news retains content")
  @Description("Verify: TC-033: created news retains content")
  public void createdNewsRetainsContent() {

    login();

    String title = ownNewsTitle();

    String description = "Own test article";

    NewsPage panel = new HomePage().open().news().panel();

    panel.create().content(title, description).save();

    panel.edit(title).expectContent(title, description);

    new NewsFormPage().cancel();

    panel.expectArticle(title);
  }

  @Test
  @DisplayName("TC-034: edited news retains changed content")
  @Description("Verify: TC-034: edited news retains changed content")
  public void editedNewsRetainsContent() {

    login();

    String original = ownNewsTitle();

    String edited = original + "-edited";

    NewsPage panel = new HomePage().open().news().panel();

    panel.create().content(original, "Original description").save();

    panel.edit(original).replaceText(edited, "Updated description").save();

    panel.edit(edited).expectContent(edited, "Updated description");

    new NewsFormPage().cancel();

    panel.expectArticle(edited);
  }

  @Test
  @DisplayName("Creation date matches the device date")
  @Link(
      name = "BUG-003",
      url = "https://github.com/buslaevamariya11-dotcom/fmh-diploma_MB/issues/3",
      type = "issue")
  @Description("A newly created article must show today's date in the management panel")
  public void creationDateMatchesToday() {

    login();

    String title = ownNewsTitle();

    NewsPage panel = new HomePage().open().news().panel();

    panel.create().content(title, "Creation date regression").save();

    panel.expectCreationDate(
        title,
        java.time.LocalDate.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")));
  }
}
