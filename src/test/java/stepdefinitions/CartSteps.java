package stepdefinitions;

import hooks.CucumberHooks;
import pages.InventoryPage;

import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.datatable.DataTable;

import org.testng.Assert;

import java.util.List;

public class CartSteps {

    private InventoryPage getInventoryPage() {

        return new InventoryPage(
                CucumberHooks.getDriver()
        );
    }

    @When("the user adds {string} to the cart")
    public void addProduct(String productName) {

        getInventoryPage().addProductToCart(productName);
    }

    @When("the user adds the following products to the cart:")
    public void addMultipleProducts(DataTable dataTable) {

        List<String> products =
                dataTable.asList(String.class);

        for (String product : products) {

            getInventoryPage().addProductToCart(product);
        }
    }

    @When("the user removes {string} from the cart")
    public void removeProduct(String productName) {

        getInventoryPage().removeProductFromCart(productName);
    }

    @Then("the cart should contain {int} item(s)")
    public void verifyCartCount(int expectedCount) {

        Assert.assertEquals(
                getInventoryPage().getCartItemCount(),
                expectedCount,
                "Unexpected shopping cart item count"
        );
    }

    @Then("the cart should be empty")
    public void verifyCartIsEmpty() {

        Assert.assertTrue(
                getInventoryPage().isCartEmpty(),
                "Shopping cart should be empty"
        );
    }
}