package tests;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pages.LoginPage;
import pages.InventoryPage;
import pages.CartPage;
import pages.CheckoutPage;
import listeners.TestListener;

@Listeners(TestListener.class)
public class CheckoutTest extends BaseTest {

    private static final Logger logger =
            LoggerFactory.getLogger(CheckoutTest.class);

    private static final String BACKPACK =
            "Sauce Labs Backpack";

    private static final String BIKE_LIGHT =
            "Sauce Labs Bike Light";

    private static final BigDecimal BACKPACK_PRICE =
            new BigDecimal("29.99");

    private static final BigDecimal BIKE_LIGHT_PRICE =
            new BigDecimal("9.99");

    private static final BigDecimal TAX_RATE =
            new BigDecimal("0.08");

    // Reusable checkout setup

    private CheckoutPage openCheckout(String... products) {

        logger.info("Preparing checkout scenario");

        LoginPage loginPage = new LoginPage(getDriver());
        InventoryPage inventoryPage = new InventoryPage(getDriver());
        CartPage cartPage = new CartPage(getDriver());
        CheckoutPage checkoutPage = new CheckoutPage(getDriver());

        loginPage.open();
        loginPage.login("standard_user", "secret_sauce");

        inventoryPage.waitForPageToLoad();

        for (String product : products) {
            inventoryPage.addProductToCart(product);
        }

        inventoryPage.openCart();

        cartPage.waitForPageToLoad();

        Assert.assertEquals(
                cartPage.getCartItemCount(),
                products.length,
                "Incorrect number of products before checkout"
        );

        cartPage.proceedToCheckout();

        checkoutPage.waitForInformationPage();

        return checkoutPage;
    }

    private CheckoutPage openCheckoutOverview(
            String... products
    ) {

        CheckoutPage checkoutPage = openCheckout(products);

        checkoutPage.enterCustomerInformation(
                "Robert",
                "Tester",
                "WD17 1AA"
        );

        checkoutPage.clickContinue();

        checkoutPage.waitForOverviewPage();

        return checkoutPage;
    }

    private void assertMoneyEquals(
            BigDecimal actual,
            BigDecimal expected,
            String message
    ) {

        logger.info(
                "Financial validation - Expected: ${}, Actual: ${}",
                expected,
                actual
        );

        Assert.assertEquals(
                actual.compareTo(expected),
                0,
                message + " | Expected: " + expected
                        + " | Actual: " + actual
        );
    }

    // Test 1: Checkout information page

    @Test(groups = {"smoke", "regression"})
    public void testCheckoutInformationPage() {

        logger.info("Scenario: Verify checkout information page");

        CheckoutPage checkoutPage = openCheckout(BACKPACK);

        Assert.assertEquals(
                checkoutPage.getPageTitle(),
                "Checkout: Your Information",
                "Incorrect checkout page title"
        );

        Assert.assertTrue(
                checkoutPage.isCheckoutFormDisplayed(),
                "Checkout form was not displayed"
        );
    }

    // Test 2: Valid customer information

    @Test(groups = {"smoke", "regression"})
    public void testValidCustomerInformation() {

        logger.info("Scenario: Submit valid customer information");

        CheckoutPage checkoutPage =
                openCheckoutOverview(BACKPACK);

        Assert.assertEquals(
                checkoutPage.getPageTitle(),
                "Checkout: Overview",
                "Customer did not reach checkout overview"
        );
    }

    // Tests 3-6: Invalid customer information

    @DataProvider(name = "invalidCheckoutData")
    public Object[][] invalidCheckoutData() {

        return new Object[][] {

            {
                "Missing first name",
                "",
                "Tester",
                "WD17 1AA",
                "Error: First Name is required"
            },

            {
                "Missing last name",
                "Robert",
                "",
                "WD17 1AA",
                "Error: Last Name is required"
            },

            {
                "Missing postal code",
                "Robert",
                "Tester",
                "",
                "Error: Postal Code is required"
            },

            {
                "All customer fields empty",
                "",
                "",
                "",
                "Error: First Name is required"
            }
        };
    }

