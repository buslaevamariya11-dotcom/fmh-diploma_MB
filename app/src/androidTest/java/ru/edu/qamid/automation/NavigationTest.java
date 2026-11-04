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
@Feature("Navigation and lifecycle")
public class NavigationTest extends BaseTest {

  @Test
  @DisplayName("TC-008: Authenticated session survives activity recreation")
  @Description(
      "Authenticated session survives activity recreation; independent fixture and observable UI"
          + " assertion")
  public void sessionSurvivesActivityRecreation() throws Exception {

    login();
    recreateActivity();
    new HomePage().open();
  }

  @Test
  @DisplayName("TC-011: Mission menu returns to home")
  @Description("Mission menu returns to home; independent fixture and observable UI assertion")
  public void missionMenuReturnsHome() throws Exception {

    login();
    new HomePage().open().mission();
    new HomePage().fromMenu().open();
  }

  @Test
  @DisplayName("TC-012: Main menu opens the news list")
  @Description("Main menu opens the news list; independent fixture and observable UI assertion")
  public void mainMenuOpensNews() throws Exception {

    login();
    new HomePage().open().newsFromMenu().open();
  }

  @Test
  @DisplayName("TC-013: News menu returns to home")
  @Description("News menu returns to home; independent fixture and observable UI assertion")
  public void newsMenuReturnsHome() throws Exception {

    login();
    new HomePage().open().news();
    new HomePage().fromMenu().open();
  }

  @Test
  @DisplayName("TC-014: Sort reverses and restores the complete ordered list")
  @Description(
      "Sort reverses and restores the complete ordered list; independent fixture and observable UI"
          + " assertion")
  public void sortingReversesAndRestoresAllRows() throws Exception {

    login();
    NewsFixture first = seedNewsAt(1, true, java.time.Instant.now().minusSeconds(60));
    NewsFixture second = seedNewsAt(1, true, java.time.Instant.now().minusSeconds(120));
    NewsPage news = new HomePage().open().news();
    news.loaded(first.title(), second.title());
    news.sortBothWays();
  }

  @Test
  @DisplayName("TC-015: News description expands and collapses")
  @Description(
      "News description expands and collapses; independent fixture and observable UI assertion")
  public void newsDescriptionExpandsAndCollapses() throws Exception {

    login();
    NewsFixture fixture = seedNews(1, true, LocalDate.now());
    NewsPage news = new HomePage().open().news();
    news.loaded(fixture.title());
    news.expandAndCollapse(fixture.title(), "Fixture description: " + fixture.title());
  }

  @Test
  @DisplayName("TC-044: Home shows the first three public news in order")
  @Description(
      "Home shows the first three public news in order; independent fixture and observable UI"
          + " assertion")
  public void homeShowsFirstThreePublicNews() throws Exception {

    login();
    HomePage home = new HomePage().open();
    List<Integer> front = home.headlineIds();
    List<Integer> all = home.news().publicIds();
    assertTrue("At least three public articles required", all.size() >= 3);
    assertEquals(all.subList(0, 3), front);
  }

  @Test
  @DisplayName("TC-048: Refresh loads an externally created own record exactly once")
  @Description(
      "Refresh loads an externally created own record exactly once; independent fixture and"
          + " observable UI assertion")
  public void refreshLoadsExternallyCreatedNewsOnce() throws Exception {

    login();
    NewsFixture control = seedNews(1, true, LocalDate.now());
    NewsPage news = new HomePage().open().news();
    news.loaded(control.title());
    NewsFixture fixture = seedNews(1, true, LocalDate.now());
    news.expectAbsent(fixture.title());
    news.refresh();
    List<NewsPage.Row> rows = news.loaded(fixture.title());
    assertEquals(1L, rows.stream().filter(row -> row.title.equals(fixture.title())).count());
  }

  @Test
  @DisplayName("TC-049: Session survives closing and relaunching activity")
  @Description(
      "Session survives closing and relaunching activity; independent fixture and observable UI"
          + " assertion")
  public void sessionSurvivesActivityRelaunch() throws Exception {

    login();
    restartActivity();
    new HomePage().open();
  }

  @Test
  @DisplayName("TC-051: Rotation preserves all draft fields")
  @Description(
      "Rotation preserves all draft fields; independent fixture and observable UI assertion")
  public void rotationPreservesAllDraftFields() throws Exception {

    login();
    String title = ownNewsTitle();
    NewsFormPage form =
        new HomePage().open().news().panel().create().content(title, "Rotation draft");
    rotateLandscape();
    form.expectAllContent(title, "Rotation draft");
    rotateNatural();
    form.expectAllContent(title, "Rotation draft");
  }

  @Test
  @DisplayName("TC-057: System Back does not unexpectedly save a draft")
  @Description(
      "System Back does not unexpectedly save a draft; independent fixture and observable UI"
          + " assertion")
  public void systemBackDoesNotSaveDraft() throws Exception {

    login();
    String title = ownNewsTitle();
    NewsPage panel = new HomePage().open().news().panel();
    panel.create().text("", title, "").systemBack();
    panel.expectPanel();
    panel.expectAbsent(title);
  }

  @Test
  @DisplayName("TC-059: Last quote is readable and list returns to the first quote")
  @Description(
      "Last quote is readable and list returns to the first quote; independent fixture and"
          + " observable UI assertion")
  public void lastQuoteReadableAndFirstReachable() throws Exception {

    login();
    new HomePage().open().mission().scrollLastAndReturnFirst();
  }

  @Test
  @DisplayName("TC-060: Application smoke navigation works on API 36")
  @Description(
      "Application smoke navigation works on API 36; independent fixture and observable UI"
          + " assertion")
  public void api36SmokeNavigation() throws Exception {

    assertEquals(36, android.os.Build.VERSION.SDK_INT);
    login();
    new HomePage().open().news().open();
    new HomePage().fromMenu().mission().expectTitle();
  }
}
