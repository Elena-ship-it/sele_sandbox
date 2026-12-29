package base;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.testng.ScreenShooter;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;
import pages.LoginPage;
import pages.EmailPage;
import utils.TestListener;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

@Listeners({TestListener.class, ScreenShooter.class})
public class BaseTest {
    protected LoginPage loginPage;
    protected EmailPage emailPage;
    protected static Properties config;

    @BeforeSuite
    public void globalSetup() {
        ScreenShooter.captureSuccessfulTests = false;
        config = new Properties();
        // Не хранить пароли в Git. Локальный файл игнорируется .gitignore.
        try (InputStream input = BaseTest.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input != null) {
                config.load(input);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать config.properties", e);
        }
    }

    @BeforeMethod
    public void setup() {
        Configuration.browser = "chrome";
        Configuration.timeout = 10000;
        Configuration.headless = false;
        Configuration.baseUrl = "https://pr-cy.ru";
        Configuration.browserSize = "1920x1080";
        Configuration.holdBrowserOpen = false;

        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 2);
        options.setExperimentalOption("prefs", prefs);
        Configuration.browserCapabilities = options;

        loginPage = new LoginPage();
        emailPage = new EmailPage();
    }

    protected String getProperty(String key) {
        // Параметры -D имеют приоритет над переменными окружения и локальным файлом.
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key.toUpperCase().replace('.', '_'));
        }
        if ((value == null || value.isBlank()) && config != null) {
            value = config.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Не задана настройка: " + key
                    + ". Используйте переменную окружения USER_EMAIL/USER_PASSWORD "
                    + "или локальный src/test/resources/config.properties");
        }
        return value;
    }
}
