package herokuapp.pages;

import ru.playwright.forge.annotation.Required;

import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.element.Div;

@PageObject(name = "Disappearing Elements")
public class DisappearingElementsPage extends BasePage<DisappearingElementsPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @Override
    protected String path() {
        return "/disappearing_elements";
    }

    

}
