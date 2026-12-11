package tests;

import java.math.BigDecimal;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.annotations.Listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pages.LoginPage;
import pages.InventoryPage;
import pages.CartPage;
import listeners.TestListener;

@Listeners(TestListener.class)
public class CartTest extends BaseTest {

    private static final Logger logger =
            LoggerFactory.getLogger(CartTest.class);

    private static final String BACKPACK =
            "Sauce Labs Backpack";

    private static final String BIKE_LIGHT =
            "Sauce Labs Bike Light";

    private static final String T_SHIRT =
            "Sauce Labs Bolt T-Shirt";

    private InventoryPage loginToInventory() {

        LoginPage loginPage = new LoginPage(getDriver());
        InventoryPage inventoryPage = new InventoryPage(getDriver());

        loginPage.open();
        loginPage.login("standard_user", "secret_sauce");

        inventoryPage.waitForPageToLoad();

        return inventoryPage;
    }

    @Test(groups = {"smoke", "regression"})
    public void testAddSingleProduct() {

        logger.info("Scenario: Add a single product to cart");

        InventoryPage inventoryPage = loginToInventory();

        Assert.assertTrue(
                inventoryPage.isCartEmpty(),
                "Cart should initially be empty"
        );

        inventoryPage.addProductToCart(BACKPACK);

        Assert.assertEquals(
                inventoryPage.getCartItemCount(),
                1,
                "Incorrect cart quantity"
        );
    }

    @Test(groups = {"regression"})
    public void testAddMultipleProducts() {

        logger.info("Scenario: Add multiple products to cart");

        InventoryPage inventoryPage = loginToInventory();

        inventoryPage.addProductToCart(BACKPACK);
        inventoryPage.addProductToCart(BIKE_LIGHT);
        inventoryPage.addProductToCart(T_SHIRT);

        Assert.assertEquals(
                inventoryPage.getCartItemCount(),
                3,
                "Incorrect cart quantity"
        );

        inventoryPage.openCart();

        CartPage cartPage = new CartPage(getDriver());

        cartPage.waitForPageToLoad();

        Assert.assertEquals(cartPage.getCartItemCount(), 3);

        Assert.assertTrue(cartPage.isProductInCart(BACKPACK));
        Assert.assertTrue(cartPage.isProductInCart(BIKE_LIGHT));
        Assert.assertTrue(cartPage.isProductInCart(T_SHIRT));
    }

    @Test(groups = {"regression"})
    public void testRemoveProductFromInventory() {

        logger.info("Scenario: Remove product from inventory");

        InventoryPage inventoryPage = loginToInventory();

        inventoryPage.addProductToCart(BACKPACK);
        inventoryPage.addProductToCart(BIKE_LIGHT);

        Assert.assertEquals(inventoryPage.getCartItemCount(), 2);

        inventoryPage.removeProductFromCart(BACKPACK);

        Assert.assertEquals(
                inventoryPage.getCartItemCount(),
                1,
                "Cart quantity did not decrease"
        );

        inventoryPage.openCart();

        CartPage cartPage = new CartPage(getDriver());

        cartPage.waitForPageToLoad();

        Assert.assertFalse(
                cartPage.isProductInCart(BACKPACK),
                "Removed product is still in cart"
        );

        Assert.assertTrue(
                cartPage.isProductInCart(BIKE_LIGHT),
                "Remaining product is missing"
        );
    }

    @Test(groups = {"regression"})
    public void testRemoveAllProducts() {

        logger.info("Scenario: Remove all products");

        InventoryPage inventoryPage = loginToInventory();

        inventoryPage.addProductToCart(BACKPACK);
        inventoryPage.addProductToCart(BIKE_LIGHT);

        Assert.assertEquals(inventoryPage.getCartItemCount(), 2);

        inventoryPage.removeProductFromCart(BACKPACK);
        inventoryPage.removeProductFromCart(BIKE_LIGHT);

        Assert.assertTrue(
                inventoryPage.isCartEmpty(),
                "Cart badge should be empty"
        );

        inventoryPage.openCart();

        CartPage cartPage = new CartPage(getDriver());

        cartPage.waitForPageToLoad();

        Assert.assertTrue(
                cartPage.isCartEmpty(),
                "Cart still contains products"
        );
    }

