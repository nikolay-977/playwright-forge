package saucelabs.pages;

import ru.playwright.forge.element.Button;
import ru.playwright.forge.core.AbstractPage;
import ru.playwright.forge.element.Div;
import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.element.Input;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.core.PlaywrightPageFactory;

@PageObject(name = "Оформление заказа")
public class CheckoutPage extends AbstractPage {
    @FindByXpath("//*[@data-test='firstName']")
    @ElementTitle("Имя")
    public Input firstName;
    @FindByXpath("//*[@data-test='lastName']")
    @ElementTitle("Фамилия")
    public Input lastName;
    @FindByXpath("//*[@data-test='postalCode']")
    @ElementTitle("Почтовый индекс")
    public Input postalCode;
    @FindByXpath("//*[@data-test='continue']")
    @ElementTitle("Кнопка Continue")
    public Button continueButton;
    @FindByXpath("//*[@data-test='finish']")
    @ElementTitle("Кнопка Finish")
    public Button finishButton;
    @FindByXpath("//div[@class='summary_total_label']")
    @ElementTitle("Итоговая сумма")
    public Div total;

    public CheckoutPage fillShipping(String first, String last, String zip) {
        firstName.fillSequentially(first);
        lastName.fillSequentially(last);
        postalCode.fillSequentially(zip);
        return this;
    }

    public CheckoutPage continueCheckout() {
        continueButton.clickButton();
        return this;
    }

    public CheckoutCompletePage finish() {
        finishButton.clickButton();
        return PlaywrightPageFactory.create(page, CheckoutCompletePage.class);
    }

    public String getTotal() {
        return total.getText();
    }
}
