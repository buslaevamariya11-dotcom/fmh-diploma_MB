package ru.edu.qamid.automation.support;

import static org.junit.Assert.*;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.*;
import io.qameta.allure.kotlin.Allure;

public class Screen {

  protected final UiDevice device =
      UiDevice.getInstance(InstrumentationRegistry.getInstrumentation());

  protected UiObject2 element(String id) {

    UiObject2 view = device.wait(Until.findObject(By.res("ru.edu.qamid", id)), 45000);

    assertNotNull("Element unavailable: " + id, view);

    return view;
  }

  protected void click(String id) {

    Allure.step("Click: " + id);

    element(id).click();
  }

  protected void fill(String id, String value) {

    Allure.step("Fill: " + id);

    element(id).setText(value);

    int resource =
        InstrumentationRegistry.getInstrumentation()
            .getTargetContext()
            .getResources()
            .getIdentifier(id, "id", "ru.edu.qamid");

    androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withId(resource))
        .check(
            (view, error) -> {
              if (error != null) throw error;

              assertTrue(
                  "Input does not match supplied value",
                  ((android.widget.EditText) view).getText().toString().equals(value));
            });
  }

  public void shown(String id) {

    assertTrue("Not visible: " + id, element(id).isEnabled());
  }

  protected UiObject2 system(String id) {

    UiObject2 view = device.wait(Until.findObject(By.res("android", id)), 5000);

    assertNotNull("System dialog missing: " + id, view);
    return view;
  }

  public void expectToolbarOperable() {
    String[] ids = {
      "main_menu_image_button", "authorization_image_button", "our_mission_image_button"
    };
    java.util.List<android.graphics.Rect> rectangles = new java.util.ArrayList<>();
    for (String id : ids) {
      UiObject2 control = element(id);
      assertTrue(control.isEnabled());
      assertNotNull(control.getContentDescription());
      assertFalse(control.getContentDescription().trim().isEmpty());
      android.graphics.Rect rectangle = control.getVisibleBounds();
      assertTrue(rectangle.width() > 0 && rectangle.height() > 0);
      rectangles.add(rectangle);
    }
    for (int i = 0; i < rectangles.size(); i++)
      for (int j = i + 1; j < rectangles.size(); j++)
        assertFalse(
            "Toolbar controls overlap",
            android.graphics.Rect.intersects(rectangles.get(i), rectangles.get(j)));
  }
}
