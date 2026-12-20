package herokuapp.pages;

import ru.playwright.forge.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.element.Div;
import ru.playwright.forge.element.Select;

@PageObject(name = "Dropdown List")
public class DropdownPage extends BasePage<DropdownPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//select[@id='dropdown']")
    @Required
    @ElementTitle("Выпадающий список")
    public Select dropdown;

    @Override
    protected String path() {
        return "/dropdown";
    }

    

    @Step("Выбираю значение '{0}' в выпадающем списке")
    public DropdownPage selectByValue(String value) {
        dropdown.selectByValue(value);
        return this;
    }
}
