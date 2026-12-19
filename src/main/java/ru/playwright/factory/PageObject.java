package ru.playwright.factory;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Маркирует класс как Page Object. Фабрика использует эту аннотацию, чтобы
 * инжектировать Playwright {@code Page} в поля типа {@code Page}/локаторы.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface PageObject {
}