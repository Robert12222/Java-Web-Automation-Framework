package stepdefinitions;

import hooks.CucumberHooks;
import pages.InventoryPage;

import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

import org.testng.Assert;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InventorySteps {

    private InventoryPage getInventoryPage() {

        return new InventoryPage(
                CucumberHooks.getDriver()
        );
    }

    @Then("{int} products should be displayed")
    public void verifyProductCount(int expectedCount) {

        Assert.assertEquals(
                getInventoryPage().getProductCount(),
                expectedCount,
                "Unexpected number of products"
        );
    }

    @When("the user sorts products by {string}")
    public void sortProducts(String sortOption) {

        String sortValue = switch (sortOption) {

            case "Name (A to Z)" -> "az";
            case "Name (Z to A)" -> "za";
            case "Price (low to high)" -> "lohi";
            case "Price (high to low)" -> "hilo";

            default -> throw new IllegalArgumentException(
                    "Unsupported sort option: " + sortOption
            );
        };

        getInventoryPage().sortProducts(sortValue);
    }

    @Then("product names should be in ascending order")
    public void verifyNameSorting() {

        List<String> actualNames =
                getInventoryPage().getProductNames();

        List<String> expectedNames =
                new ArrayList<>(actualNames);

        expectedNames.sort(Comparator.naturalOrder());

        Assert.assertEquals(
                actualNames,
                expectedNames,
                "Products are not sorted alphabetically"
        );
    }

    @Then("product prices should be in ascending order")
    public void verifyPriceSorting() {

        List<BigDecimal> actualPrices =
                getInventoryPage().getProductPrices();

        List<BigDecimal> expectedPrices =
                new ArrayList<>(actualPrices);

        expectedPrices.sort(Comparator.naturalOrder());

        Assert.assertEquals(
                actualPrices,
                expectedPrices,
                "Products are not sorted by ascending price"
        );
    }
}