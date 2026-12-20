package herokuapp.pages;

import ru.playwright.forge.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.element.Div;
import ru.playwright.forge.element.Link;

@PageObject(name = "Frames")
public class FramesPage extends BasePage<FramesPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//a[@href='/nested_frames']")
    @Required
    @ElementTitle("Ссылка Nested Frames")
    public Link nestedFramesLink;

    @FindByXpath("//a[@href='/iframe']")
    @Required
    @ElementTitle("Ссылка iFrame")
    public Link iframeLink;

    @Override
    protected String path() {
        return "/frames";
    }

    

    @Step("Проверяю, что ссылки на фреймы доступны")
    public FramesPage assertLinksVisible() {
        nestedFramesLink.assertIsVisible();
        iframeLink.assertIsVisible();
        return this;
    }
}
