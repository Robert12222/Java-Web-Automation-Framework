
package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SessionPage extends BasePage {

    private static final Logger logger =
            LoggerFactory.getLogger(SessionPage.class);

    private final By menuButton =
            By.id("react-burger-menu-btn");

    private final By logoutLink =
            By.id("logout_sidebar_link");

    private final By loginButton =
            By.id("login-button");

    private final By inventoryList =
            By.className("inventory_list");

    private final By closeMenuButton =
            By.id("react-burger-cross-btn");

    public SessionPage(WebDriver driver) {
        super(driver);
    }

    public void openMenu() {

        logger.info("Opening navigation menu");

        waitForVisibility(inventoryList);

        WebDriverWait menuWait =
                new WebDriverWait(driver, Duration.ofSeconds(5));

        menuWait.pollingEvery(Duration.ofMillis(250));

        for (int attempt = 1; attempt <= 2; attempt++) {

            logger.info(
                    "Navigation menu opening attempt: {} of 2",
                    attempt
            );

            try {

                if (!isMenuOpen()) {

                    menuWait.until(
                            ExpectedConditions.elementToBeClickable(
                                    menuButton
                            )
                    ).click();
                }

                menuWait.until(
                        ExpectedConditions.visibilityOfElementLocated(
                                closeMenuButton
                        )
                );

                menuWait.until(
                        ExpectedConditions.elementToBeClickable(
                                logoutLink
                        )
                );

                logger.info("Navigation menu opened successfully");

                return;

            } catch (TimeoutException exception) {

                logger.warn(
                        "Navigation menu did not become ready on attempt {}",
                        attempt
                );

                if (attempt == 2) {

                    logger.error(
                            "Navigation menu failed to open after 2 attempts"
                    );

                    throw exception;
                }
            }
        }
    }

    private boolean isMenuOpen() {

        return Boolean.TRUE.equals(
                ExpectedConditions
                        .visibilityOfElementLocated(logoutLink)
                        .apply(driver) != null
        );
    }

    public void logout() {

        logger.info("Logging out of SauceDemo");

        openMenu();

        click(logoutLink);

        waitForVisibility(loginButton);

        logger.info("Logout completed");
    }

    public void openProtectedPage(String page) {

        logger.info("Attempting to access protected page: {}", page);

        driver.get("https://www.saucedemo.com/" + page);
    }

    public void refreshPage() {

        logger.info("Refreshing current page");

        driver.navigate().refresh();
    }

    public void navigateBack() {

        logger.info("Navigating back using browser history");

        driver.navigate().back();
    }

    public String getCurrentUrl() {

        return driver.getCurrentUrl();
    }

    public boolean isLoggedOut() {

        return isDisplayed(loginButton);
    }
}
