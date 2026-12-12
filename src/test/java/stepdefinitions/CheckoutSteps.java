package stepdefinitions;

import hooks.CucumberHooks;

import pages.InventoryPage;
import pages.CartPage;
import pages.CheckoutPage;

import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.datatable.DataTable;

import org.testng.Assert;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CheckoutSteps {

    private InventoryPage getInventoryPage() {

        return new InventoryPage(
                CucumberHooks.getDriver()
        );
    }

    private CartPage getCartPage() {

        return new CartPage(
                CucumberHooks.getDriver()
        );
    }

    private CheckoutPage getCheckoutPage() {

        return new CheckoutPage(
                CucumberHooks.getDriver()
        );
    }

    @When("the user opens the shopping cart")
    public void openShoppingCart() {

        getInventoryPage().openCart();
    }

    @When("the user proceeds to checkout")
    public void proceedToCheckout() {

        getCartPage().proceedToCheckout();

        getCheckoutPage().waitForInformationPage();

        Assert.assertTrue(
                getCheckoutPage().isCheckoutFormDisplayed(),
                "Checkout form should be displayed"
        );
    }

    @When("the user enters first name {string}, last name {string} and postal code {string}")
    public void enterCustomerInformation(
            String firstName,
            String lastName,
            String postalCode
    ) {

        getCheckoutPage().enterCustomerInformation(
                firstName,
                lastName,
                postalCode
        );
    }

    @When("the user continues checkout")
    public void continueCheckout() {

        getCheckoutPage().clickContinue();
    }

    @Then("the checkout error should contain {string}")
    public void verifyCheckoutError(String expectedError) {

        CheckoutPage checkoutPage = getCheckoutPage();

        Assert.assertTrue(
                checkoutPage.isErrorMessageDisplayed(),
                "Checkout error should be displayed"
        );

        Assert.assertTrue(
                checkoutPage.getErrorMessage()
                        .contains(expectedError),
                "Unexpected checkout error message"
        );
    }

    @When("the user cancels checkout")
    public void cancelCheckout() {

        getCheckoutPage().cancelCheckout();
    }

    @Then("the shopping cart page should be displayed")
    public void verifyShoppingCartPage() {

        CartPage cartPage = getCartPage();

        cartPage.waitForPageToLoad();

        Assert.assertEquals(
                cartPage.getPageTitle(),
                "Your Cart"
        );

        Assert.assertTrue(
                cartPage.isCartDisplayed(),
                "Shopping cart should be displayed"
        );
    }

    @Then("the shopping cart should contain {string}")
    public void verifyProductInCart(String productName) {

        Assert.assertTrue(
                getCartPage().isProductInCart(productName),
                "Expected product is missing from cart"
        );
    }

    @Then("the order overview should be displayed")
    public void verifyOrderOverview() {

        CheckoutPage checkoutPage = getCheckoutPage();

        checkoutPage.waitForOverviewPage();

        Assert.assertEquals(
                checkoutPage.getPageTitle(),
                "Checkout: Overview"
        );
    }

    @Then("the order should contain the following products:")
    public void verifyOrderProducts(DataTable dataTable) {

        List<String> expectedProducts =
                new ArrayList<>(
                        dataTable.asList(String.class)
                );

        List<String> actualProducts =
                new ArrayList<>(
                        getCheckoutPage().getProductNames()
                );

        expectedProducts.sort(Comparator.naturalOrder());
        actualProducts.sort(Comparator.naturalOrder());

        Assert.assertEquals(
                actualProducts,
                expectedProducts,
                "Order products do not match"
        );
    }

    @Then("the order totals should be correct")
    public void verifyOrderTotals() {

        CheckoutPage checkoutPage = getCheckoutPage();

        Assert.assertEquals(
                checkoutPage.getSubtotal().compareTo(
                        checkoutPage.calculateExpectedSubtotal()
                ),
                0,
                "Incorrect order subtotal"
        );

        Assert.assertEquals(
                checkoutPage.getTotal().compareTo(
                        checkoutPage.calculateExpectedTotal()
                ),
                0,
                "Incorrect order total"
        );
    }

    @When("the user completes the purchase")
    public void completePurchase() {

        getCheckoutPage().finishCheckout();
    }

    @Then("the order confirmation should be displayed")
    public void verifyOrderConfirmation() {

        CheckoutPage checkoutPage = getCheckoutPage();

        checkoutPage.waitForCompletionPage();

        Assert.assertTrue(
                checkoutPage.isOrderConfirmationDisplayed(),
                "Order confirmation should be displayed"
        );

        Assert.assertEquals(
                checkoutPage.getConfirmationHeader(),
                "Thank you for your order!"
        );
    }

    @When("the user returns to the products page")
    public void returnToProducts() {

        getCheckoutPage().returnToInventory();
    }
}