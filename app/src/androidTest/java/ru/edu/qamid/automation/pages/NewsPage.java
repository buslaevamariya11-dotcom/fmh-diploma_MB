package ru.edu.qamid.automation.pages;

import static org.junit.Assert.*;

import androidx.test.uiautomator.*;
import io.qameta.allure.kotlin.Allure;
import ru.edu.qamid.automation.support.Screen;

public class NewsPage extends Screen {
  public NewsPage open() {
    shown("news_edit_button");
    return this;
  }

  public NewsPage panel() {
    click("news_edit_button");
    shown("add_news_image_view");
    return this;
  }

  public NewsFormPage create() {
    click("add_news_image_view");
    return new NewsFormPage().open();
  }

  private UiObject2 title(String text) {
    UiObject2 list = element("news_list_recycler_view");
    for (int i = 0; i < 12; i++) {
      UiObject2 found =
          device.findObject(By.res("ru.edu.qamid", "news_item_title_text_view").text(text));
      if (found != null) return found;
      if (!list.scroll(Direction.DOWN, 0.8f)) break;
    }
    return device.findObject(By.res("ru.edu.qamid", "news_item_title_text_view").text(text));
  }

  public void expectArticle(String text) {
    assertNotNull("Missing article: " + text, title(text));
  }

  public NewsFormPage edit(String text) {
    Allure.step("Edit own article: " + text);
    UiObject2 node = title(text);
    assertNotNull("Own article unavailable", node);
    node.getParent().findObject(By.res("ru.edu.qamid", "news_item_edit_image_view")).click();
    return new NewsFormPage().open();
  }

  public void expectCreationDate(String text, String date) {
    UiObject2 node = title(text);
    assertNotNull("Own article unavailable", node);
    assertEquals(
        "Creation date differs from device date",
        date,
        node.getParent()
            .findObject(By.res("ru.edu.qamid", "news_item_create_date_text_view"))
            .getText());
  }

  public void delete(String text) {
    Allure.step("Delete own article: " + text);
    UiObject2 node = title(text);
    assertNotNull("Own article unavailable", node);
    node.getParent().findObject(By.res("ru.edu.qamid", "news_item_delete_image_view")).click();
    UiObject2 ok = device.wait(Until.findObject(By.res("android", "button1")), 5000);
    assertNotNull(ok);
    ok.click();
    assertTrue("Article not deleted", device.wait(Until.gone(By.text(text)), 15000));
  }
}
