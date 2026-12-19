package ru.playwright.factory;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Фактори для создания Page Object инстансов на основе Playwright {@code Page}.
 *
 * <p>Для каждого поля класса, помеченного аннотацией локатора
 * ({@link FindByXpath}, {@link FindByRole}), фабрика
 * резолвит {@link Locator}, привязанный к переданной {@code Page}.
 * Если в аннотации задан {@code parent} (имя поля-локатора в том же Page Object),
 * локатор резолвится относительно этого родительского локатора.
 * Поля типа {@code Page} получают саму переданную страницу.
 *
 * <p>Playwright {@link Locator} резолвится в DOM лениво (при первом
 * использовании), поэтому создание Page Object не требует навигации.
 */
public final class PageObjectFactory {

    private final Page page;

    private PageObjectFactory(Page page) {
        this.page = page;
    }

    /**
     * Создаёт страницу-объект по классу.
     *
     * @param page    инстанс Playwright страницы
     * @param pageClass класс Page Object
     * @return инстанс pageClass с инжектированными локаторами
     */
    public static <T> T create(Page page, Class<T> pageClass) {
        return new PageObjectFactory(page).create(pageClass);
    }

    private <T> T create(Class<T> pageClass) {
        if (!pageClass.isAnnotationPresent(PageObject.class)) {
            throw new IllegalArgumentException(
                    "Class " + pageClass.getName() + " must be annotated with @PageObject");
        }
        try {
            T instance = pageClass.getDeclaredConstructor().newInstance();
            injectFields(instance, pageClass);
            return instance;
        } catch (Exception e) {
            throw new PageObjectFactoryException(
                    "Failed to create page object " + pageClass.getName(), e);
        }
    }

    private void injectFields(Object instance, Class<?> pageClass) throws IllegalAccessException {
        Map<String, Locator> locators = new HashMap<>();
        Map<String, Field> fields = new HashMap<>();

        for (Field field : pageClass.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            fields.put(field.getName(), field);
        }

        // Проход 1: поля без parent() — резолвятся от Page напрямую.
        for (Field field : fields.values()) {
            field.setAccessible(true);
            Object value = resolveField(field, null);
            register(value, field.getName(), locators);
            if (value != null) {
                field.set(instance, value);
            }
        }

        // Проход 2: поля с parent() — резолвятся относительно родительского локатора.
        for (Field field : fields.values()) {
            String parentName = parentOf(field);
            if (parentName == null) {
                continue;
            }
            Locator parent = locators.get(parentName);
            if (parent == null) {
                throw new IllegalArgumentException(
                        "Parent locator '" + parentName + "' not found or not a @FindBy field "
                                + "(referenced from field " + field.getName() + ")");
            }
            Object value = resolveField(field, parent);
            register(value, field.getName(), locators);
            if (value != null) {
                field.set(instance, value);
            }
        }
    }

    private void register(Object value, String name, Map<String, Locator> locators) {
        if (value instanceof Locator locator) {
            locators.put(name, locator);
        } else if (value instanceof UiElement element) {
            locators.put(name, element.getLocator());
        }
    }

    private static String parentOf(Field field) {
        if (field.isAnnotationPresent(FindByXpath.class)) return field.getAnnotation(FindByXpath.class).parent();
        if (field.isAnnotationPresent(FindByRole.class)) return field.getAnnotation(FindByRole.class).parent();
        if (field.isAnnotationPresent(FindByLabel.class)) return field.getAnnotation(FindByLabel.class).parent();
        if (field.isAnnotationPresent(FindByPlaceholder.class)) return field.getAnnotation(FindByPlaceholder.class).parent();
        if (field.isAnnotationPresent(FindByText.class)) return field.getAnnotation(FindByText.class).parent();
        if (field.isAnnotationPresent(FindByAltText.class)) return field.getAnnotation(FindByAltText.class).parent();
        if (field.isAnnotationPresent(FindByTitle.class)) return field.getAnnotation(FindByTitle.class).parent();
        if (field.isAnnotationPresent(FindByTestId.class)) return field.getAnnotation(FindByTestId.class).parent();
        return null;
    }

