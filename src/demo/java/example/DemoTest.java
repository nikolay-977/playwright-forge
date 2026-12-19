package example;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Playwright;
import ru.playwright.factory.PageObjectFactory;

public class DemoTest {

    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch();
            BrowserContext context = browser.newContext();
            com.microsoft.playwright.Page page = context.newPage();

            LoginPage loginPage = PageObjectFactory.create(page, LoginPage.class);

            page.navigate("https://example.com/login");
            loginPage.login("user", "pass");

            browser.close();
        }
    }
}