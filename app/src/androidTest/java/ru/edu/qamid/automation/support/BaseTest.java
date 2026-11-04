package ru.edu.qamid.automation.support;

import android.graphics.Bitmap;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import dagger.hilt.EntryPoints;
import io.qameta.allure.kotlin.Allure;
import java.io.*;
import org.junit.Rule;
import org.junit.rules.TestRule;
import org.junit.runners.model.Statement;
import ru.edu.qamid.ui.AppActivity;

public abstract class BaseTest {

  protected ActivityScenario<AppActivity> activity;
  private NewsFixture fixture;

  protected String ownNewsTitle() {
    String title = "DIPLOMA-" + java.util.UUID.randomUUID();
    fixture = new NewsFixture(title);
    return title;
  }

  @Rule
  public TestRule lifecycle =
      (base, description) ->
          new Statement() {
            public void evaluate() throws Throwable {
              android.content.Context context =
                  InstrumentationRegistry.getInstrumentation().getTargetContext();
              EntryPoints.get(
                      context.getApplicationContext(), ru.edu.qamid.testing.AuthEntryPoint.class)
                  .auth()
                  .setAuthState(null);
              activity = ActivityScenario.launch(AppActivity.class);
              try {
                Throwable testFailure = null;
                try {
                  base.evaluate();
                } catch (Throwable error) {
                  captureFailure();
                  testFailure = error;
                }
                try {
                  if (fixture != null) fixture.cleanup();
                } catch (Throwable cleanupFailure) {
                  if (testFailure != null) testFailure.addSuppressed(cleanupFailure);
                  else testFailure = cleanupFailure;
                }
                if (testFailure != null) throw testFailure;
              } catch (Throwable failure) {
                throw failure;
              } finally {
                activity.close();
              }
            }
          };

  private void captureFailure() {
    try {
      Bitmap screen =
          InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      screen.compress(Bitmap.CompressFormat.PNG, 100, out);
      Allure.attachment(
          "Failure screenshot", new ByteArrayInputStream(out.toByteArray()), "image/png", ".png");
      screen.recycle();
    } catch (Throwable ignored) {
    }
  }

  protected void login() {
    ru.edu.qamid.automation.pages.AuthPage page =
        new ru.edu.qamid.automation.pages.AuthPage().open();
    page.credentials(argument("login"), argument("password"));
    page.submit();
    page.expectHome();
  }

  protected String argument(String key) {
    String value = InstrumentationRegistry.getArguments().getString(key);
    org.junit.Assert.assertNotNull("Missing instrumentation argument: " + key, value);
    return value;
  }
}
