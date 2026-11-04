package ru.edu.qamid.automation.pages;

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
}
