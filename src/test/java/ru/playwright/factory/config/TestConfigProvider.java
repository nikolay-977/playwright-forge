package ru.playwright.factory.config;

import org.aeonbits.owner.ConfigFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;

public final class TestConfigProvider {

    private static final Logger log = LoggerFactory.getLogger(TestConfigProvider.class);
    private static final Set<String> SUPPORTED_STANDS = Set.of("test", "preprod");
    private static final TestConfig CONFIG = load();

    private TestConfigProvider() {
    }

    public static TestConfig get() {
        return CONFIG;
    }

    private static TestConfig load() {
        String stand = System.getProperty("stand", System.getProperty("env", "test"))
                .trim()
                .toLowerCase(Locale.ROOT);
        if (!SUPPORTED_STANDS.contains(stand)) {
            throw new IllegalArgumentException(
                    "Неподдерживаемый стенд '" + stand + "'. Доступны: " + SUPPORTED_STANDS);
        }

        Properties properties = new Properties();
        loadResource("config/common.properties", properties);
        loadResource("config/" + stand + ".properties", properties);
        properties.putAll(System.getProperties());
        properties.setProperty("stand", stand);

        TestConfig config = ConfigFactory.create(TestConfig.class, properties);
        log.info("Загружен конфиг стенда '{}': browser={}, viewport={}x{}, video={}, trace={}",
                stand, config.browser(), config.viewportWidth(), config.viewportHeight(),
                config.videoEnabled(), config.traceEnabled());
        return config;
    }

    private static void loadResource(String resource, Properties target) {
        try (InputStream stream = TestConfigProvider.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IllegalStateException("Не найден конфигурационный файл: " + resource);
            }
            Properties current = new Properties();
            current.load(stream);
            target.putAll(current);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать конфигурационный файл: " + resource, e);
        }
    }
}
