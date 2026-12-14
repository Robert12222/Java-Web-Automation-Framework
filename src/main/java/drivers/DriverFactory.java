
package drivers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.time.Duration;
import org.openqa.selenium.PageLoadStrategy;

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

    private static boolean isLinux() {

        return System.getProperty("os.name")
                .toLowerCase(Locale.ROOT)
                .contains("linux");
    }

    private static String resolveBravePath() {

        // Priority 1: Maven system property
        String configuredPath = System.getProperty("brave.path");

        // Priority 2: Environment variable
        if (configuredPath == null || configuredPath.isBlank()) {
            configuredPath = System.getenv("BRAVE_PATH");
        }

        if (configuredPath != null && !configuredPath.isBlank()) {

            Path path = Path.of(configuredPath);

            if (!Files.isRegularFile(path)) {

                throw new IllegalStateException(
                        "Configured Brave executable not found: "
                                + configuredPath
                );
            }

            logger.info("Using configured Brave executable: {}", path);

            return path.toAbsolutePath().toString();
        }

        // Priority 3: Operating system discovery
        String os = System.getProperty("os.name")
                .toLowerCase(Locale.ROOT);

        List<Path> candidates = new ArrayList<>();

        if (os.contains("win")) {

            addWindowsBravePath(
                    candidates,
                    System.getenv("ProgramFiles")
            );

            addWindowsBravePath(
                    candidates,
                    System.getenv("ProgramFiles(x86)")
            );

            addWindowsBravePath(
                    candidates,
                    System.getenv("LOCALAPPDATA")
            );

        } else if (os.contains("linux")) {

            candidates.add(Path.of("/usr/bin/brave-browser"));
            candidates.add(Path.of("/usr/bin/brave-browser-stable"));
            candidates.add(Path.of("/usr/bin/brave"));
            candidates.add(Path.of("/opt/brave.com/brave/brave"));

        } else if (os.contains("mac")) {

            candidates.add(Path.of(
                    "/Applications/Brave Browser.app/Contents/MacOS/Brave Browser"
            ));

            candidates.add(Path.of(
                    System.getProperty("user.home"),
                    "Applications",
                    "Brave Browser.app",
                    "Contents",
                    "MacOS",
                    "Brave Browser"
            ));
        }

        for (Path candidate : candidates) {

            if (Files.isRegularFile(candidate)) {

                logger.info(
                        "Automatically discovered Brave executable: {}",
                        candidate
                );

                return candidate.toAbsolutePath().toString();
            }
        }

        throw new IllegalStateException(
                "Brave executable not found on " + os
                        + ". Install Brave or configure "
                        + "-Dbrave.path or BRAVE_PATH."
        );
    }

    private static void addWindowsBravePath(
            List<Path> candidates,
            String baseDirectory
    ) {

        if (baseDirectory != null && !baseDirectory.isBlank()) {

            candidates.add(Path.of(
                    baseDirectory,
                    "BraveSoftware",
                    "Brave-Browser",
                    "Application",
                    "brave.exe"
            ));
        }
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
        logger.info("Operating system: {}", System.getProperty("os.name"));

        WebDriver driver;

        switch (browser) {

            case "chrome":

                ChromeOptions chromeOptions = new ChromeOptions();

                chromeOptions.setPageLoadStrategy(PageLoadStrategy.EAGER);

                chromeOptions.setExperimentalOption(
                        "prefs",
                        getChromiumPreferences()
                );

                if (headless) {

                    chromeOptions.addArguments("--headless=new");
                    chromeOptions.addArguments("--window-size=1920,1080");

                    if (isLinux()) {
                        chromeOptions.addArguments("--disable-dev-shm-usage");
                    }
                }

                driver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":

                FirefoxOptions firefoxOptions = new FirefoxOptions();

                firefoxOptions.setPageLoadStrategy(PageLoadStrategy.EAGER);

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

                edgeOptions.setPageLoadStrategy(PageLoadStrategy.EAGER);

                edgeOptions.setExperimentalOption(
                        "prefs",
                        getChromiumPreferences()
                );

                if (headless) {

                    edgeOptions.addArguments("--headless=new");
                    edgeOptions.addArguments("--window-size=1920,1080");

                    if (isLinux()) {
                        edgeOptions.addArguments("--disable-dev-shm-usage");
                    }
                }

                driver = new EdgeDriver(edgeOptions);
                break;

            case "brave":

                String bravePath = resolveBravePath();

                ChromeOptions braveOptions = new ChromeOptions();

                braveOptions.setPageLoadStrategy(PageLoadStrategy.EAGER);

                braveOptions.setBinary(bravePath);

                braveOptions.setExperimentalOption(
                        "prefs",
                        getChromiumPreferences()
                );

                if (headless) {

                    braveOptions.addArguments("--headless=new");
                    braveOptions.addArguments("--window-size=1920,1080");

                    if (isLinux()) {
                        braveOptions.addArguments("--disable-dev-shm-usage");
                    }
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

            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
            driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
            driver.manage().timeouts().implicitlyWait(Duration.ZERO);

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
