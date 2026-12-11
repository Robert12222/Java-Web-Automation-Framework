package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BasePage {

    private static final Logger logger =
            LoggerFactory.getLogger(BasePage.class);

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    public BasePage(WebDriver driver) {

        this.driver = driver;

        this.wait = new WebDriverWait(
                driver, Duration.ofSeconds(10)
        );

        this.wait.pollingEvery(Duration.ofMillis(250));

        this.wait.ignoring(
                StaleElementReferenceException.class
        );
    }

    protected WebElement waitForVisibility(By locator) {

        logger.debug("Waiting for element visibility: {}", locator);

        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        );
    }

    protected WebElement waitForClickable(By locator) {

        logger.debug("Waiting for clickable element: {}", locator);

        return wait.until(
                ExpectedConditions.elementToBeClickable(locator)
        );
    }

    protected void click(By locator) {

        logger.info("Clicking element: {}", locator);

        wait.until(currentDriver -> {

            WebElement element =
                    currentDriver.findElement(locator);

            if (!element.isDisplayed() || !element.isEnabled()) {

                return false;
            }

            element.click();

            return true;
        });
    }

    protected void enterText(By locator, String text) {

        logger.info("Entering text into element: {}", locator);

        wait.until(currentDriver -> {

            WebElement element =
                    currentDriver.findElement(locator);

            if (!element.isDisplayed() || !element.isEnabled()) {

                return false;
            }

            element.clear();
            element.sendKeys(text);

            return true;
        });
    }

    protected String getText(By locator) {

        logger.debug("Retrieving text from element: {}", locator);

        return wait.until(currentDriver -> {

            WebElement element =
                    currentDriver.findElement(locator);

            if (!element.isDisplayed()) {

                return null;
            }

            return element.getText();
        });
    }

    protected boolean isDisplayed(By locator) {

        try {

            waitForVisibility(locator);

            logger.debug("Element displayed: {}", locator);

            return true;

        } catch (TimeoutException e) {

            logger.warn("Element was not displayed: {}", locator);

            return false;
        }
    }

    protected void waitForUrlContains(String text) {

        logger.info("Waiting for URL to contain: {}", text);

        wait.until(ExpectedConditions.urlContains(text));
    }
}