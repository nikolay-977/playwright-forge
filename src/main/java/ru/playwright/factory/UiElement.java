package ru.playwright.factory;

import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.FilePayload;
import com.microsoft.playwright.options.SelectOption;
import org.junit.jupiter.api.DisplayName;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.List;

/**
 * Обёртка над плейрайт {@link Locator}, добавляющая человекочитаемое название
 * ({@code elementTitle}) и авто-описание действий через аннотацию {@link DisplayName}.
 *
 * <p>Поля:
 * <ul>
 *   <li>{@code locator} — исходный плейрайт-локатор;</li>
 *   <li>{@code elementTitle} — название элемента, задаётся через {@link ElementTitle}
 *       (на самом деле задаётся фабрикой из аннотации {@link ElementTitle}).</li>
 * </ul>
 *
 * <p>Описание действия формируется так: берётся {@link DisplayName} метода (например
 * {@code "Пользователь выполняет 'клик' по [{this.getClassShortName}:{elementTitle}]"}),
 * плейсхолдеры {@code {}} заменяются на короткое имя класса наследника (печатается
 * {@code getClassShortName()}) и {@code elementTitle} соответственно.
 *
 * <p>Методы-действия возвращают {@code this} (fluent), что позволяет строить цепочки:
 * {@code element.click().fill(...).hover();}. Тип возвращаемого значения — наследник
 * обёртки, поэтому цепочка сохраняет свой конкретный тип.
 *
 * <p>Наследники обёртки работают со всеми аннотациями {@code @FindBy*} через
 * {@link PageObjectFactory}.
 */
public class UiElement {

    protected Locator locator;
    protected String elementTitle;

    protected UiElement() {
        // Конструкция через фабрику: locator и elementTitle заполняются через защищённые сеттеры.
    }

    public UiElement(Locator locator, String elementTitle) {
        this.locator = locator;
        this.elementTitle = elementTitle;
    }

    /** Служебный конструктор, используется фабрикой для наследников обёртки. */
    public static <T extends UiElement> T wrap(T element, Locator locator, String elementTitle) {
        element.locator = locator;
        element.elementTitle = elementTitle;
        return element;
    }

    public Locator getLocator() {
        return locator;
    }

    @Deprecated
    protected void setLocator(Locator locator) {
        this.locator = locator;
    }

    public String getElementTitle() {
        return elementTitle;
    }

    public void setElementTitle(String elementTitle) {
        this.elementTitle = elementTitle;
    }

    /** Короткое имя класса наследника обёртки. */
    public String getClassShortName() {
        return getClass().getSimpleName();
    }

    // ---------------------------------------------------------------------
    //  Резолвинг описания действия
    // ---------------------------------------------------------------------

    /**
     * Возвращает описание действия для метода {@code method} на основе его аннотации
     * {@link DisplayName}. Плейсхолдеры {@code {this.getClassShortName}} и
     * {@code {elementTitle}} подставляются из текущего элемента.
     */
    protected String displayName(Method method) {
        DisplayName dn = method.getAnnotation(DisplayName.class);
        if (dn == null) {
            return method.getName();
        }
        String text = dn.value();
        if (text.contains("{this.getClassShortName}")) {
            text = text.replace("{this.getClassShortName}", getClassShortName());
        }
        if (text.contains("{elementTitle}")) {
            text = text.replace("{elementTitle}", String.valueOf(elementTitle));
        }
        return text;
    }

    @SuppressWarnings("unchecked")
    protected <T extends UiElement> T self() {
        return (T) this;
    }

    // ---------------------------------------------------------------------
    //  Fluent-проверки (delegate в PlaywrightAssertions.assertThat)
    // ---------------------------------------------------------------------