    private Object resolveField(Field field, Locator parent) {
        Class<?> type = field.getType();

        if (type.equals(Page.class)) {
            return page;
        }

        Locator resolved = resolveLocator(field, parent);
        if (type.equals(Locator.class)) {
            return resolved;
        }

        if (type.equals(Page.class)) {
            return page;
        }

        if (UiElement.class.isAssignableFrom(type)) {
            if (resolved == null) {
                throw new IllegalArgumentException(
                        "UiElement field " + field.getName()
                                + " must have exactly one @FindBy annotation");
            }
            return createUiElement(field, type, resolved);
        }

        return null;
    }

    // Резолвит Locator по аннотациям @FindBy*; возвращает null, если аннотации нет.
    private Locator resolveLocator(Field field, Locator parent) {
        int count = 0;
        Locator locator = null;

        if (field.isAnnotationPresent(FindByXpath.class)) {
            count++;
            String xpath = field.getAnnotation(FindByXpath.class).value();
            locator = by(parent,
                    p -> p.locator(xpath),
                    l -> l.locator(xpath));
        }
        if (field.isAnnotationPresent(FindByRole.class)) {
            count++;
            FindByRole byRole = field.getAnnotation(FindByRole.class);
            locator = by(parent,
                    p -> p.getByRole(byRole.role(), new Page.GetByRoleOptions().setName(byRole.name())),
                    l -> l.getByRole(byRole.role(), new Locator.GetByRoleOptions().setName(byRole.name())));
        }
        if (field.isAnnotationPresent(FindByLabel.class)) {
            count++;
            locator = by(parent,
                    p -> p.getByLabel(field.getAnnotation(FindByLabel.class).value()),
                    l -> l.getByLabel(field.getAnnotation(FindByLabel.class).value()));
        }
        if (field.isAnnotationPresent(FindByPlaceholder.class)) {
            count++;
            locator = by(parent,
                    p -> p.getByPlaceholder(field.getAnnotation(FindByPlaceholder.class).value()),
                    l -> l.getByPlaceholder(field.getAnnotation(FindByPlaceholder.class).value()));
        }
        if (field.isAnnotationPresent(FindByText.class)) {
            count++;
            locator = by(parent,
                    p -> p.getByText(field.getAnnotation(FindByText.class).value()),
                    l -> l.getByText(field.getAnnotation(FindByText.class).value()));
        }
        if (field.isAnnotationPresent(FindByAltText.class)) {
            count++;
            locator = by(parent,
                    p -> p.getByAltText(field.getAnnotation(FindByAltText.class).value()),
                    l -> l.getByAltText(field.getAnnotation(FindByAltText.class).value()));
        }
        if (field.isAnnotationPresent(FindByTitle.class)) {
            count++;
            locator = by(parent,
                    p -> p.getByTitle(field.getAnnotation(FindByTitle.class).value()),
                    l -> l.getByTitle(field.getAnnotation(FindByTitle.class).value()));
        }
        if (field.isAnnotationPresent(FindByTestId.class)) {
            count++;
            locator = by(parent,
                    p -> p.getByTestId(field.getAnnotation(FindByTestId.class).value()),
                    l -> l.getByTestId(field.getAnnotation(FindByTestId.class).value()));
        }

        if (count > 1) {
            throw new IllegalArgumentException(
                    "Locator field " + field.getName()
                            + " must have at most one @FindBy annotation, found " + count);
        }
        return locator;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Object createUiElement(Field field, Class<?> type, Locator locator) {
        String title = elementTitleFor(field);
        try {
            UiElement element = UiElement.wrap(
                    (UiElement) type.getDeclaredConstructor().newInstance(),
                    locator, title);
            return element;
        } catch (Exception e) {
            throw new PageObjectFactoryException(
                    "Failed to create UiElement for field " + field.getName()
                            + " of type " + type.getName(), e);
        }
    }

    // Значение elementTitle: из @ElementTitle на поле, иначе из @ElementTitle на типе.
    private String elementTitleFor(Field field) {
        ElementTitle onField = field.getAnnotation(ElementTitle.class);
        if (onField != null) {
            return onField.value();
        }
        ElementTitle onType = field.getType().getAnnotation(ElementTitle.class);
        return onType != null ? onType.value() : null;
    }

    // Локатор от Page, либо от родителя Locator, если он задан.
    private Locator by(Locator parent,
                       java.util.function.Function<Page, Locator> fromPage,
                       java.util.function.Function<Locator, Locator> fromLocator) {
        return parent != null ? fromLocator.apply(parent) : fromPage.apply(page);
    }
}