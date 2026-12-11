
package tests;

import drivers.DriverFactory;
import utils.BrowserConfig;

import org.openqa.selenium.WebDriver;

import org.testng.ITestContext;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BaseTest {

    private static final Logger logger =
            LoggerFactory.getLogger(BaseTest.class);

    private static final ThreadLocal<WebDriver> driver =
            new ThreadLocal<>();

    public WebDriver getDriver() {

        return driver.get();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp(ITestContext context) {

        String browserName =
                BrowserConfig.getBrowser(context);

        boolean headless =
                BrowserConfig.isHeadless();

        logger.info(
                "Initialising test environment | Browser: {} | Thread: {}",
                browserName,
                Thread.currentThread().getName()
        );

        WebDriver browser = DriverFactory.createDriver(
                browserName,
                headless
        );

        driver.set(browser);

        logger.info(
                "WebDriver assigned | Browser: {} | Thread: {}",
                browserName,
                Thread.currentThread().getName()
        );
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {

        WebDriver browser = driver.get();

        try {

            if (browser != null) {

                logger.info(
                        "Closing browser session | Thread: {}",
                        Thread.currentThread().getName()
                );

                browser.quit();

                logger.info(
                        "Browser session closed successfully"
                );
            }

        } finally {

            driver.remove();

            logger.info(
                    "WebDriver removed from thread: {}",
                    Thread.currentThread().getName()
            );
        }
    }
}