    @Test(
        dataProvider = "invalidCheckoutData",
        groups = {"regression"}
    )
    public void testInvalidCustomerInformation(
            String scenario,
            String firstName,
            String lastName,
            String postalCode,
            String expectedError
    ) {

        logger.info("Scenario: {}", scenario);

        CheckoutPage checkoutPage = openCheckout(BACKPACK);

        checkoutPage.enterCustomerInformation(
                firstName,
                lastName,
                postalCode
        );

        checkoutPage.clickContinue();

        Assert.assertTrue(
                checkoutPage.isErrorMessageDisplayed(),
                scenario + ": Error message was not displayed"
        );

        String actualError = checkoutPage.getErrorMessage();

        logger.info("Expected error: {}", expectedError);
        logger.info("Actual error: {}", actualError);

        Assert.assertEquals(
                actualError,
                expectedError,
                scenario + ": Incorrect validation message"
        );

        Assert.assertEquals(
                checkoutPage.getPageTitle(),
                "Checkout: Your Information",
                "Invalid information allowed checkout to continue"
        );

        Assert.assertTrue(
                checkoutPage.isCheckoutFormDisplayed(),
                "Checkout form was no longer displayed"
        );
    }

    // Test 7: Cancel checkout

    @Test(groups = {"regression"})
    public void testCancelCheckout() {

        logger.info("Scenario: Cancel checkout and return to cart");

        CheckoutPage checkoutPage = openCheckout(BACKPACK);

        checkoutPage.cancelCheckout();

        CartPage cartPage = new CartPage(getDriver());

        cartPage.waitForPageToLoad();

        Assert.assertEquals(
                cartPage.getPageTitle(),
                "Your Cart",
                "Customer did not return to cart"
        );

        Assert.assertTrue(
                cartPage.isProductInCart(BACKPACK),
                "Product was lost after cancelling checkout"
        );

        Assert.assertEquals(
                cartPage.getCartItemCount(),
                1,
                "Cart quantity changed after cancellation"
        );
    }

    // Test 8: Checkout product count

    @Test(groups = {"regression"})
    public void testCheckoutProductCount() {

        logger.info("Scenario: Verify checkout product count");

        CheckoutPage checkoutPage =
                openCheckoutOverview(BACKPACK, BIKE_LIGHT);

        Assert.assertEquals(
                checkoutPage.getProductCount(),
                2,
                "Incorrect checkout product count"
        );
    }

    // Test 9: Checkout product names

    @Test(groups = {"regression"})
    public void testCheckoutProductNames() {

        logger.info("Scenario: Verify checkout product names");

        CheckoutPage checkoutPage =
                openCheckoutOverview(BACKPACK, BIKE_LIGHT);

        List<String> expectedNames =
                List.of(BACKPACK, BIKE_LIGHT)
                        .stream()
                        .sorted()
                        .toList();

        List<String> actualNames =
                checkoutPage.getProductNames()
                        .stream()
                        .sorted()
                        .toList();

        Assert.assertEquals(
                actualNames,
                expectedNames,
                "Incorrect products displayed during checkout"
        );
    }

    // Test 10: Checkout product prices

    @Test(groups = {"regression"})
    public void testCheckoutProductPrices() {

        logger.info("Scenario: Verify checkout product prices");

        CheckoutPage checkoutPage =
                openCheckoutOverview(BACKPACK, BIKE_LIGHT);

        List<String> names = checkoutPage.getProductNames();

        List<BigDecimal> prices =
                checkoutPage.getProductPrices();

        Assert.assertEquals(names.size(), 2);
        Assert.assertEquals(prices.size(), 2);

        Assert.assertTrue(
                names.contains(BACKPACK),
                "Backpack was missing from checkout"
        );

        Assert.assertTrue(
                names.contains(BIKE_LIGHT),
                "Bike light was missing from checkout"
        );

        assertMoneyEquals(
                prices.get(names.indexOf(BACKPACK)),
                BACKPACK_PRICE,
                "Incorrect backpack price"
        );

        assertMoneyEquals(
                prices.get(names.indexOf(BIKE_LIGHT)),
                BIKE_LIGHT_PRICE,
                "Incorrect bike light price"
        );
    }

    // Test 11: Checkout product quantities

    @Test(groups = {"regression"})
    public void testCheckoutProductQuantities() {

        logger.info("Scenario: Verify checkout product quantities");

        CheckoutPage checkoutPage =
                openCheckoutOverview(BACKPACK, BIKE_LIGHT);

        List<Integer> actualQuantities =
                checkoutPage.getProductQuantities();

        Assert.assertEquals(
                actualQuantities,
                List.of(1, 1),
                "Incorrect checkout product quantities"
        );
    }

