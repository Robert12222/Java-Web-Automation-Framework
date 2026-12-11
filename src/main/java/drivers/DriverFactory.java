
package drivers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DriverFactory {

    private static final Logger logger =
            LoggerFactory.getLogger(DriverFactory.class);

    private static Map<String, Object> getChromiumPreferences() {

        Map<String, Object> preferences = new HashMap<>();

        preferences.put("credentials_enable_service", false);
        preferences.put("profile.password_manager_enabled", false);
        preferences.put("profile.password_manager_leak_detection", false);

        return preferences;
    }

    public static WebDriver createDriver() {

        String browser = System.getProperty("browser", "chrome");

        boolean headless = Boolean.parseBoolean(
                System.getProperty("headless", "false")
        );

        return createDriver(browser, headless);
    }

    public static WebDriver createDriver(
            String browser,
            boolean headless
    ) {

        if (browser == null || browser.isBlank()) {

            throw new IllegalArgumentException(
                    "Browser name must not be empty"
            );
        }

        browser = browser.trim().toLowerCase(Locale.ROOT);

        logger.info(
                "Launching browser: {} | Thread: {}",
                browser,
                Thread.currentThread().getName()
        );

        logger.info("Headless mode: {}", headless);

        WebDriver driver;

        switch (browser) {

            case "chrome":

                ChromeOptions chromeOptions = new ChromeOptions();

                chromeOptions.setExperimentalOption(
                        "prefs",
                        getChromiumPreferences()
                );

                if (headless) {
                    chromeOptions.addArguments("--headless=new");
                    chromeOptions.addArguments("--window-size=1920,1080");
                }

                driver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":

                FirefoxOptions firefoxOptions = new FirefoxOptions();

                firefoxOptions.addPreference(
                        "signon.rememberSignons", false
                );

                firefoxOptions.addPreference(
                        "signon.autofillForms", false
                );

                if (headless) {
                    firefoxOptions.addArguments("-headless");
                    firefoxOptions.addArguments("--width=1920");
                    firefoxOptions.addArguments("--height=1080");
                }

                driver = new FirefoxDriver(firefoxOptions);
                break;

            case "edge":

                EdgeOptions edgeOptions = new EdgeOptions();

                edgeOptions.setExperimentalOption(
                        "prefs",
                        getChromiumPreferences()
                );

                if (headless) {
                    edgeOptions.addArguments("--headless=new");
                    edgeOptions.addArguments("--window-size=1920,1080");
                }

                driver = new EdgeDriver(edgeOptions);
                break;

            case "brave":

                String bravePath = System.getProperty(
                        "brave.path",
                        "C:\\Program Files\\BraveSoftware\\Brave-Browser\\Application\\brave.exe"
                );

                if (!Files.isRegularFile(Path.of(bravePath))) {

                    logger.error(
                            "Brave executable not found: {}", bravePath
                    );

                    throw new IllegalStateException(
                            "Brave executable not found: " + bravePath
                    );
                }

                ChromeOptions braveOptions = new ChromeOptions();

                braveOptions.setBinary(bravePath);

                braveOptions.setExperimentalOption(
                        "prefs",
                        getChromiumPreferences()
                );

                if (headless) {
                    braveOptions.addArguments("--headless=new");
                    braveOptions.addArguments("--window-size=1920,1080");
                }

                driver = new ChromeDriver(braveOptions);
                break;

            default:

                logger.error("Unsupported browser: {}", browser);

                throw new IllegalArgumentException(
                        "Unsupported browser: " + browser
                );
        }

        try {

            if (!headless) {
                driver.manage().window().maximize();
            }

            logger.info(
                    "Browser initialised successfully: {} | Thread: {}",
                    browser,
                    Thread.currentThread().getName()
            );

            return driver;

        } catch (RuntimeException exception) {

            try {
                driver.quit();
            } catch (RuntimeException cleanupException) {
                exception.addSuppressed(cleanupException);
            }

            throw exception;
        }
    }
}
