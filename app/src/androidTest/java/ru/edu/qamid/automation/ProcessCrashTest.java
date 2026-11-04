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
@Feature("Logout crash regression")
public class ProcessCrashTest extends BaseTest {
  @Test
  @Link(
      name = "BUG-002",
      url = "https://github.com/buslaevamariya11-dotcom/fmh-diploma_MB/issues/2",
      type = "issue")
  @DisplayName("TC-007: Logout survives activity recreation without a crash")
  @Description(
      "Logout survives activity recreation without a crash; independent fixture and observable UI"
          + " assertion")
  public void logoutRemainsUnauthorizedAfterRecreation() throws Exception {

    login();
    new HomePage().open().logout();
    recreateActivity();
    new AuthPage().open();
  }
}