    // Test 12: Subtotal calculation

    @Test(groups = {"regression"})
    public void testCheckoutSubtotal() {

        logger.info("Scenario: Validate checkout subtotal");

        CheckoutPage checkoutPage =
                openCheckoutOverview(BACKPACK, BIKE_LIGHT);

        BigDecimal expectedSubtotal =
                BACKPACK_PRICE.add(BIKE_LIGHT_PRICE);

        BigDecimal calculatedSubtotal =
                checkoutPage.calculateExpectedSubtotal();

        assertMoneyEquals(
                calculatedSubtotal,
                expectedSubtotal,
                "Product subtotal calculation is incorrect"
        );

        assertMoneyEquals(
                checkoutPage.getSubtotal(),
                expectedSubtotal,
                "Displayed subtotal is incorrect"
        );
    }

    // Test 13: Tax calculation

    @Test(groups = {"regression"})
    public void testCheckoutTax() {

        logger.info("Scenario: Validate checkout tax");

        CheckoutPage checkoutPage =
                openCheckoutOverview(BACKPACK, BIKE_LIGHT);

        BigDecimal expectedSubtotal =
                BACKPACK_PRICE.add(BIKE_LIGHT_PRICE);

        BigDecimal expectedTax = expectedSubtotal
                .multiply(TAX_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        assertMoneyEquals(
                checkoutPage.getTax(),
                expectedTax,
                "Incorrect checkout tax"
        );
    }

    // Test 14: Final order total

    @Test(groups = {"smoke", "regression"})
    public void testCheckoutTotal() {

        logger.info("Scenario: Validate final order total");

        CheckoutPage checkoutPage =
                openCheckoutOverview(BACKPACK, BIKE_LIGHT);

        BigDecimal expectedSubtotal =
                BACKPACK_PRICE.add(BIKE_LIGHT_PRICE);

        BigDecimal expectedTax = expectedSubtotal
                .multiply(TAX_RATE)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal expectedTotal =
                expectedSubtotal.add(expectedTax);

        assertMoneyEquals(
                checkoutPage.getTotal(),
                expectedTotal,
                "Incorrect final order total"
        );

        assertMoneyEquals(
                checkoutPage.getTotal(),
                checkoutPage.calculateExpectedTotal(),
                "Displayed order total does not match item calculations"
        );
    }

    // Test 15: End-to-end purchase

    @Test(groups = {"smoke", "regression", "e2e"})
    public void testCompletePurchase() {

        logger.info("Scenario: Complete end-to-end purchase");

        CheckoutPage checkoutPage =
                openCheckoutOverview(BACKPACK, BIKE_LIGHT);

        assertMoneyEquals(
                checkoutPage.getTotal(),
                new BigDecimal("43.18"),
                "Incorrect purchase total"
        );

        checkoutPage.finishCheckout();

        Assert.assertEquals(
                checkoutPage.getPageTitle(),
                "Checkout: Complete!",
                "Incorrect completion page title"
        );

        Assert.assertTrue(
                checkoutPage.isOrderConfirmationDisplayed(),
                "Order confirmation was not displayed"
        );

        Assert.assertEquals(
                checkoutPage.getConfirmationHeader(),
                "Thank you for your order!",
                "Incorrect order confirmation header"
        );

        Assert.assertEquals(
                checkoutPage.getConfirmationMessage(),
                "Your order has been dispatched, and will arrive just as fast as the pony can get there!",
                "Incorrect order confirmation message"
        );

        logger.info("Order completed successfully");

        checkoutPage.returnToInventory();

        InventoryPage inventoryPage =
                new InventoryPage(getDriver());

        inventoryPage.waitForPageToLoad();

        Assert.assertEquals(
                inventoryPage.getPageTitle(),
                "Products",
                "Customer did not return to inventory"
        );

        Assert.assertTrue(
                inventoryPage.isInventoryDisplayed(),
                "Product inventory was not displayed"
        );

        Assert.assertTrue(
                inventoryPage.isCartEmpty(),
                "Shopping cart was not cleared after purchase"
        );

        logger.info("End-to-end purchase validations completed");
    }
}