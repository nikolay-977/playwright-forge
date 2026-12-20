package herokuapp.pages;

import ru.playwright.forge.annotation.Required;

import io.qameta.allure.Step;
import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.element.Div;

@PageObject(name = "Entry Ad")
public class EntryAdPage extends BasePage<EntryAdPage> {

    @FindByXpath("(//div[@id='content']//*[self::h1 or self::h2 or self::h3 or self::h4])[1]")
    @Required
    @ElementTitle("Заголовок страницы")
    public Div heading;

    @FindByXpath("//div[@id='modal']")
    @ElementTitle("Модальное окно входа")
    public Div modal;

    @FindByXpath("//div[@id='modal']//div[@class='modal-footer']")
    @ElementTitle("Кнопка закрытия модального окна")
    public Div modalClose;

    @Override
    protected String path() {
        return "/entry_ad";
    }

    

    @Step("Проверяю, что модальное окно отображается")
    public EntryAdPage assertModalVisible() {
        modal.assertIsVisible();
        return this;
    }

    @Step("Закрываю модальное окно")
    public EntryAdPage closeModal() {
        modalClose.click();
        return this;
    }

    @Step("Проверяю, что модальное окно скрыто")
    public EntryAdPage assertModalHidden() {
        modal.assertIsHidden();
        return this;
    }
}
