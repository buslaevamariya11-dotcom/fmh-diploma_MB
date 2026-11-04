package ru.edu.qamid.automation;

import io.qameta.allure.android.runners.AllureAndroidJUnit4;
import io.qameta.allure.kotlin.*;
import io.qameta.allure.kotlin.junit4.DisplayName;
import org.junit.Test;
import org.junit.runner.RunWith;
import ru.edu.qamid.automation.pages.AuthPage;
import ru.edu.qamid.automation.support.BaseTest;

@RunWith(AllureAndroidJUnit4.class)
@Epic("Mobile hospice")
@Feature("Authorization")
public class AuthTest extends BaseTest {

  @Test
  @DisplayName("TC-001: valid credentials open home")
  @Description("Independent login with supplied credentials")
  public void validCredentialsOpenHome() {

    AuthPage page = new AuthPage().open();

    page.credentials(argument("login"), argument("password"));

    page.submit();

    page.expectHome();
  }

  @Test
  @DisplayName("TC-002: empty credentials rejected")
  @Description("Verify: TC-002: empty credentials rejected")
  public void emptyCredentialsRejected() {

    AuthPage page = new AuthPage().open();

    page.submitAndExpectError("Логин и пароль не могут быть пустыми");
  }

  @Test
  @DisplayName("TC-003: empty password rejected")
  @Description("Verify: TC-003: empty password rejected")
  public void emptyPasswordRejected() {

    AuthPage page = new AuthPage().open();

    page.credentials("login2", "");

    page.submitAndExpectError("Логин и пароль не могут быть пустыми");
  }

  @Test
  @DisplayName("TC-004: empty login rejected")
  @Description("Verify: TC-004: empty login rejected")
  public void emptyLoginRejected() {

    AuthPage page = new AuthPage().open();

    page.credentials("", "invalid-test-value");

    page.submitAndExpectError("Логин и пароль не могут быть пустыми");
  }

  @Test
  @DisplayName("TC-005: incorrect credentials display specific error")
  @Description("Verify: TC-005: incorrect credentials display specific error")
  @Link(
      name = "BUG-001",
      url = "https://github.com/buslaevamariya11-dotcom/fmh-diploma_MB/issues/1",
      type = "issue")
  public void incorrectCredentialsDisplaySpecificError() {

    AuthPage page = new AuthPage().open();

    page.credentials("diploma-missing-" + System.currentTimeMillis(), "invalid-test-value");

    page.submitAndExpectError("Неверный логин или пароль");
  }

  @Test
  @DisplayName("TC-006: spaces rejected")
  @Description("Verify: TC-006: spaces rejected")
  public void spacesRejected() {

    AuthPage page = new AuthPage().open();

    page.credentials("   ", "   ");

    page.submitAndExpectError("Логин и пароль не могут быть пустыми");
  }
}
