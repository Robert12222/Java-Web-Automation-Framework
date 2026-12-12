package stepdefinitions;

import hooks.CucumberHooks;

import pages.LoginPage;
import pages.InventoryPage;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import org.testng.Assert;

public class LoginSteps {

    private LoginPage loginPage;
    private InventoryPage inventoryPage;

    @Given("the user is on the login page")
    public void openLoginPage() {

        loginPage = new LoginPage(
                CucumberHooks.getDriver()
        );

        loginPage.open();

        Assert.assertTrue(
                loginPage.isLoginPageDisplayed(),
                "Login page should be displayed"
        );
    }

    @When("the user logs in with username {string} and password {string}")
    public void login(String username, String password) {

        loginPage.login(username, password);
    }

    @Then("the products page should be displayed")
    public void verifyProductsPage() {

        inventoryPage = new InventoryPage(
                CucumberHooks.getDriver()
        );

        inventoryPage.waitForPageToLoad();

        Assert.assertEquals(
                inventoryPage.getPageTitle(),
                "Products",
                "Incorrect page title"
        );

        Assert.assertTrue(
                inventoryPage.isInventoryDisplayed(),
                "Inventory should be displayed"
        );
    }

    @Then("the login error should contain {string}")
    public void verifyLoginError(String expectedError) {

        Assert.assertTrue(
                loginPage.isErrorMessageDisplayed(),
                "Login error should be displayed"
        );

        Assert.assertTrue(
                loginPage.getErrorMessage().contains(expectedError),
                "Unexpected login error message"
        );
    }
}