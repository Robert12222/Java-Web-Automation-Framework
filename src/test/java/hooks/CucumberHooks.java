package hooks;

import drivers.DriverFactory;

import io.cucumber.java.Before;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.OutputType;

public class CucumberHooks {

    private static final ThreadLocal<WebDriver> driver =
            new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driver.get();
    }

    @Before
    public void setUp() {

        driver.set(DriverFactory.createDriver());
    }

    @After
    public void tearDown(Scenario scenario) {

        WebDriver browser = driver.get();

        try {

            if (browser != null && scenario.isFailed()) {

                byte[] screenshot =
                        ((TakesScreenshot) browser)
                                .getScreenshotAs(OutputType.BYTES);

                scenario.attach(
                        screenshot,
                        "image/png",
                        "Failure screenshot"
                );
            }

        } finally {

            try {

                if (browser != null) {
                    browser.quit();
                }

            } finally {
                driver.remove();
            }
        }
    }
}