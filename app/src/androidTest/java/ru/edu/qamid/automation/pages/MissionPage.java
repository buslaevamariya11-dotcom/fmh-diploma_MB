package ru.edu.qamid.automation.pages;

import static org.junit.Assert.*;

import androidx.test.uiautomator.*;
import ru.edu.qamid.automation.support.Screen;

public class MissionPage extends Screen {

  public MissionPage open() {

    shown("our_mission_title_text_view");

    return this;
  }

  public void expandFirstQuote() {

    click("our_mission_item_material_card_view");

    assertFalse(
        "Empty explanation",
        element("our_mission_item_description_text_view").getText().trim().isEmpty());
  }

  public void collapseFirstQuote() {

    click("our_mission_item_material_card_view");

    assertTrue(
        "Explanation still visible",
        device.wait(
            Until.gone(By.res("ru.edu.qamid", "our_mission_item_description_text_view")), 5000));
  }

  public void expectTitle() {

    assertEquals("Главное - жить любя", element("our_mission_title_text_view").getText());
  }

  public void scrollLastAndReturnFirst() {
    String first = element("our_mission_item_title_text_view").getText();

    io.qameta.allure.kotlin.Allure.step("Scroll all mission quotes and expand the last quote");

    UiObject2 list = element("our_mission_item_list_recycler_view");
    java.util.Set<String> seen = new java.util.HashSet<>();

    for (int i = 0; i < 12; i++) {

      for (UiObject2 title :
          device.findObjects(By.res("ru.edu.qamid", "our_mission_item_title_text_view")))
        seen.add(title.getText());

      if (!list.scroll(Direction.DOWN, 0.8f)) break;
    }

    for (UiObject2 title :
        device.findObjects(By.res("ru.edu.qamid", "our_mission_item_title_text_view")))
      seen.add(title.getText());
    assertEquals("All eight quote titles must be accessible", 8, seen.size());

    UiObject2 last =
        device.findObject(
            By.res("ru.edu.qamid", "our_mission_item_title_text_view").text("Важен каждый!"));
    assertNotNull(last);
    androidx.test.espresso.Espresso.onView(
            androidx.test.espresso.matcher.ViewMatchers.withId(
                ru.edu.qamid.R.id.our_mission_item_list_recycler_view))
        .perform(
            androidx.test.espresso.contrib.RecyclerViewActions.actionOnItemAtPosition(
                7, androidx.test.espresso.action.ViewActions.click()));
    list.scroll(Direction.DOWN, 0.8f);

    assertTrue(
        element("our_mission_item_description_text_view")
            .getText()
            .contains("имеет огромное значение"));

    for (int i = 0;
        i < 12
            && !device.hasObject(
                By.res("ru.edu.qamid", "our_mission_item_title_text_view").text(first));
        i++) if (!list.scroll(Direction.UP, 0.8f)) break;

    assertNotNull(
        device.findObject(By.res("ru.edu.qamid", "our_mission_item_title_text_view").text(first)));
  }
}
