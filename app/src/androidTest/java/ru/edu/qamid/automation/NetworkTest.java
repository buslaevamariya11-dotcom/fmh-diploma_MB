package ru.edu.qamid.automation;

import io.qameta.allure.android.runners.AllureAndroidJUnit4;
import io.qameta.allure.kotlin.*;
import io.qameta.allure.kotlin.junit4.DisplayName;
import org.junit.Test;
import org.junit.runner.RunWith;
import ru.edu.qamid.automation.pages.*;
import ru.edu.qamid.automation.support.*;

@RunWith(AllureAndroidJUnit4.class)
@Epic("Mobile hospice")
@Feature("Network recovery")
public class NetworkTest extends BaseTest {
  @Test
  @DisplayName("TC-047: offline login rejected and recovers")
  @Description(
      "No false successful login offline; a visible rejection is followed by successful recovery")
  public void offlineLoginRejectedAndRecovers() throws Exception {
    AuthPage page = new AuthPage().open().credentials(argument("login"), argument("password"));
    network().offline();
    page.submitAndExpectError("Что-то пошло не так. Попробуйте позднее.");
    network().restore();
    page.submit();
    page.expectHome();
  }

  @Test
  @DisplayName("TC-058: save retry retains data and creates one record")
  @Description("Offline save retains the complete draft; a retry creates exactly one own article")
  public void saveRetryRetainsDraftAndCreatesOneRecord() throws Exception {
    login();
    String title = ownNewsTitle();
    NewsFormPage form =
        new HomePage().open().news().panel().create().content(title, "Network recovery draft");
    network().offline();
    form.saveOfflineAndExpectError();
    form.expectAllContent(title, "Network recovery draft");
    network().restore();
    NewsPage panel = form.save();
    panel.loaded(title);
    expectSingleOwnNews();
    panel.expectArticle(title);
  }
}
