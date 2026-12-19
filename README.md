<div align="center">

# 🔨 PlaywrightForge

**Декларативная Page Object фабрика для Playwright (Java)**

_Куй надёжные локаторы и действия — описывай страницы аннотациями, а не кодом._

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Playwright](https://img.shields.io/badge/Playwright-1.48-blue)
![JUnit5](https://img.shields.io/badge/JUnit%205-%40DisplayName-green)
![Maven](https://img.shields.io/badge/build-Maven-C71A36)
![License](https://img.shields.io/badge/license-MIT-brightgreen)

</div>

`PlaywrightForge` — это декларативная фабрика Page Object поверх
[Playwright for Java](https://playwright.dev/java/). Поля страницы описываются
аннотациями (`@FindBy*`, `@ElementTitle`), а фабрика автоматически создаёт
ленивые локаторы, fluent-элемент-обёртку и человекочитаемые шаги теста.

## Возможности

- **Декларативные локаторы** — все `@FindBy*` стратегии Playwright (`XPath`, `Role`,
  `Label`, `Placeholder`, `Text`, `AltText`, `Title`, `TestId`).
- **Вложенные локаторы** — `parent` для построения дерева элементов без кода.
- **Обёртка `UiElement`** — fluent-методы действий и проверок с авто-шагами
  `@DisplayName`.
- **Типобезопасные наследники** — `Button`, `Input` и т.п. сохраняют свой тип
  в fluent-цепочках.
- **Мгновенная интеграция** — фабрика инжектирует `Locator`, `Page` и наследников
  `UiElement` одним вызовом.

## Аннотации

| Аннотация          | Описание                                                 |
|--------------------|----------------------------------------------------------|
| `@PageObject`      | Маркирует класс как Page Object                          |
| `@FindByXpath`     | Локатор по XPath-выражению                               |
| `@FindByRole`      | Локатор по ARIA-роли (как `getByRole`)                   |
| `@FindByLabel`     | Локатор по label (как `getByLabel`)                      |
| `@FindByPlaceholder`| Локатор по placeholder (как `getByPlaceholder`)         |
| `@FindByText`      | Локатор по тексту (как `getByText`)                      |
| `@FindByAltText`   | Локатор по alt-тексту (как `getByAltText`)               |
| `@FindByTitle`     | Локатор по title-атрибуту (как `getByTitle`)             |
| `@FindByTestId`    | Локатор по `data-testid` (как `getByTestId`)             |
| `@ElementTitle`    | Человекочитаемое название элемента                       |

## Быстрый старт

```java
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import ru.playwright.factory.*;

@PageObject
public class LoginPage {

    public Page page;

    @FindByLabel("Username or email")
    public Locator username;

    @FindByLabel("Password")
    public Locator password;

    @FindByRole(role = AriaRole.BUTTON, name = "Sign in")
    @ElementTitle("Кнопка «Войти»")
    public Button signInButton;
}
```

Создание и использование:

```java
LoginPage loginPage = PageObjectFactory.create(page, LoginPage.class);

loginPage.username.fill("user");
loginPage.password.fill("pass");

// fluent-цепочка: действие + проверка, шаги генерируются через @DisplayName
loginPage.signInButton
        .assertIsVisible()
        .click();
```

## Родительский локатор (`parent`)

Каждая аннотация `@FindBy*` поддерживает необязательное поле `parent` — имя
поля-локатора в том же Page Object, относительно которого резолвится локатор.
Позволяет строить вложенные локаторы в декларативном стиле.

```java
@FindByTestId("product-card-42")
public Locator productCard;

@FindByText(value = "Add to cart", parent = "productCard")
public Locator addToCart;   // ищет текст внутри productCard
```

Поля с `parent` резолвятся после полей без него, поэтому порядок объявления
не имеет значения.

## Обёртка `UiElement`

`UiElement` — обёртка над Playwright `Locator`, добавляющая человекочитаемое
название элемента и авто-описание действий через аннотацию
[`@DisplayName`](https://junit.org/junit5/docs/current/api/org.junit.jupiter.api.DisplayName.html)
(junit-jupiter).

### Поля

- `locator` — исходный локатор
- `elementTitle` — название элемента

### Значение `elementTitle`

Задаётся аннотацией `@ElementTitle`:

- на поле — задаёт название конкретного элемента;
- на классе-наследнике `UiElement` — задаёт название типа по умолчанию.

### `@DisplayName` действий и проверок

На методах обёртки стоит `@DisplayName` с поддерживаемыми плейсхолдерами:

- `{this.getClassShortName}` — короткое имя класса наследника (например `Button`);
- `{elementTitle}` — название элемента.

Пример шага действия:

```java
@DisplayName("Пользователь выполняет 'клик' по [{this.getClassShortName}:{elementTitle}]")
public <T extends UiElement> T click() {
    locator.click();
    return self();
}
```

При вызове `signInButton.click()` шаг будет:
`Пользователь выполняет 'клик' по [Button:Кнопка «Войти»]`.

Пример проверки:

```java
@DisplayName("Проверка: элемент [{this.getClassShortName}:{elementTitle}] видим")
public <T extends UiElement> T assertIsVisible() {
    PlaywrightAssertions.assertThat(locator).isVisible();
    return self();
}
```

Доступны fluent-проверки на базе `PlaywrightAssertions`: `assertIsVisible`,
`assertIsEnabled`, `assertHasText`, `assertHasValue`, `assertContainsText`,
`assertHasCount`, `assertHasAttribute`, `assertHasRole` и др.

### Наследники и `@FindBy*`

Наследник обёртки объявляется так:

```java
@ElementTitle("Кнопка")
public class Button extends UiElement { }
```

и используется в Page Object с любой аннотацией `@FindBy*`:

```java
@FindByRole(role = AriaRole.BUTTON, name = "Sign in")
@ElementTitle("Кнопка «Войти»")
public Button signInButton;
```

Фабрика резолвит локатор по `@FindBy*`, создаёт инстанс `Button` и заполняет
поля `locator` и `elementTitle`. Если `@ElementTitle` на поле нет, берётся
значение с класса наследника. `parent` работает и с обёрткой (родитель-`UiElement`
разрешается автоматически).

## Требования

- Java 17+
- Playwright for Java (`com.microsoft.playwright:playwright`)
- JUnit Jupiter API (`org.junit.jupiter:junit-jupiter-api`) — для `@DisplayName`
- Установленные браузеры Playwright (`npx playwright install`)

## Сборка

```bash
mvn -DskipTests compile
```

## Лицензия

[MIT](LICENSE)