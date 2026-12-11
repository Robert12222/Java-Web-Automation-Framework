package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.annotations.Listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pages.LoginPage;
import pages.InventoryPage;
import pages.SessionPage;
import listeners.TestListener;

@Listeners(TestListener.class)
public class SessionTest extends BaseTest {

    private static final Logger logger =
            LoggerFactory.getLogger(SessionTest.class);

    private static final String BASE_URL =
            "https://www.saucedemo.com/";

    private void loginToInventory() {

        LoginPage loginPage = new LoginPage(getDriver());
        InventoryPage inventoryPage = new InventoryPage(getDriver());

        loginPage.open();
        loginPage.login("standard_user", "secret_sauce");

        inventoryPage.waitForPageToLoad();

        Assert.assertTrue(
                inventoryPage.isInventoryDisplayed(),
                "Inventory was not displayed after login"
        );
    }

    private void verifyLoggedOut() {

        SessionPage sessionPage = new SessionPage(getDriver());

        Assert.assertTrue(
                sessionPage.isLoggedOut(),
                "User was not redirected to login page"
        );

        Assert.assertEquals(
                sessionPage.getCurrentUrl(),
                BASE_URL,
                "Incorrect URL after logout or redirection"
        );
    }

    private void verifyProtectedPageAccess(String page) {

        SessionPage sessionPage = new SessionPage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());

        loginPage.open();

        sessionPage.openProtectedPage(page);

        verifyLoggedOut();

        Assert.assertTrue(
                loginPage.isErrorMessageDisplayed(),
                "Access restriction error was not displayed"
        );

        String expectedError =
                "Epic sadface: You can only access '/"
                + page
                + "' when you are logged in.";

        Assert.assertEquals(
                loginPage.getErrorMessage(),
                expectedError,
                "Incorrect access restriction error"
        );

        logger.info("Unauthenticated access blocked: {}", page);
    }

    @Test(groups = {"smoke", "regression"})
    public void testSuccessfulLogout() {

        logger.info("Scenario: Successful logout");

        loginToInventory();

        SessionPage sessionPage = new SessionPage(getDriver());

        sessionPage.logout();

        verifyLoggedOut();

        logger.info("Successful logout validated");
    }

    @Test(groups = {"regression"})
    public void testLoginAfterLogout() {

        logger.info("Scenario: Login again after logout");

        loginToInventory();

        SessionPage sessionPage = new SessionPage(getDriver());
        LoginPage loginPage = new LoginPage(getDriver());
        InventoryPage inventoryPage = new InventoryPage(getDriver());

        sessionPage.logout();

        verifyLoggedOut();

        loginPage.login("standard_user", "secret_sauce");

        inventoryPage.waitForPageToLoad();

        Assert.assertEquals(
                inventoryPage.getPageTitle(),
                "Products",
                "Incorrect page title after logging in again"
        );

        Assert.assertTrue(
                inventoryPage.isInventoryDisplayed(),
                "Inventory was not displayed after re-login"
        );

        logger.info("Re-login successfully validated");
    }

    @Test(groups = {"regression"})
    public void testUnauthenticatedInventoryAccess() {

        logger.info("Scenario: Unauthenticated inventory access");

        verifyProtectedPageAccess("inventory.html");
    }

    @Test(groups = {"regression"})
    public void testUnauthenticatedCartAccess() {

        logger.info("Scenario: Unauthenticated cart access");

        verifyProtectedPageAccess("cart.html");
    }

    @Test(groups = {"regression"})
    public void testUnauthenticatedCheckoutAccess() {

        logger.info("Scenario: Unauthenticated checkout access");

        verifyProtectedPageAccess("checkout-step-one.html");
    }

    @Test(groups = {"regression"})
    public void testBrowserBackAfterLogout() {

        logger.info("Scenario: Browser back after logout");

        loginToInventory();

        SessionPage sessionPage = new SessionPage(getDriver());

        sessionPage.logout();

        verifyLoggedOut();

        sessionPage.navigateBack();

        verifyLoggedOut();

        logger.info("Protected content remains inaccessible");
    }

    @Test(groups = {"regression"})
    public void testSessionPersistsAfterRefresh() {

        logger.info("Scenario: Session persists after refresh");

        loginToInventory();

        SessionPage sessionPage = new SessionPage(getDriver());
        InventoryPage inventoryPage = new InventoryPage(getDriver());

        sessionPage.refreshPage();

        inventoryPage.waitForPageToLoad();

        Assert.assertEquals(
                inventoryPage.getPageTitle(),
                "Products",
                "Incorrect page title after refresh"
        );

        Assert.assertTrue(
                inventoryPage.isInventoryDisplayed(),
                "User session was lost after refreshing"
        );

        Assert.assertEquals(
                inventoryPage.getProductCount(),
                6,
                "Incorrect product count after refresh"
        );

        logger.info("Session persistence successfully validated");
    }
}