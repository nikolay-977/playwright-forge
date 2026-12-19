package example;

import ru.playwright.factory.ElementTitle;
import ru.playwright.factory.UiElement;

/**
 * Демо-наследник обёртки UiElement. Наследует все методы и аннотации {@code @DisplayName}.
 * Может быть использован в Page Object с любой аннотацией {@code @FindBy*}.
 */
@ElementTitle("Кнопка")
public class Button extends UiElement {
}