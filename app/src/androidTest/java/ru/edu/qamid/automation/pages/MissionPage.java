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
}
