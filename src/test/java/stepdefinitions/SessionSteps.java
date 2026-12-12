package stepdefinitions;

import hooks.CucumberHooks;
import pages.SessionPage;

import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import org.testng.Assert;

public class SessionSteps {

    private SessionPage getSessionPage() {

        return new SessionPage(
                CucumberHooks.getDriver()
        );
    }

    @When("the user logs out")
    public void logout() {

        getSessionPage().logout();
    }

    @When("the user attempts to access {string} directly")
    public void accessProtectedPage(String page) {

        getSessionPage().openProtectedPage(page);
    }

    @Then("the user should be logged out")
    public void verifyLoggedOut() {

        Assert.assertTrue(
                getSessionPage().isLoggedOut(),
                "User should be redirected to the login page"
        );
    }
}