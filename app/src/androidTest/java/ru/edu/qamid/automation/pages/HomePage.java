package ru.edu.qamid.automation.pages;

import androidx.test.uiautomator.*;
import ru.edu.qamid.automation.support.Screen;

public class HomePage extends Screen {

  public HomePage open() {

    shown("all_news_text_view");

    return this;
  }

  public NewsPage news() {

    click("all_news_text_view");

    NewsPage page = new NewsPage();

    page.open();

    return page;
  }

  public MissionPage mission() {

    click("our_mission_image_button");

    return new MissionPage().open();
  }

  public HomePage fromMenu() {
    click("main_menu_image_button");
    UiObject2 item = device.wait(Until.findObject(By.text("Главная")), 5000);
    org.junit.Assert.assertNotNull(item);
    item.click();
    return open();
  }

  public AuthPage logout() {
    click("authorization_image_button");
    UiObject2 item = device.wait(Until.findObject(By.text("Выйти")), 5000);
    org.junit.Assert.assertNotNull(item);
    item.click();
    return new AuthPage().open();
  }

  public NewsPage newsFromMenu() {
    click("main_menu_image_button");
    UiObject2 item = device.wait(Until.findObject(By.text("Новости")), 5000);
    org.junit.Assert.assertNotNull(item);
    item.click();
    return new NewsPage().open();
  }

  public java.util.List<Integer> headlineIds() {
    java.util.List<Integer> ids = new java.util.ArrayList<>();
    for (NewsPage.Row row : new NewsPage().rows()) ids.add(row.id);
    org.junit.Assert.assertEquals(3, ids.size());
    return ids;
  }
}
