<div align="center">

# 🔨 PlaywrightForge

**Декларативная Page Object фабрика для Playwright (Java)**

_Куй надёжные локаторы и действия — описывай страницы аннотациями, а не кодом._

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Playwright](https://img.shields.io/badge/Playwright-1.48-blue)
![Allure](https://img.shields.io/badge/Allure-%40Step-yellowgreen)
![JUnit 5](https://img.shields.io/badge/JUnit-5-green)
![Owner](https://img.shields.io/badge/config-Owner-blue)
![Maven](https://img.shields.io/badge/build-Maven-C71A36)
![License](https://img.shields.io/badge/license-MIT-brightgreen)

</div>

`PlaywrightForge` — это декларативная фабрика Page Object и API-клиент поверх
[Playwright for Java](https://playwright.dev/java/). Поля страницы описываются
аннотациями (`@FindBy*`, `@ElementTitle`), фабрика автоматически создаёт
ленивые локаторы, fluent-элемент-обёртку и человекочитаемые шаги теста. В проект
также входят API-слой на `APIRequestContext`, конфигурация Owner для стендов
`test`/`preprod`, watcher падений с артефактами Allure и параллельный запуск
JUnit 5.

## Возможности

- **Декларативные локаторы** — все `@FindBy*` стратегии Playwright (`XPath`, `Role`,
  `Label`, `Placeholder`, `Text`, `AltText`, `Title`, `TestId`).
- **Вложенные локаторы** — `parent` для построения дерева элементов без кода.
- **Обёртка `UiElement`** — fluent-методы действий и проверок с авто-шагами
  Allure `@Step`.
- **Типобезопасные наследники** — `Button`, `Input` и т.п. сохраняют свой тип
  в fluent-цепочках.
- **Мгновенная интеграция** — фабрика инжектирует `Locator`, `Page` и наследников
  `UiElement` одним вызовом.
- **API-тестирование** — `ApiClient`, `ApiRequest`, `ApiResponse` на Playwright
  `APIRequestContext`, fluent-проверки JSON, обмены для отчётности.
- **Конфигурация Owner** — настройки, URL и учётные данные в
  `src/test/resources/config`, переключение стендов `test`/`preprod` через `-Dstand`.
- **Watcher падений** — при ошибке теста в Allure прикрепляются лог, текущий URL,
  скриншот, API-запрос/ответ, видео и Playwright trace.
- **Логирование** — SLF4J/Logback: DEBUG для `src/main`, INFO для `src/test`.
- **Параллельный запуск** — JUnit 5 parallel execution с потокобезопасными
  базовыми классами и корректными отчётами Surefire.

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
| `@Frame`           | Локатор фрейма (iframe) через `FrameLocator`             |

## Быстрый старт

```java
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import ru.playwright.factory.annotation.*;
import ru.playwright.factory.core.*;
import ru.playwright.factory.element.*;

@PageObject(name = "Страница входа")
public class LoginPage extends AbstractPage {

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
LoginPage loginPage = PlaywrightPageFactory.create(page, LoginPage.class);

loginPage.username.fill("user");
loginPage.password.fill("pass");

// fluent-цепочка: действие + проверка, шаги генерируются через @Step (Allure)
loginPage.signInButton
        .assertIsVisible()
        .click();
```

## Базовый класс `AbstractPage`

Все Page Object наследуются от `AbstractPage`. Он предоставляет:

- **поле `page`** — Playwright `Page`, инжектируется фабрикой;
- **поле `name`** — уникальное человекочитаемое имя страницы из аннотации
  `@PageObject(name = "...")`;
- **fluent-обёртки** методов `Page` с авто-шагами `@Step` (Allure).

```java
@PageObject(name = "Страница входа")
public class LoginPage extends AbstractPage {
    // ...
}
```

Пример fluent-шагов страницы (шаблон `{this.name}` подставляется автоматически):

```java
@Step("Открываю {this.name} по адресу '{0}'")
public <T extends AbstractPage> T open(String url) {
    page.navigate(url);
    return self();
}
```

Цепочка на уровне страницы:

```java
LoginPage loginPage = PlaywrightPageFactory.create(page, LoginPage.class);
loginPage.open("https://example.com/login")
        .fill("#username", "user")
        .fill("#password", "pass")
        .click("#submit");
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

## Фреймы (`@Frame`)

`@Frame` задаёт переход в отдельный документ (iframe). Фабрика создаёт
`FrameLocator`, а локаторы внутри фрейма указывают это поле как `parent`.

```java
@Frame("#payment-iframe")
public PaymentFrame paymentFrame;   // FrameLocator по #payment-iframe

@FindByTestId(value = "card-number", parent = "paymentFrame")
public Locator cardNumber;          // ищется ВНУТРИ фрейма
```

`parent` (вложенность в одном документе) и `@Frame` (другой документ)
дополняют друг друга и используются вместе. Поддерживаются как поля типа
`FrameLocator`, так и наследники обёртки `UiFrame`.

## Обёртка `UiElement`

`UiElement<T extends UiElement<T>>` — обёртка над Playwright `Locator`, добавляющая
человекочитаемое название элемента и авто-описание действий через аннотацию
Allure `@Step`. Проверки вынесены в интерфейс `Assertable<T>` (реализация по
умолчанию через `default`-методы).

### Поля

- `locator` — исходный локатор
- `elementTitle` — название элемента в формате `Класс:Название`

### Значение `elementTitle`

Задаётся аннотацией `@ElementTitle`:

- на поле — задаёт название конкретного элемента;
- на классе-наследнике `UiElement` — задаёт название типа по умолчанию.

### `@Step` (Allure) действий и проверок

На методах обёртки стоит аннотация Allure `@Step`. Allure подставляет в строку шага:

- `{this.elementTitle}` — название элемента (поле обёртки);
- `{0}`, `{1}`, … — значения параметров метода.

Пример шага действия:

```java
@Step("Пользователь выполняет 'клик' по [{this.elementTitle}]")
public T click() {
    locator.click();
    return self();
}
```

При вызове `signInButton.click()` шаг будет:
`Пользователь выполняет 'клик' по [Button:Кнопка «Войти»]`.

Пример проверки (`Assertable`):

```java
@Step("Проверка: элемент [{this.elementTitle}] видим")
default T assertIsVisible() {
    PlaywrightAssertions.assertThat(getLocator()).isVisible();
    return self();
}
```

Доступны fluent-проверки на базе `PlaywrightAssertions`: `assertIsVisible`,
`assertIsEnabled`, `assertHasText`, `assertHasValue`, `assertContainsText`,
`assertHasCount`, `assertHasAttribute`, `assertHasRole` и др.

> Для отображения шагов `@Step` в отчёте подключите `aspectjweaver` javaagent
> (`-javaagent:aspectjweaver.jar`) при запуске тестов и зависимости
> `io.qameta.allure:allure-java-commons` / `allure-junit5`.

### Наследники и `@FindBy*`

Наследник обёртки объявляется так:

```java
@ElementTitle("Кнопка")
public class Button extends UiElement<Button> { }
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

## Готовые веб-элементы

PlaywrightForge поставляется с набором типизированных элементов, наследующих
`UiElement`. Фабрика поддерживает их автоматически — достаточно указать тип поля
и `@FindBy*`.

| Элемент        | Назначение                          | Типичные методы                                |
|----------------|-------------------------------------|------------------------------------------------|
| `Button`       | Кнопка                              | `clickButton()`, `doubleClick()`              |
| `Input`        | Однострочное поле                   | `fillSequentially()`, `fill()`, `fillMasked()`, `pressKey()` |
| `TextArea`     | Многострочное поле                  | `setText()`, `getValue()`                     |
| `Select`       | `<select>`                          | `selectByValue()`, `selectByLabelText()`      |
| `CheckBox`     | Чекбокс                             | `check()`, `uncheck()`, `isChecked()`         |
| `RadioButton`  | Радиокнопка                         | `select()`, `isSelected()`                    |
| `Link`         | Ссылка                              | `clickLink()`, `clickInNewTab()`, `getHref()` |
| `Label`        | Текстовая метка                     | `getText()`                                   |
| `Image`        | Изображение                         | `getSrc()`, `getAlt()`                        |
| `Div`          | Блочный контейнер                   | `getText()`                                   |
| `ItemList`     | `<ul>/<ol>`                         | `getItemTexts()`, `getItemCount()`, `assertItemCount()` |
| `Item`         | `<li>`                              | `getText()`                                   |
| `Table`        | `<table>`                           | `getRowCount()`, `getCellText()`, `assertRowCount()` |
| `FileInput`    | `<input type="file">`               | `uploadFile()`, `uploadFiles()`, `clearFiles()` |
| `DownloadLink` | Ссылка на скачивание                | `download()`, `downloadTo()`, `downloadAndDo()` |

Пример:

```java
import ru.playwright.factory.annotation.*;
import ru.playwright.factory.core.*;
import ru.playwright.factory.element.*;

@PageObject(name = "Форма регистрации")
public class RegisterPage extends AbstractPage {

    @FindByLabel("Email")
    public Input email;

    @FindByRole(role = AriaRole.BUTTON, name = "Submit")
    @ElementTitle("Кнопка отправки")
    public Button submit;

    @FindByTestId("agree-terms")
    public CheckBox agreeTerms;
}
```

Использование:

```java
RegisterPage page = PlaywrightPageFactory.create(browserPage, RegisterPage.class);
page.email.fill("user@example.com");
page.agreeTerms.check();
page.submit.clickButton();
```

#### Загрузка и скачивание файлов

```java
// Загрузка файла через <input type="file">
page.avatarUpload.uploadFile(Path.of("src/test/resources/avatar.png"));
page.avatarUpload.uploadFiles(Path.of("a.pdf"), Path.of("b.pdf"));

// Скачивание файла — сохранить в путь
page.reportDownload.downloadTo(Path.of("build/reports/report.xlsx"));

// Скачивание — получить объект Download и обработать вручную
Download download = page.reportDownload.download();
System.out.println(download.suggestedFilename());
download.saveAs(Path.of("build/" + download.suggestedFilename()));
```

## API-тестирование

Пакет `ru.playwright.factory.api` построен на Playwright `APIRequestContext`:

- `ApiClient.create(playwright, baseUrl)` — контекст с `Accept: application/json`,
  таймаутом и повторами при сетевых ошибках; методы `get/post/put/patch/delete/request`;
- `ApiRequest` — fluent-сборка запроса: `header()`, `query()`, `cookie()`,
  `body()`, `json()`, `send()`;
- `ApiResponse` — чтение JSON и fluent-проверки: `assertStatus`,
  `assertHeaderContains`, `assertBodyContains`, `assertJsonPath`,
  `assertJsonPathExists`, `assertJsonStringNotEmpty`, `assertJsonArraySize`,
  `assertJsonArrayAllFieldEqual`, `assertJsonArrayFieldContains` и др.;
- `ApiExchange` и `client.exchanges()` — история запросов/ответов для watcher-а.

Пример доменного клиента:

```java
public final class ExampleClient implements AutoCloseable {

    private final TestConfig config = TestConfigProvider.get();
    private final ApiClient api;

    public ExampleClient(Playwright playwright) {
        this.api = ApiClient.create(playwright, config.restfulBookerUrl(),
                config.apiTimeoutMs(), config.apiMaxAttempts());
    }

    @Step("Получаю ресурс по id={0}")
    public ApiResponse getItem(int id) {
        return api.get("/items/" + id).send();
    }

    @Override
    public void close() {
        api.close();
    }
}
```

В проекте есть готовые примеры API-тестов: `restfulbooker` (CRUD, авторизация,
токены, очистка созданных данных) и `jsonplaceholder` (ресурсы, фильтры,
вложенные коллекции, параметризованные тесты).

## Конфигурация (Owner)

Настройки, URL и учётные данные вынесены в `src/test/resources/config` и
читаются через Owner (`TestConfig` / `TestConfigProvider`):

- `common.properties` — браузер, `headless`, viewport, таймауты, параметры API,
  флаги видео/трассы и каталог артефактов;
- `test.properties` — URL и учётные данные стенда `test`;
- `preprod.properties` — URL и учётные данные стенда `preprod` (для публичных
  демо-сервисов по умолчанию совпадают с `test` и меняются в этом файле).

Запуск на нужном стенде:

```bash
mvn -o test -Dstand=test
mvn -o test -Dstand=preprod
```

Основные ключи: `herokuapp.url`, `saucedemo.url`, `restfulbooker.url`,
`jsonplaceholder.url`, `herokuapp.basic.*`, `herokuapp.login.*`,
`restfulbooker.*`, `saucedemo.*`. Пароли в Page Object-ах передаются через
`fillMasked()` и не попадают в логи.

## Watcher падений

`ru.playwright.factory.listener.TestFailureWatcher` — JUnit 5 extension,
подключённый к `BaseUiTest`, `restfulbooker.base.BaseApiTest` и
`jsonplaceholder.base.BaseApiTest`. При падении теста в Allure прикрепляются:

- `Лог теста` — ошибка, стектрейс и логи теста;
- ссылка `Текущий URL`;
- `Скриншот`;
- `API запрос` и `API ответ` (для API-тестов, из `ApiClient.exchanges()`);
- `Видео` (WebM);
- `Playwright trace` (ZIP).

UI-базовый класс `ru.playwright.factory.ui.BaseUiTest` записывает видео и
трассу для контекста, сохраняет их при падении и удаляет временные артефакты
после успешных тестов. Новый UI-базовый класс наследуется от `BaseUiTest`;
API-базовый реализует `FailureArtifactProvider` и возвращает
`FailureArtifacts.apiOnly(client.api().exchanges())`.

## Логирование

Логи пишутся через SLF4J + Logback (`src/test/resources/logback-test.xml`):

- классы `src/main` (`ru.playwright.factory.api`, `core`, `element`,
  `annotation`, `listener`) — уровень `DEBUG`;
- классы `src/test` (`herokuapp`, `saucelabs`, `restfulbooker`,
  `jsonplaceholder`, `ru.playwright.factory.ui/config/logging`) — уровень `INFO`.

Логи выводятся в консоль и попадают в `TestLogCollector`, поэтому при падении
теста лог прикрепляется к Allure watcher-ом. Пароли и токены в логи не пишутся.

## Параллельный запуск

JUnit 5 parallel execution настроен в `src/test/resources/junit-platform.properties`:
классы выполняются параллельно, методы внутри класса — последовательно, размер
пула задаётся параметром `junit.jupiter.execution.parallel.config.fixed.parallelism`.
Базовые классы используют `@TestInstance(PER_CLASS)` и собственные
`Playwright`/`Browser`/контекст на тестовый класс, поэтому тесты не делят
состояние между потоками.

## Тестовые наборы

- `src/test/java/herokuapp` — UI-тесты `the-internet.herokuapp.com`;
- `src/test/java/saucelabs` — UI-тесты Sauce Demo;
- `src/test/java/restfulbooker` — API-тесты Restful Booker;
- `src/test/java/jsonplaceholder` — API-тесты JSONPlaceholder.

## Требования

- Java 17+
- Playwright for Java 1.48 (`com.microsoft.playwright:playwright`)
- JUnit Jupiter 5.11 (`junit-jupiter-api`, `junit-jupiter-engine`, `junit-jupiter-params`)
- Allure 2.29 (`allure-java-commons`, `allure-junit5`) и `aspectjweaver` javaagent
  для перехвата `@Step`
- Owner 1.0.12 — конфигурация стендов
- SLF4J 2.0 + Logback 1.5 — логирование
- Maven 3.9+
- Установленные браузеры Playwright (`npx playwright install`)

## Сборка и запуск

```bash
mvn -o -q test-compile
mvn -o test
mvn -o test -Dstand=preprod
mvn -o test -Dtest='herokuapp.tests.AuthPagesTest'
mvn -DskipTests compile
```

## Автор

**Kostin Nikolay Alexandrovich**

- Telegram: [@nikolay_977](https://t.me/nikolay_977)
- E-mail: [nikolay-2708@yandex.ru](mailto:nikolay-2708@yandex.ru)

## Лицензия

[MIT](LICENSE)
