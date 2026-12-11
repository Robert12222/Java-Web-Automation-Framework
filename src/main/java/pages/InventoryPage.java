
package pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.ExpectedConditions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InventoryPage extends BasePage {

    private static final Logger logger =
            LoggerFactory.getLogger(InventoryPage.class);

    private final By pageTitle = By.className("title");
    private final By inventoryList = By.className("inventory_list");
    private final By inventoryItems = By.className("inventory_item");
    private final By productNames = By.className("inventory_item_name");
    private final By productPrices = By.className("inventory_item_price");

    private final By sortDropdown =
            By.className("product_sort_container");

    private final By productDetailsName =
            By.className("inventory_details_name");

    private final By productDetailsPrice =
            By.className("inventory_details_price");

    private final By backToProducts =
            By.id("back-to-products");

    private final By shoppingCartLink =
            By.className("shopping_cart_link");

    private final By shoppingCartBadge =
            By.className("shopping_cart_badge");

    private final By addToCartButton =
            By.cssSelector("button[data-test^='add-to-cart']");

    private final By removeButton =
            By.cssSelector("button[data-test^='remove']");

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageToLoad() {

        logger.info("Waiting for inventory page to load");

        waitForUrlContains("inventory.html");

        waitForVisibility(inventoryList);

        waitForVisibility(pageTitle);

        logger.info("Inventory page loaded successfully");
    }

    public String getPageTitle() {
        return getText(pageTitle);
    }

    public boolean isInventoryDisplayed() {
        return isDisplayed(inventoryList);
    }

    public int getProductCount() {

        waitForVisibility(inventoryItems);

        int count = driver.findElements(inventoryItems).size();

        logger.info("Number of products displayed: {}", count);

        return count;
    }

    public List<String> getProductNames() {

        waitForVisibility(productNames);

        List<String> names = driver.findElements(productNames)
                .stream()
                .map(WebElement::getText)
                .toList();

        logger.info("Product names: {}", names);

        return names;
    }

    public List<BigDecimal> getProductPrices() {

        waitForVisibility(productPrices);

        List<BigDecimal> prices = driver.findElements(productPrices)
                .stream()
                .map(WebElement::getText)
                .map(price -> price.replace("$", "").trim())
                .map(BigDecimal::new)
                .toList();

        logger.info("Product prices: {}", prices);

        return prices;
    }

    public void openProduct(String productName) {

        logger.info("Opening product: {}", productName);

        waitForVisibility(productNames);

        WebElement product = driver.findElements(productNames)
                .stream()
                .filter(element -> element.getText().equals(productName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found: " + productName
                ));

        product.click();

        waitForUrlContains("inventory-item.html");
        waitForVisibility(productDetailsName);
    }

    public String getProductDetailsName() {
        return getText(productDetailsName);
    }

    public BigDecimal getProductDetailsPrice() {

        return new BigDecimal(
                getText(productDetailsPrice)
                        .replace("$", "")
                        .trim()
        );
    }

    public void returnToInventory() {

        logger.info("Returning to product inventory");

        click(backToProducts);

        waitForPageToLoad();
    }

    public void sortProducts(String sortValue) {

        logger.info("Sorting products using option: {}", sortValue);

        waitForVisibility(sortDropdown);

        Select dropdown = new Select(
                driver.findElement(sortDropdown)
        );

        dropdown.selectByValue(sortValue);
    }

    // Shopping cart functionality

    private WebElement findProduct(String productName) {

        waitForVisibility(inventoryItems);

        return driver.findElements(inventoryItems)
                .stream()
                .filter(item -> item.findElement(productNames)
                        .getText()
                        .equals(productName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found: " + productName
                ));
    }

    public void addProductToCart(String productName) {

        logger.info("Adding product to cart: {}", productName);

        WebElement product = findProduct(productName);

        WebElement button = product.findElement(addToCartButton);

        wait.until(
                ExpectedConditions.elementToBeClickable(button)
        ).click();

        wait.until(d -> !findProduct(productName)
                .findElements(removeButton).isEmpty());

        logger.info("Product added to cart: {}", productName);
    }

    public void removeProductFromCart(String productName) {

        logger.info("Removing product from cart: {}", productName);

        WebElement product = findProduct(productName);

        WebElement button = product.findElement(removeButton);

        wait.until(
                ExpectedConditions.elementToBeClickable(button)
        ).click();

        wait.until(d -> !findProduct(productName)
                .findElements(addToCartButton).isEmpty());

        logger.info("Product removed from cart: {}", productName);
    }

    public int getCartItemCount() {

        waitForVisibility(shoppingCartLink);

        List<WebElement> badges =
                driver.findElements(shoppingCartBadge);

        int count = badges.isEmpty()
                ? 0
                : Integer.parseInt(badges.get(0).getText().trim());

        logger.info("Shopping cart item count: {}", count);

        return count;
    }

    public boolean isCartEmpty() {

        boolean empty = getCartItemCount() == 0;

        logger.info("Shopping cart is empty: {}", empty);

        return empty;
    }

    public void openCart() {

        logger.info("Opening shopping cart");

        click(shoppingCartLink);

        waitForUrlContains("cart.html");
        waitForVisibility(pageTitle);
    }

    public BigDecimal getProductPrice(String productName) {

        WebElement product = findProduct(productName);

        String priceText = product.findElement(productPrices)
                .getText()
                .replace("$", "")
                .trim();

        BigDecimal price = new BigDecimal(priceText);

        logger.info("Product price for {}: ${}", productName, price);

        return price;
    }
}
