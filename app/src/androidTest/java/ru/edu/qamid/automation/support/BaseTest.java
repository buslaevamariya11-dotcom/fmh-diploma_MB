package ru.edu.qamid.automation.support;

import android.graphics.Bitmap;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;
import dagger.hilt.EntryPoints;
import io.qameta.allure.kotlin.Allure;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.Rule;
import org.junit.rules.TestRule;
import org.junit.runners.model.Statement;
import ru.edu.qamid.automation.pages.AuthPage;
import ru.edu.qamid.testing.AuthEntryPoint;
import ru.edu.qamid.ui.AppActivity;

public abstract class BaseTest {
  protected ActivityScenario<AppActivity> activity;
  private final List<NewsFixture> fixtures = new ArrayList<>();
  private DeviceNetwork network;
  private String originalFontScale;
  private boolean rotated;

  @Rule
  public final TestRule lifecycle =
      (base, description) ->
          new Statement() {
            @Override
            public void evaluate() throws Throwable {
              Throwable failure = null;
              try {
                android.content.Context context =
                    InstrumentationRegistry.getInstrumentation().getTargetContext();
                EntryPoints.get(context.getApplicationContext(), AuthEntryPoint.class)
                    .auth()
                    .setAuthState(null);
                activity = ActivityScenario.launch(AppActivity.class);
                base.evaluate();
              } catch (Throwable error) {
                captureFailure();
                failure = error;
              }
              try {
                if (network != null) network.restore();
              } catch (Throwable error) {
                captureFailure();
                failure = combine(failure, error);
              }
              // Attempt every owned fixture even if cleaning up another fixture fails.
              for (NewsFixture fixture : fixtures) {
                try {
                  fixture.cleanup();
                } catch (Throwable error) {
                  captureFailure();
                  failure = combine(failure, error);
                }
              }
              try {
                if (activity != null) activity.close();
                if (originalFontScale != null)
                  device()
                      .executeShellCommand("settings put system font_scale " + originalFontScale);
                if (rotated) {
                  device().setOrientationNatural();
                  device().unfreezeRotation();
                }
              } catch (Throwable error) {
                failure = combine(failure, error);
              }
              if (failure != null) throw failure;
            }
          };

  private static Throwable combine(Throwable original, Throwable extra) {
    if (original == null) return extra;
    original.addSuppressed(extra);
    return original;
  }

  private UiDevice device() {
    return UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());
  }

  private void captureFailure() {
    try {
      Bitmap screen =
          InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
      if (screen == null) return;
      ByteArrayOutputStream bytes = new ByteArrayOutputStream();
      screen.compress(Bitmap.CompressFormat.PNG, 100, bytes);
      Allure.attachment(
          "Failure screenshot", new ByteArrayInputStream(bytes.toByteArray()), "image/png", ".png");
      screen.recycle();
    } catch (Throwable attachmentFailure) {
      // A screenshot problem must not replace the actual assertion or setup failure.
    }
  }

  protected String ownNewsTitle() {
    String title = "DIPLOMA-" + UUID.randomUUID();
    fixtures.add(new NewsFixture(title));
    Allure.label("fixtureTitle", title);
    return title;
  }

  protected NewsFixture seedNews(int category, boolean active, LocalDate date) throws Exception {
    ownNewsTitle();
    NewsFixture fixture = fixtures.get(fixtures.size() - 1);
    fixture.seed(
        category,
        active,
        date.equals(LocalDate.now())
            ? java.time.Instant.now().minusSeconds(2).getEpochSecond()
            : date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond());
    return fixture;
  }

  protected NewsFixture seedNewsAt(int category, boolean active, java.time.Instant instant)
      throws Exception {
    ownNewsTitle();
    NewsFixture fixture = fixtures.get(fixtures.size() - 1);
    fixture.seed(category, active, instant.getEpochSecond());
    return fixture;
  }

  protected void recreateActivity() {
    Allure.step("Recreate activity");
    activity.recreate();
  }

  protected void restartActivity() {
    Allure.step("Close and relaunch activity");
    activity.close();
    activity = ActivityScenario.launch(AppActivity.class);
  }

  protected void rotateLandscape() throws Exception {
    rotated = true;
    Allure.step("Rotate to landscape");
    device().setOrientationLeft();
  }

  protected void rotateNatural() throws Exception {
    Allure.step("Return to natural orientation");
    device().setOrientationNatural();
  }

  protected DeviceNetwork network() throws Exception {
    if (network == null) network = new DeviceNetwork();
    return network;
  }

  protected void expectSingleOwnNews() throws Exception {
    org.junit.Assert.assertEquals(1, fixtures.get(fixtures.size() - 1).count());
  }

  protected void increaseFontScale() throws Exception {
    originalFontScale = device().executeShellCommand("settings get system font_scale").trim();
    if (originalFontScale.equals("null")) originalFontScale = "1.0";
    Allure.step("Increase system font to 1.3");
    device().executeShellCommand("settings put system font_scale 1.3");
  }

  protected void login() {
    AuthPage page = new AuthPage().open();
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
