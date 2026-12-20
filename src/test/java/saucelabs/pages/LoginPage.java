package saucelabs.pages;

import com.microsoft.playwright.options.AriaRole;
import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByPlaceholder;
import ru.playwright.forge.annotation.FindByRole;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.playwright.forge.config.TestConfigProvider;
import ru.playwright.forge.core.AbstractPage;
import ru.playwright.forge.element.Button;
import ru.playwright.forge.element.Div;
import ru.playwright.forge.element.Input;

/**
 * Страница авторизации saucedemo.com.
 */
@PageObject(name = "Страница входа Sauce Demo")
public class LoginPage extends AbstractPage {

    private static final Logger log = LoggerFactory.getLogger(LoginPage.class);

    @FindByPlaceholder("Username")
    @ElementTitle("Поле логина")
    public Input username;

    @FindByPlaceholder("Password")
    @ElementTitle("Поле пароля")
    public Input password;

    @FindByRole(role = AriaRole.BUTTON, name = "Login")
    @ElementTitle("Кнопка логина")
    public Button loginButton;

    @FindByXpath("//*[@data-test='error']")
    @ElementTitle("Сообщение об ошибке")
    public Div errorMessage;

    public LoginPage open() {
        String url = TestConfigProvider.get().saucedemoUrl() + "/";
        log.info("Открываю страницу входа Sauce Demo: {}", url);
        page.navigate(url);
        return this;
    }

    public void login(String user, String pass) {
        username.fillSequentially(user);
        password.fillSequentiallyMasked(pass);
        loginButton.clickButton();
        page.waitForLoadState();
    }

    public String getErrorMessage() {
        return errorMessage.getText();
    }
}