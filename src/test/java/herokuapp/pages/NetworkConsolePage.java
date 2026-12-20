package herokuapp.pages;

import ru.playwright.forge.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.element.Button;
import ru.playwright.forge.element.Div;

@PageObject(name = "Network & Console")
public class NetworkConsolePage extends BasePage<NetworkConsolePage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//button[@id='fetch-json']")
    @Required
    @ElementTitle("Кнопка Fetch JSON")
    public Button fetchJsonButton;

    @FindByXpath("//ul[@id='event-log']")
    @ElementTitle("Лог событий")
    public Div eventLog;

    @Override
    protected String path() {
        return "/network_console";
    }

    

    @Step("Нажимаю Fetch JSON")
    public NetworkConsolePage clickFetchJson() {
        fetchJsonButton.clickButton();
        return this;
    }

    @Step("Проверяю, что лог событий содержит '{0}'")
    public NetworkConsolePage assertEventLogContains(String expected) {
        eventLog.assertContainsText(expected);
        return this;
    }
}
