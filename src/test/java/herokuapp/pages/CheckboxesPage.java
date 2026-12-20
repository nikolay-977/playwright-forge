package herokuapp.pages;

import ru.playwright.forge.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.element.CheckBox;
import ru.playwright.forge.element.Div;

@PageObject(name = "Checkboxes")
public class CheckboxesPage extends BasePage<CheckboxesPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("(//form[@id='checkboxes']//input[@type='checkbox'])[1]")
    @Required
    @ElementTitle("Первый чекбокс")
    public CheckBox checkbox1;

    @FindByXpath("(//form[@id='checkboxes']//input[@type='checkbox'])[2]")
    @Required
    @ElementTitle("Второй чекбокс")
    public CheckBox checkbox2;

    @Override
    protected String path() {
        return "/checkboxes";
    }

    

    @Step("Отмечаю первый чекбокс")
    public CheckboxesPage checkFirst() {
        checkbox1.check();
        return this;
    }

    @Step("Снимаю отметку со второго чекбокса")
    public CheckboxesPage uncheckSecond() {
        checkbox2.uncheck();
        return this;
    }
}
