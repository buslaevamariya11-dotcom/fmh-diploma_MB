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
    io.qameta.allure.kotlin.Allure.step("Check backend DNS readiness before online login");
    org.junit.Assert.assertTrue(
        "Backend DNS is unavailable",
        Boolean.TRUE.equals(
            device.wait(
                new androidx.test.uiautomator.Condition<
                    androidx.test.uiautomator.UiDevice, Boolean>() {
                  public Boolean apply(androidx.test.uiautomator.UiDevice ignored) {
                    try {
                      android.net.ConnectivityManager manager =
                          (android.net.ConnectivityManager)
                              androidx.test.platform.app.InstrumentationRegistry
                                  .getInstrumentation()
                                  .getTargetContext()
                                  .getSystemService(android.content.Context.CONNECTIVITY_SERVICE);
                      android.net.Network network = manager.getActiveNetwork();
                      if (network == null) return false;
                      network.getAllByName("students.netoservices.ru");
                      return true;
                    } catch (java.net.UnknownHostException unavailable) {
                      return false;
                    }
                  }
                },
                45000)));

    click("enter_button");
  }

  public void expectHome() {

    shown("all_news_text_view");
  }

  public void submitAndExpectError(String message) {

    io.qameta.allure.kotlin.Allure.step("Submit and verify rejection message");

    try {

      android.view.accessibility.AccessibilityEvent toast =
          androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
              .getUiAutomation()
              .executeAndWaitForEvent(
                  () -> element("enter_button").click(),
                  event ->
                      event.getEventType()
                              == android.view.accessibility.AccessibilityEvent
                                  .TYPE_NOTIFICATION_STATE_CHANGED
                          && !event.getText().isEmpty()
                          && "ru.edu.qamid".contentEquals(event.getPackageName()),
                  15000);
      String actual = toast.getText().toString();
      assertTrue(
          "Expected rejection message: " + message + "; actual: " + actual,
          actual.contains(message));

    } catch (java.util.concurrent.TimeoutException error) {

      throw new AssertionError("Expected rejection message: " + message, error);
    }

    shown("enter_button");
  }

  public void expectMaskedPassword() {
    androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withId(
                ru.edu.qamid.R.id.password_edit_text))
        .check(
            (view, error) -> {
              if (error != null) throw error;
              org.junit.Assert.assertTrue(
                  "Password must be masked",
                  ((android.widget.EditText) view).getTransformationMethod()
                      instanceof android.text.method.PasswordTransformationMethod);
            });
  }
}
