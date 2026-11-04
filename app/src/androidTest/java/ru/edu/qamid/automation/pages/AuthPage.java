package ru.edu.qamid.automation.pages;

import static org.junit.Assert.*;

import androidx.test.uiautomator.*;
import ru.edu.qamid.automation.support.Screen;

public class AuthPage extends Screen {
  public AuthPage open() {
    shown("enter_button");
    return this;
  }

  public AuthPage credentials(String login, String password) {
    fill("login_edit_text", login);
    fill("password_edit_text", password);
    return this;
  }

  public void submit() {
    click("enter_button");
  }

  public void expectHome() {
    shown("all_news_text_view");
  }

  public void submitAndExpectError(String message) {
    io.qameta.allure.kotlin.Allure.step("Submit and verify rejection message");
    try {
      androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
          .getUiAutomation()
          .executeAndWaitForEvent(
              () -> element("enter_button").click(),
              event ->
                  event.getEventType()
                          == android.view.accessibility.AccessibilityEvent
                              .TYPE_NOTIFICATION_STATE_CHANGED
                      && event.getText().toString().contains(message),
              15000);
    } catch (java.util.concurrent.TimeoutException error) {
      throw new AssertionError("Expected rejection message: " + message, error);
    }
    shown("enter_button");
  }
}
