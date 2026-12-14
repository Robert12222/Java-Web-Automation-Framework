package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoginPage extends BasePage {

    private static final Logger logger =
            LoggerFactory.getLogger(LoginPage.class);

    private final By usernameInput = By.id("user-name");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorMessage = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void open() {

        logger.info("Opening SauceDemo login page");

        driver.get("https://www.saucedemo.com/");

        waitForVisibility(usernameInput);
        waitForVisibility(passwordInput);
        waitForVisibility(loginButton);

        logger.info("Login page loaded successfully");
    }

    public void enterUsername(String username) {

        logger.info(
                "Entering username: {}",
                username.isEmpty() ? "[EMPTY]" : username
        );

        enterText(usernameInput, username);
    }

    public void enterPassword(String password) {

        logger.info(
                "Entering password: {}",
                password.isEmpty() ? "[EMPTY]" : "********"
        );

        enterText(passwordInput, password);
    }

    public void clickLogin() {

        logger.info("Submitting login form");

        click(loginButton);
    }

    public void login(String username, String password) {

        logger.info("Executing login attempt");

        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public boolean isLoginPageDisplayed() {
        return isDisplayed(loginButton);
    }

    public String getErrorMessage() {
        return getText(errorMessage);
    }

    public boolean isErrorMessageDisplayed() {
        return isDisplayed(errorMessage);
    }
}