package hooks;

import drivers.DriverFactory;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.OutputType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CucumberHooks {

    private static final Logger logger =
            LoggerFactory.getLogger(CucumberHooks.class);

    private static final ThreadLocal<WebDriver> driver =
            new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driver.get();
    }

    @Before
    public void setUp() {

        logger.info(
                "Starting Cucumber browser session | Thread: {}",
                Thread.currentThread().getName()
        );

        driver.set(DriverFactory.createDriver());
    }

    @After
    public void tearDown(Scenario scenario) {

        WebDriver browser = driver.get();

        try {

            if (browser != null && scenario.isFailed()) {

                try {

                    if (browser instanceof TakesScreenshot screenshotDriver) {

                        byte[] screenshot =
                                screenshotDriver.getScreenshotAs(
                                        OutputType.BYTES
                                );

                        scenario.attach(
                                screenshot,
                                "image/png",
                                "Failure screenshot"
                        );

                        logger.info("Failure screenshot attached");
                    }

                } catch (RuntimeException exception) {

                    logger.warn(
                            "Unable to capture failure screenshot",
                            exception
                    );
                }
            }

        } finally {

            try {

                if (browser != null) {

                    logger.info("Closing Cucumber browser session");

                    browser.quit();

                    logger.info("Browser session closed successfully");
                }

            } finally {

                driver.remove();

                logger.info("WebDriver removed from thread");
            }
        }
    }
}