    @Test(groups = {"smoke", "regression"})
    public void testOpenShoppingCart() {

        logger.info("Scenario: Navigate to shopping cart");

        InventoryPage inventoryPage = loginToInventory();

        inventoryPage.addProductToCart(BACKPACK);
        inventoryPage.openCart();

        CartPage cartPage = new CartPage(getDriver());

        cartPage.waitForPageToLoad();

        Assert.assertEquals(
                cartPage.getPageTitle(),
                "Your Cart",
                "Incorrect shopping cart page title"
        );

        Assert.assertTrue(
                cartPage.isCartDisplayed(),
                "Shopping cart was not displayed"
        );
    }

    @Test(groups = {"regression"})
    public void testCartProductName() {

        logger.info("Scenario: Validate cart product name");

        InventoryPage inventoryPage = loginToInventory();

        inventoryPage.addProductToCart(BACKPACK);
        inventoryPage.openCart();

        CartPage cartPage = new CartPage(getDriver());

        cartPage.waitForPageToLoad();

        Assert.assertEquals(
                cartPage.getCartItemCount(),
                1,
                "Incorrect number of cart products"
        );

        Assert.assertTrue(
                cartPage.isProductInCart(BACKPACK),
                "Incorrect product in shopping cart"
        );

        Assert.assertEquals(
                cartPage.getProductQuantity(BACKPACK),
                1,
                "Incorrect product quantity"
        );
    }

    @Test(groups = {"regression"})
    public void testCartProductPrice() {

        logger.info("Scenario: Validate cart product price");

        InventoryPage inventoryPage = loginToInventory();

        BigDecimal expectedPrice =
                inventoryPage.getProductPrice(BACKPACK);

        inventoryPage.addProductToCart(BACKPACK);
        inventoryPage.openCart();

        CartPage cartPage = new CartPage(getDriver());

        cartPage.waitForPageToLoad();

        BigDecimal actualPrice =
                cartPage.getProductPrice(BACKPACK);

        logger.info("Expected price: ${}", expectedPrice);
        logger.info("Actual price: ${}", actualPrice);

        Assert.assertEquals(
                actualPrice,
                expectedPrice,
                "Cart price does not match inventory price"
        );
    }

    @Test(groups = {"regression"})
    public void testContinueShopping() {

        logger.info("Scenario: Continue shopping");

        InventoryPage inventoryPage = loginToInventory();

        inventoryPage.addProductToCart(BACKPACK);
        inventoryPage.openCart();

        CartPage cartPage = new CartPage(getDriver());

        cartPage.waitForPageToLoad();
        cartPage.continueShopping();

        inventoryPage.waitForPageToLoad();

        Assert.assertEquals(
                inventoryPage.getPageTitle(),
                "Products"
        );

        Assert.assertTrue(
                inventoryPage.isInventoryDisplayed(),
                "Inventory was not displayed"
        );

        Assert.assertEquals(
                inventoryPage.getCartItemCount(),
                1,
                "Cart contents were not retained"
        );
    }

    @Test(groups = {"regression"})
    public void testRemoveProductDirectlyFromCart() {

        logger.info("Scenario: Remove product directly from cart");

        InventoryPage inventoryPage = loginToInventory();

        inventoryPage.addProductToCart(BACKPACK);
        inventoryPage.addProductToCart(BIKE_LIGHT);

        inventoryPage.openCart();

        CartPage cartPage = new CartPage(getDriver());

        cartPage.waitForPageToLoad();

        Assert.assertEquals(cartPage.getCartItemCount(), 2);

        cartPage.removeProduct(BACKPACK);

        Assert.assertEquals(
                cartPage.getCartItemCount(),
                1,
                "Incorrect number of remaining products"
        );

        Assert.assertFalse(
                cartPage.isProductInCart(BACKPACK),
                "Removed product is still displayed"
        );

        Assert.assertTrue(
                cartPage.isProductInCart(BIKE_LIGHT),
                "Remaining product is missing"
        );

        Assert.assertEquals(
                inventoryPage.getCartItemCount(),
                1,
                "Cart badge was not updated"
        );
    }
}