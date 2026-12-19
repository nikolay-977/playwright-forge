package example;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import ru.playwright.factory.ElementTitle;
import ru.playwright.factory.FindByLabel;
import ru.playwright.factory.FindByRole;
import ru.playwright.factory.FindByTestId;
import ru.playwright.factory.FindByText;
import ru.playwright.factory.FindByXpath;
import ru.playwright.factory.PageObject;

@PageObject
public class LoginPage {

    public Page page;

    @FindByLabel("Username or email")
    public Locator username;

    @FindByLabel("Password")
    public Locator password;

    @FindByRole(role = AriaRole.BUTTON, name = "Sign in")
    @ElementTitle("Кнопка «Войти»")
    public Button signInButton;

    @FindByXpath("//div[@class='alert alert-error']")
    public Locator errorMessage;

    @FindByText("Forgot password?")
    public Locator forgotPasswordLink;

    @FindByTestId("keep-logged-in")
    public Locator keepLoggedIn;

    @FindByTestId("product-card-42")
    public Locator productCard;

    @FindByText(value = "Add to cart", parent = "productCard")
    public Locator addToCart;

    public void login(String user, String pass) {
        username.fill(user);
        password.fill(pass);
        signInButton.click();
    }
}