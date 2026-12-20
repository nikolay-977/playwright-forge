package saucelabs.pages;

import ru.playwright.forge.element.Button;
import ru.playwright.forge.core.AbstractPage;
import ru.playwright.forge.element.Div;
import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
@PageObject(name = "Заказ оформлен")
public class CheckoutCompletePage extends AbstractPage {
    @FindByXpath("//*[@data-test='checkout-complete-container']")
    @ElementTitle("Контейнер")
    public Div completeContainer;
    @FindByXpath("//*[@data-test='complete-header']")
    @ElementTitle("Заголовок подтверждения")
    public Div completeHeader;
    @FindByXpath("//*[@data-test='back-to-products']")
    @ElementTitle("Back to products")
    public Button backToProducts;
}
