
package tests;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.annotations.Listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import pages.LoginPage;
import pages.InventoryPage;
import listeners.TestListener;

@Listeners(TestListener.class)
public class InventoryTest extends BaseTest {

    private static final Logger logger =
            LoggerFactory.getLogger(InventoryTest.class);

    private InventoryPage loginToInventory() {

        LoginPage loginPage = new LoginPage(getDriver());
        InventoryPage inventoryPage = new InventoryPage(getDriver());

        loginPage.open();
        loginPage.login("standard_user", "secret_sauce");

        inventoryPage.waitForPageToLoad();

        return inventoryPage;
    }

    @Test(groups = {"smoke", "regression"})
    public void testProductCount() {

        logger.info("Scenario: Verify product count");

        InventoryPage inventoryPage = loginToInventory();

        Assert.assertEquals(
                inventoryPage.getProductCount(),
                6,
                "Incorrect number of products"
        );
    }

    @Test(groups = {"regression"})
    public void testProductNamesAndPrices() {

        logger.info("Scenario: Verify product names and prices");

        InventoryPage inventoryPage = loginToInventory();

        List<String> names = inventoryPage.getProductNames();
        List<BigDecimal> prices = inventoryPage.getProductPrices();

        Assert.assertEquals(names.size(), 6);
        Assert.assertEquals(prices.size(), 6);

        Assert.assertTrue(
                names.stream().noneMatch(String::isBlank),
                "One or more product names are empty"
        );

        Assert.assertTrue(
                prices.stream().allMatch(
                        price -> price.compareTo(BigDecimal.ZERO) > 0
                ),
                "One or more product prices are invalid"
        );
    }

    @Test(groups = {"regression"})
    public void testOpenProductDetails() {

        logger.info("Scenario: Open product details");

        InventoryPage inventoryPage = loginToInventory();

        inventoryPage.openProduct("Sauce Labs Backpack");

        Assert.assertEquals(
                inventoryPage.getProductDetailsName(),
                "Sauce Labs Backpack",
                "Incorrect product name"
        );

        Assert.assertEquals(
                inventoryPage.getProductDetailsPrice(),
                new BigDecimal("29.99"),
                "Incorrect product price"
        );
    }

    @Test(groups = {"regression"})
    public void testReturnToInventory() {

        logger.info("Scenario: Return to inventory");

        InventoryPage inventoryPage = loginToInventory();

        inventoryPage.openProduct("Sauce Labs Backpack");
        inventoryPage.returnToInventory();

        Assert.assertEquals(
                inventoryPage.getPageTitle(),
                "Products"
        );

        Assert.assertTrue(
                inventoryPage.isInventoryDisplayed(),
                "Inventory was not displayed"
        );

        Assert.assertEquals(
                inventoryPage.getProductCount(),
                6
        );
    }

    @Test(groups = {"regression"})
    public void testSortNamesAscending() {

        logger.info("Scenario: Sort names A to Z");

        InventoryPage inventoryPage = loginToInventory();

        List<String> expected = inventoryPage.getProductNames()
                .stream()
                .sorted()
                .toList();

        inventoryPage.sortProducts("az");

        List<String> actual = inventoryPage.getProductNames();

        Assert.assertEquals(
                actual,
                expected,
                "Products are not sorted A to Z"
        );
    }

    @Test(groups = {"regression"})
    public void testSortNamesDescending() {

        logger.info("Scenario: Sort names Z to A");

        InventoryPage inventoryPage = loginToInventory();

        List<String> expected = inventoryPage.getProductNames()
                .stream()
                .sorted(Comparator.reverseOrder())
                .toList();

        inventoryPage.sortProducts("za");

        List<String> actual = inventoryPage.getProductNames();

        Assert.assertEquals(
                actual,
                expected,
                "Products are not sorted Z to A"
        );
    }

    @Test(groups = {"regression"})
    public void testSortPricesAscending() {

        logger.info("Scenario: Sort prices low to high");

        InventoryPage inventoryPage = loginToInventory();

        List<BigDecimal> expected = inventoryPage.getProductPrices()
                .stream()
                .sorted()
                .toList();

        inventoryPage.sortProducts("lohi");

        List<BigDecimal> actual = inventoryPage.getProductPrices();

        Assert.assertEquals(
                actual,
                expected,
                "Prices are not sorted low to high"
        );
    }

    @Test(groups = {"regression"})
    public void testSortPricesDescending() {

        logger.info("Scenario: Sort prices high to low");

        InventoryPage inventoryPage = loginToInventory();

        List<BigDecimal> expected = inventoryPage.getProductPrices()
                .stream()
                .sorted(Comparator.reverseOrder())
                .toList();

        inventoryPage.sortProducts("hilo");

        List<BigDecimal> actual = inventoryPage.getProductPrices();

        Assert.assertEquals(
                actual,
                expected,
                "Prices are not sorted high to low"
        );
    }
}
