package ru.edu.qamid.automation;

import static org.junit.Assert.*;

import io.qameta.allure.android.runners.AllureAndroidJUnit4;
import io.qameta.allure.kotlin.*;
import io.qameta.allure.kotlin.junit4.DisplayName;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.junit.Test;
import org.junit.runner.RunWith;
import ru.edu.qamid.automation.pages.*;
import ru.edu.qamid.automation.support.*;

@RunWith(AllureAndroidJUnit4.class)
@Epic("Mobile hospice")
@Feature("News filters")
public class NewsFilterTest extends BaseTest {

  private Set<Integer> select(
      List<NewsPage.Row> rows, java.util.function.Predicate<NewsPage.Row> predicate) {
    return rows.stream().filter(predicate).map(row -> row.id).collect(Collectors.toSet());
  }

  @Test
  @DisplayName("TC-016: Public filter shows category and dates without status flags")
  @Description(
      "Public filter shows category and dates without status flags; independent fixture and"
          + " observable UI assertion")
  public void publicFilterHasNoStatusControls() throws Exception {

    login();
    new HomePage().open().news().filter().expectControls();
  }

  @Test
  @DisplayName("TC-017: Cancel filter preserves original news IDs")
  @Description(
      "Cancel filter preserves original news IDs; independent fixture and observable UI assertion")
  public void cancellingFutureFilterPreservesIds() throws Exception {

    login();
    NewsPage news = new HomePage().open().news();
    NewsFixture fixture = seedNews(1, true, LocalDate.now());
    news.refresh();
    List<NewsPage.Row> baseline = news.loaded(fixture.title());
    news.filter()
        .start(LocalDate.now().plusYears(5))
        .end(LocalDate.now().plusYears(5))
        .cancel()
        .expectIds(NewsPage.ids(baseline));
  }

  @Test
  @DisplayName("TC-018: Empty filter preserves all original news IDs")
  @Description(
      "Empty filter preserves all original news IDs; independent fixture and observable UI"
          + " assertion")
  public void emptyFilterPreservesIds() throws Exception {

    login();
    NewsFixture fixture = seedNews(1, true, LocalDate.now());
    NewsPage news = new HomePage().open().news();
    List<NewsPage.Row> baseline = news.loaded(fixture.title());
    news.filter().apply().expectIds(NewsPage.ids(baseline));
  }

  @Test
  @DisplayName("TC-019: Only start date produces invalid-period dialog")
  @Description(
      "Only start date produces invalid-period dialog; independent fixture and observable UI"
          + " assertion")
  public void startOnlyPeriodRejected() throws Exception {

    login();
    new HomePage().open().news().filter().start(LocalDate.now()).expectInvalidPeriod();
  }

  @Test
  @DisplayName("TC-020: Only end date produces invalid-period dialog")
  @Description(
      "Only end date produces invalid-period dialog; independent fixture and observable UI"
          + " assertion")
  public void endOnlyPeriodRejected() throws Exception {

    login();
    new HomePage().open().news().filter().end(LocalDate.now()).expectInvalidPeriod();
  }

  @Test
  @DisplayName("TC-021: Management filter has both status flags enabled")
  @Description(
      "Management filter has both status flags enabled; independent fixture and observable UI"
          + " assertion")
  public void managementFilterHasBothStatusesEnabled() throws Exception {

    login();
    new HomePage().open().news().panel().filter().expectDefaultStatus();
  }

  @Test
  @DisplayName("TC-039: Category filter returns the exact expected ID set")
  @Description(
      "Category filter returns the exact expected ID set; independent fixture and observable UI"
          + " assertion")
  public void categoryFilterReturnsExactIds() throws Exception {

    login();
    NewsFixture first = seedNews(1, true, LocalDate.now());
    NewsFixture other = seedNews(2, true, LocalDate.now());
    NewsPage panel = new HomePage().open().news().panel();
    List<NewsPage.Row> baseline = panel.loaded(first.title(), other.title());
    Set<Integer> expected = select(baseline, row -> row.category == 1);
    panel.filter().category("Объявление").apply().expectCategory(1, expected);
  }

