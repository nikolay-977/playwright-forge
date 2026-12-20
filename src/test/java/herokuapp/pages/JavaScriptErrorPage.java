package herokuapp.pages;

import ru.playwright.forge.annotation.Required;

import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.element.Div;

@PageObject(name = "JavaScript onload event error")
public class JavaScriptErrorPage extends BasePage<JavaScriptErrorPage> {

    @FindByXpath("//body/p")
    @Required
    @ElementTitle("Текст ошибки JavaScript")
    public Div errorText;

    @Override
    protected String path() {
        return "/javascript_error";
    }
}
