package saucelabs.pages;

import ru.playwright.forge.element.Button;
import ru.playwright.forge.core.AbstractPage;
import ru.playwright.forge.element.Div;
import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.core.PlaywrightPageFactory;
@PageObject(name = "Корзина")
public class CartPage extends AbstractPage {
    @FindByXpath("//div[@class='cart_item']")
    @ElementTitle("Контейнер")
    public Div cartItems;
    @FindByXpath("//button[@data-test='checkout']")
    @ElementTitle("Кнопка Checkout")
    public Button checkoutButton;
    @FindByXpath("//*[@data-test='remove-sauce-labs-backpack']")
    @ElementTitle("Кнопка Remove (Backpack)")
    public Button removeBackpack;
    public int getItemCount() {
        return cartItems.count();
    }
    public CheckoutPage goToCheckout() {
        checkoutButton.clickButton();
        return PlaywrightPageFactory.create(page, CheckoutPage.class);
    }
}