  @Test
  @DisplayName("TC-040: Same-day date filter returns the expected ID set")
  @Description(
      "Same-day date filter returns the expected ID set; independent fixture and observable UI"
          + " assertion")
  public void sameDayFilterReturnsExactIds() throws Exception {

    login();
    NewsFixture today = seedNews(1, true, LocalDate.now());
    NewsFixture tomorrow = seedNews(1, true, LocalDate.now().plusDays(1));
    NewsPage panel = new HomePage().open().news().panel();
    List<NewsPage.Row> baseline = panel.loaded(today.title(), tomorrow.title());
    long start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toEpochSecond();
    long end = start + 23 * 3600 + 59 * 60;
    Set<Integer> expected = select(baseline, row -> row.date >= start && row.date <= end);
    panel.filter().start(LocalDate.now()).end(LocalDate.now()).apply().expectIds(expected);
  }

  @Test
  @DisplayName("TC-041: Active-only filter excludes controlled inactive news")
  @Description(
      "Active-only filter excludes controlled inactive news; independent fixture and observable UI"
          + " assertion")
  public void activeOnlyFilterReturnsExactIds() throws Exception {

    login();
    NewsFixture active = seedNews(1, true, LocalDate.now());
    NewsFixture inactive = seedNews(1, false, LocalDate.now());
    NewsPage panel = new HomePage().open().news().panel();
    List<NewsPage.Row> baseline = panel.loaded(active.title(), inactive.title());
    Set<Integer> expected = select(baseline, row -> row.active);
    panel.filter().status(true, false).apply().expectStatus(true, expected);
  }

  @Test
  @DisplayName("TC-042: Inactive-only filter excludes controlled active news")
  @Description(
      "Inactive-only filter excludes controlled active news; independent fixture and observable UI"
          + " assertion")
  public void inactiveOnlyFilterReturnsExactIds() throws Exception {

    login();
    NewsFixture active = seedNews(1, true, LocalDate.now());
    NewsFixture inactive = seedNews(1, false, LocalDate.now());
    NewsPage panel = new HomePage().open().news().panel();
    List<NewsPage.Row> baseline = panel.loaded(active.title(), inactive.title());
    Set<Integer> expected = select(baseline, row -> !row.active);
    panel.filter().status(false, true).apply().expectStatus(false, expected);
  }

  @Test
  @DisplayName("TC-043: Both status flags retain both controlled states")
  @Description(
      "Both status flags retain both controlled states; independent fixture and observable UI"
          + " assertion")
  public void bothStatusFlagsReturnAllIds() throws Exception {

    login();
    NewsFixture active = seedNews(1, true, LocalDate.now());
    NewsFixture inactive = seedNews(1, false, LocalDate.now());
    NewsPage panel = new HomePage().open().news().panel();
    List<NewsPage.Row> baseline = panel.loaded(active.title(), inactive.title());
    panel.filter().status(true, true).apply().expectIds(NewsPage.ids(baseline));
  }

  @Test
  @DisplayName("TC-052: Restored data removes the empty-state placeholder")
  @Description(
      "Restored data removes the empty-state placeholder; independent fixture and observable UI"
          + " assertion")
  public void clearingEmptyFilterRestoresNewsAndHidesPlaceholder() throws Exception {

    login();
    NewsFixture fixture = seedNews(1, true, LocalDate.now());
    NewsPage panel = new HomePage().open().news().panel();
    List<NewsPage.Row> baseline = panel.loaded(fixture.title());
    LocalDate future = LocalDate.now().plusYears(20);
    panel.filter().start(future).end(future).apply().expectEmpty();
    panel.expectEmptyPlaceholder();
    panel.filter().apply().expectIds(NewsPage.ids(baseline));
    panel.expectNoPlaceholder();
  }
}
