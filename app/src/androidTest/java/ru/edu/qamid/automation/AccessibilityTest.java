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
@Feature("Basic accessibility")
public class AccessibilityTest extends BaseTest {
  @Test
  @DisplayName("TC-050 partial: password masking and navigation with larger font")
  @Description(
      "Checks password masking, visible toolbar controls without overlap and main routes with font"
          + " scale 1.3. TalkBack speech and contrast remain manual.")
  public void largerFontKeepsMainRoutesOperableAndPasswordMasked() throws Exception {
    AuthPage auth = new AuthPage().open().credentials(argument("login"), argument("password"));
    auth.expectMaskedPassword();
    increaseFontScale();
    auth.open().expectMaskedPassword();
    auth.submit();
    auth.expectHome();
    HomePage home = new HomePage().open();
    home.expectToolbarOperable();
    NewsPage news = home.news();
    news.expectToolbarOperable();
    NewsFormPage form = news.panel().create();
    form.expectNewForm();
    form.cancel();
    MissionPage mission = new HomePage().fromMenu().mission();
    mission.expectToolbarOperable();
    mission.expectTitle();
  }
}
