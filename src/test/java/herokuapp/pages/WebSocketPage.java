package herokuapp.pages;

import ru.playwright.forge.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.element.Button;
import ru.playwright.forge.element.Div;
import ru.playwright.forge.element.Input;

@PageObject(name = "WebSocket")
public class WebSocketPage extends BasePage<WebSocketPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//button[@id='connect']")
    @Required
    @ElementTitle("Кнопка Connect")
    public Button connectButton;

    @FindByXpath("//button[@id='disconnect']")
    @ElementTitle("Кнопка Disconnect")
    public Button disconnectButton;

    @FindByXpath("//p[@id='connection']")
    @ElementTitle("Статус соединения")
    public Div connectionStatus;

    @FindByXpath("//input[@id='message']")
    @ElementTitle("Поле сообщения")
    public Input messageInput;

    @FindByXpath("//button[@id='send']")
    @ElementTitle("Кнопка Send")
    public Button sendButton;

    @FindByXpath("//ul[@id='messages']")
    @ElementTitle("Список сообщений")
    public Div messages;

    @Override
    protected String path() {
        return "/websocket";
    }

    

    @Step("Подключаюсь к WebSocket")
    public WebSocketPage connect() {
        connectButton.clickButton();
        return this;
    }

    @Step("Проверяю, что соединение установлено")
    public WebSocketPage assertConnected() {
        connectionStatus.assertContainsText("Connected");
        return this;
    }

    @Step("Отправляю сообщение '{0}'")
    public WebSocketPage sendMessage(String message) {
        messageInput.fill(message);
        sendButton.clickButton();
        return this;
    }

    @Step("Проверяю, что получен ответ '{0}'")
    public WebSocketPage assertMessageReceived(String expected) {
        messages.assertContainsText(expected);
        return this;
    }
}
