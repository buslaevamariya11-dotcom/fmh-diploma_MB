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
@Feature("Mission quotes")
public class MissionTest extends BaseTest {

  @Test
  @DisplayName("TC-009: mission title is displayed")
  @Description("Verify: TC-009: mission title is displayed")
  public void missionTitleDisplayed() {

    login();

    new HomePage().open().mission().expectTitle();
  }

  @Test
  @DisplayName("TC-010: quote expands and collapses")
  @Description("Verify: TC-010: quote expands and collapses")
  public void quoteExpandsAndCollapses() {

    login();

    MissionPage page = new HomePage().open().mission();

    page.expandFirstQuote();

    page.collapseFirstQuote();
  }
}
