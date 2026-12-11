package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pages.LoginPage;
import pages.InventoryPage;
import listeners.TestListener;

@Listeners(TestListener.class)
public class LoginTest extends BaseTest {

    private static final Logger logger =
            LoggerFactory.getLogger(LoginTest.class);

    @Test(groups = {"smoke", "regression"})
    public void testSuccessfulLogin() {

        logger.info("Scenario: Successful login");

        LoginPage loginPage = new LoginPage(getDriver());
        InventoryPage inventoryPage = new InventoryPage(getDriver());

        loginPage.open();

        logger.info("Validating login page is displayed");

        Assert.assertTrue(
                loginPage.isLoginPageDisplayed(),
                "Login page was not displayed"
        );

        loginPage.login("standard_user", "secret_sauce");

        inventoryPage.waitForPageToLoad();

        logger.info("Validating inventory page title");

        Assert.assertEquals(
                inventoryPage.getPageTitle(),
                "Products",
                "Incorrect inventory page title"
        );

        logger.info("Validating product inventory is displayed");

        Assert.assertTrue(
                inventoryPage.isInventoryDisplayed(),
                "Product inventory was not displayed"
        );

        logger.info("Successful login validations completed");
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {

        return new Object[][] {

            {
                "Invalid username",
                "invalid_user",
                "secret_sauce",
                "Username and password do not match any user in this service"
            },

            {
                "Invalid password",
                "standard_user",
                "wrong_password",
                "Username and password do not match any user in this service"
            },

            {
                "Empty username",
                "",
                "secret_sauce",
                "Username is required"
            },

            {
                "Empty password",
                "standard_user",
                "",
                "Password is required"
            },

            {
                "Both fields empty",
                "",
                "",
                "Username is required"
            },

            {
                "Locked-out user",
                "locked_out_user",
                "secret_sauce",
                "Sorry, this user has been locked out."
            }
        };
    }

    @Test(
        dataProvider = "invalidLoginData",
        groups = {"regression"}
    )
    public void testInvalidLogin(
            String scenario,
            String username,
            String password,
            String expectedError
    ) {

        logger.info("Scenario: {}", scenario);

        LoginPage loginPage = new LoginPage(getDriver());

        loginPage.open();

        loginPage.login(username, password);

        logger.info("Validating error message is displayed");

        Assert.assertTrue(
                loginPage.isErrorMessageDisplayed(),
                scenario + ": Error message was not displayed"
        );

        String actualError = loginPage.getErrorMessage();

        logger.info("Expected error: Epic sadface: {}", expectedError);
        logger.info("Actual error: {}", actualError);

        Assert.assertEquals(
                actualError,
                "Epic sadface: " + expectedError,
                scenario + ": Incorrect error message"
        );

        logger.info("Validating user remains on login page");

        Assert.assertTrue(
                loginPage.isLoginPageDisplayed(),
                scenario + ": User did not remain on login page"
        );

        logger.info("Scenario validations completed: {}", scenario);
    }
}