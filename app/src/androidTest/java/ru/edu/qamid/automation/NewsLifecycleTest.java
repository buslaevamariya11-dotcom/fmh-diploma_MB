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
@Feature("News lifecycle")
public class NewsLifecycleTest extends BaseTest {

  @Test
  @DisplayName("TC-035: Deactivation persists after reopening")
  @Description(
      "Deactivation persists after reopening; independent fixture and observable UI assertion")
  public void deactivationPersistsAfterReopen() throws Exception {

    login();
    NewsFixture fixture = seedNews(1, true, LocalDate.now());
    NewsPage panel = new HomePage().open().news().panel();
    panel.loaded(fixture.title());
    panel.edit(fixture.title()).active(false).save();
    panel.edit(fixture.title()).expectActive(false);
  }

  @Test
  @DisplayName("TC-036: Activation persists after reopening")
  @Description(
      "Activation persists after reopening; independent fixture and observable UI assertion")
  public void activationPersistsAfterReopen() throws Exception {

    login();
    NewsFixture fixture = seedNews(1, false, LocalDate.now());
    NewsPage panel = new HomePage().open().news().panel();
    panel.loaded(fixture.title());
    panel.edit(fixture.title()).active(true).save();
    panel.edit(fixture.title()).expectActive(true);
  }

  @Test
  @DisplayName("TC-037: Cancel deletion retains the record")
  @Description(
      "Cancel deletion retains the record; independent fixture and observable UI assertion")
  public void cancelDeleteKeepsOwnNews() throws Exception {

    login();
    NewsFixture fixture = seedNews(1, true, LocalDate.now());
    NewsPage panel = new HomePage().open().news().panel();
    panel.loaded(fixture.title());
    panel.cancelDelete(fixture.title());
    assertTrue("Server record unexpectedly removed", fixture.exists());
  }

  @Test
  @DisplayName("TC-038: Confirmed deletion removes the record")
  @Description(
      "Confirmed deletion removes the record; independent fixture and observable UI assertion")
  public void confirmDeleteRemovesOwnNews() throws Exception {

    login();
    NewsFixture fixture = seedNews(1, true, LocalDate.now());
    NewsPage panel = new HomePage().open().news().panel();
    panel.loaded(fixture.title());
    panel.delete(fixture.title());
    panel.expectAbsent(fixture.title());
    assertFalse("Server record still exists", fixture.exists());
  }

  @Test
  @DisplayName("TC-045: Future news is visible only in management")
  @Description(
      "Future news is visible only in management; independent fixture and observable UI assertion")
  public void futureNewsHiddenFromPublicList() throws Exception {

    login();
    NewsFixture fixture = seedNews(1, true, LocalDate.now().plusDays(1));
    NewsPage panel = new HomePage().open().news().panel();
    panel.loaded(fixture.title());
    panel.expectArticle(fixture.title());
    NewsPage publicList = new HomePage().fromMenu().news();
    publicList.loaded();
    publicList.expectAbsent(fixture.title());
  }
}
