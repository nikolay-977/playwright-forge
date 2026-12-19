package ru.playwright.factory;

/**
 * Исключение, выбрасываемое фабрикой Page Object при невозможности
 * создать инстанс или инжектировать локаторы.
 */
public class PageObjectFactoryException extends RuntimeException {

    public PageObjectFactoryException(String message, Throwable cause) {
        super(message, cause);
    }

    public PageObjectFactoryException(String message) {
        super(message);
    }
}