    @DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] прикреплён к DOM")
    public <T extends UiElement> T assertIsAttached() {
        PlaywrightAssertions.assertThat(locator).isAttached();
        return self();
    }

    @DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] отмечен (checked)")
    public <T extends UiElement> T assertIsChecked() {
        PlaywrightAssertions.assertThat(locator).isChecked();
        return self();
    }

    @DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] недоступен (disabled)")
    public <T extends UiElement> T assertIsDisabled() {
        PlaywrightAssertions.assertThat(locator).isDisabled();
        return self();
    }

    @DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] доступен для редактирования")
    public <T extends UiElement> T assertIsEditable() {
        PlaywrightAssertions.assertThat(locator).isEditable();
        return self();
    }

    @DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] пуст")
    public <T extends UiElement> T assertIsEmpty() {
        PlaywrightAssertions.assertThat(locator).isEmpty();
        return self();
    }

    @DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] доступен (enabled)")
    public <T extends UiElement> T assertIsEnabled() {
        PlaywrightAssertions.assertThat(locator).isEnabled();
        return self();
    }

    @DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] в фокусе")
    public <T extends UiElement> T assertIsFocused() {
        PlaywrightAssertions.assertThat(locator).isFocused();
        return self();
    }

    @DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] скрыт")
    public <T extends UiElement> T assertIsHidden() {
        PlaywrightAssertions.assertThat(locator).isHidden();
        return self();
    }

    @DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] видим в области просмотра")
    public <T extends UiElement> T assertIsInViewport() {
        PlaywrightAssertions.assertThat(locator).isInViewport();
        return self();
    }

    @DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] видим")
    public <T extends UiElement> T assertIsVisible() {
        PlaywrightAssertions.assertThat(locator).isVisible();
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] содержит текст '{0}'")
    public <T extends UiElement> T assertContainsText(String expected) {
        PlaywrightAssertions.assertThat(locator).containsText(expected);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] содержит текст по шаблону '{0}'")
    public <T extends UiElement> T assertContainsText(java.util.regex.Pattern expected) {
        PlaywrightAssertions.assertThat(locator).containsText(expected);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет описание '{0}'")
    public <T extends UiElement> T assertHasAccessibleDescription(String expected) {
        PlaywrightAssertions.assertThat(locator).hasAccessibleDescription(expected);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет описанием по шаблону '{0}'")
    public <T extends UiElement> T assertHasAccessibleDescription(java.util.regex.Pattern expected) {
        PlaywrightAssertions.assertThat(locator).hasAccessibleDescription(expected);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет доступное имя '{0}'")
    public <T extends UiElement> T assertHasAccessibleName(String expected) {
        PlaywrightAssertions.assertThat(locator).hasAccessibleName(expected);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет доступное имя по шаблону '{0}'")
    public <T extends UiElement> T assertHasAccessibleName(java.util.regex.Pattern expected) {
        PlaywrightAssertions.assertThat(locator).hasAccessibleName(expected);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет атрибут '{0}' равный '{1}'")
    public <T extends UiElement> T assertHasAttribute(String name, String value) {
        PlaywrightAssertions.assertThat(locator).hasAttribute(name, value);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет класс '{0}'")
    public <T extends UiElement> T assertHasClass(String expected) {
        PlaywrightAssertions.assertThat(locator).hasClass(expected);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] содержит ровно {0} элементов")
    public <T extends UiElement> T assertHasCount(int count) {
        PlaywrightAssertions.assertThat(locator).hasCount(count);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет CSS-свойство '{0}' равное '{1}'")
    public <T extends UiElement> T assertHasCSS(String name, String value) {
        PlaywrightAssertions.assertThat(locator).hasCSS(name, value);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет id '{0}'")
    public <T extends UiElement> T assertHasId(String id) {
        PlaywrightAssertions.assertThat(locator).hasId(id);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет JS-свойство '{0}' равное '{1}'")
    public <T extends UiElement> T assertHasJSProperty(String name, Object value) {
        PlaywrightAssertions.assertThat(locator).hasJSProperty(name, value);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет ARIA-роль '{0}'")
    public <T extends UiElement> T assertHasRole(com.microsoft.playwright.options.AriaRole role) {
        PlaywrightAssertions.assertThat(locator).hasRole(role);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] содержит ровно текст '{0}'")
    public <T extends UiElement> T assertHasText(String expected) {
        PlaywrightAssertions.assertThat(locator).hasText(expected);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] содержит текст точно по шаблону '{0}'")
    public <T extends UiElement> T assertHasText(java.util.regex.Pattern expected) {
        PlaywrightAssertions.assertThat(locator).hasText(expected);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет значение '{0}'")
    public <T extends UiElement> T assertHasValue(String expected) {
        PlaywrightAssertions.assertThat(locator).hasValue(expected);
        return self();
    }

    @DisplayName("Проверка: [{this.getClassShortName}:{elementTitle}] имеет значение по шаблону '{0}'")
    public <T extends UiElement> T assertHasValue(java.util.regex.Pattern expected) {
        PlaywrightAssertions.assertThat(locator).hasValue(expected);
        return self();
    }

    // ---------------------------------------------------------------------
    //  Делегирование методов Locator
    // ---------------------------------------------------------------------

    public List<Locator> all() {
        return locator.all();
    }

    public List<String> allInnerTexts() {
        return locator.allInnerTexts();
    }

    public List<String> allTextContents() {
        return locator.allTextContents();
    }

    @DisplayName("Пользователь выполняет 'blur' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T blur() {
        locator.blur();
        return self();
    }

    @DisplayName("Пользователь выполняет 'check' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T check() {
        locator.check();
        return self();
    }

    @DisplayName("Пользователь выполняет 'clear' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T clear() {
        locator.clear();
        return self();
    }

    @DisplayName("Пользователь выполняет 'клик' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T click() {
        locator.click();
        return self();
    }

    public int count() {
        return locator.count();
    }

    @DisplayName("Пользователь выполняет 'двойной клик' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T dblclick() {
        locator.dblclick();
        return self();
    }

    @DisplayName("Пользователь выполняет 'dispatchEvent' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T dispatchEvent(String type) {
        locator.dispatchEvent(type);
        return self();
    }

    @DisplayName("Пользователь выполняет 'dispatchEvent' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T dispatchEvent(String type, Object eventInit) {
        locator.dispatchEvent(type, eventInit);
        return self();
    }

    @DisplayName("Пользователь заполняет [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T fill(String value) {
        locator.fill(value);
        return self();
    }

    public ElementHandle elementHandle() {
        return locator.elementHandle();
    }

    public List<ElementHandle> elementHandles() {
        return locator.elementHandles();
    }

    @DisplayName("Пользователь выполняет 'focus' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T focus() {
        locator.focus();
        return self();
    }

    public String getAttribute(String name) {
        return locator.getAttribute(name);
    }

    public FrameLocator contentFrame() {
        return locator.contentFrame();
    }

    public FrameLocator frameLocator(String selector) {
        return locator.frameLocator(selector);
    }

    @DisplayName("Пользователь наводит курсор на [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T hover() {
        locator.hover();
        return self();
    }

    public String innerHTML() {
        return locator.innerHTML();
    }

    public String innerText() {
        return locator.innerText();
    }

    public String inputValue() {
        return locator.inputValue();
    }

    public boolean isChecked() {
        return locator.isChecked();
    }

    public boolean isDisabled() {
        return locator.isDisabled();
    }

    public boolean isEditable() {
        return locator.isEditable();
    }

    public boolean isEnabled() {
        return locator.isEnabled();
    }

    public boolean isHidden() {
        return locator.isHidden();
    }

    public boolean isVisible() {
        return locator.isVisible();
    }

    @DisplayName("Пользователь нажимает клавишу '{0}' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T press(String key) {
        locator.press(key);
        return self();
    }

    @DisplayName("Пользователь выполняет 'pressSequentially' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T pressSequentially(String text) {
        locator.pressSequentially(text);
        return self();
    }

    public byte[] screenshot() {
        return locator.screenshot();
    }

    @DisplayName("Пользователь скроллит к [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T scrollIntoViewIfNeeded() {
        locator.scrollIntoViewIfNeeded();
        return self();
    }

    public List<String> selectOption(String... values) {
        return locator.selectOption(values);
    }

    public List<String> selectOption(SelectOption... options) {
        return locator.selectOption(options);
    }

    public List<String> selectOption(ElementHandle... handles) {
        return locator.selectOption(handles);
    }

    @DisplayName("Пользователь выбирает весь текст в [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T selectText() {
        locator.selectText();
        return self();
    }

    @DisplayName("Пользователь устанавливает состояние '{0}' для [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T setChecked(boolean checked) {
        locator.setChecked(checked);
        return self();
    }

    @DisplayName("Пользователь загружает файл в [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T setInputFiles(Path... files) {
        locator.setInputFiles(files);
        return self();
    }

    @DisplayName("Пользователь загружает файл в [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T setInputFiles(FilePayload... files) {
        locator.setInputFiles(files);
        return self();
    }

    @DisplayName("Пользователь выполняет 'tap' по [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T tap() {
        locator.tap();
        return self();
    }

    public String textContent() {
        return locator.textContent();
    }

    @DisplayName("Пользователь вводит текст '{0}' в [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T type(String text) {
        locator.type(text);
        return self();
    }

    @DisplayName("Пользователь снимает выделение 'check' у [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T uncheck() {
        locator.uncheck();
        return self();
    }

    @DisplayName("Пользователь ожидает [{this.getClassShortName}:{elementTitle}]")
    public <T extends UiElement> T waitFor() {
        locator.waitFor();
        return self();
    }
}