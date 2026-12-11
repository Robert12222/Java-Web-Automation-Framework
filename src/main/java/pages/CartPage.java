package pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.ExpectedConditions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CartPage extends BasePage {

    private static final Logger logger =
            LoggerFactory.getLogger(CartPage.class);

    private final By pageTitle =
            By.className("title");

    private final By cartList =
            By.className("cart_list");

    private final By cartItems =
            By.className("cart_item");

    private final By productNames =
            By.className("inventory_item_name");

    private final By productPrices =
            By.className("inventory_item_price");

    private final By productQuantity =
            By.className("cart_quantity");

    private final By removeButton =
            By.cssSelector("button[data-test^='remove']");

    private final By continueShoppingButton =
            By.id("continue-shopping");

    private final By checkoutButton =
            By.id("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void waitForPageToLoad() {

        logger.info("Waiting for shopping cart page to load");

        waitForUrlContains("cart.html");
        waitForVisibility(pageTitle);
        waitForVisibility(cartList);
    }

    public String getPageTitle() {

        return getText(pageTitle);
    }

    public boolean isCartDisplayed() {

        return isDisplayed(cartList);
    }

    public int getCartItemCount() {

        waitForVisibility(cartList);

        int count = driver.findElements(cartItems).size();

        logger.info("Number of products in cart: {}", count);

        return count;
    }

    public boolean isCartEmpty() {

        boolean empty = getCartItemCount() == 0;

        logger.info("Shopping cart is empty: {}", empty);

        return empty;
    }

    public List<String> getProductNames() {

        waitForVisibility(cartList);

        List<String> names = driver.findElements(productNames)
                .stream()
                .map(WebElement::getText)
                .toList();

        logger.info("Cart product names: {}", names);

        return names;
    }

    private WebElement findProduct(String productName) {

        waitForVisibility(cartList);

        return driver.findElements(cartItems)
                .stream()
                .filter(item -> item.findElement(productNames)
                        .getText()
                        .equals(productName))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Product not found in cart: " + productName
                ));
    }

    public boolean isProductInCart(String productName) {

        boolean present = getProductNames().contains(productName);

        logger.info(
                "Product present in cart: {} - {}",
                productName,
                present
        );

        return present;
    }

    public BigDecimal getProductPrice(String productName) {

        WebElement product = findProduct(productName);

        String priceText = product.findElement(productPrices)
                .getText()
                .replace("$", "")
                .trim();

        BigDecimal price = new BigDecimal(priceText);

        logger.info(
                "Cart product price for {}: ${}",
                productName,
                price
        );

        return price;
    }

    public int getProductQuantity(String productName) {

        WebElement product = findProduct(productName);

        int quantity = Integer.parseInt(
                product.findElement(productQuantity)
                        .getText()
                        .trim()
        );

        logger.info(
                "Quantity for {}: {}",
                productName,
                quantity
        );

        return quantity;
    }

    public void removeProduct(String productName) {

        logger.info("Removing product from cart: {}", productName);

        int initialCount = getCartItemCount();

        WebElement product = findProduct(productName);

        WebElement button = product.findElement(removeButton);

        wait.until(
                ExpectedConditions.elementToBeClickable(button)
        ).click();

        logger.info(
                "Waiting for product removal to complete: {}",
                productName
        );

        wait.withMessage(
                "Product removal did not complete: " + productName
        ).until(currentDriver -> {

            try {

                if (currentDriver.findElements(cartList)
                        .stream()
                        .noneMatch(WebElement::isDisplayed)) {

                    return false;
                }

                List<WebElement> remainingItems =
                        currentDriver.findElements(cartItems);

                boolean productRemoved = remainingItems.stream()
                        .map(item -> item.findElement(productNames))
                        .map(WebElement::getText)
                        .noneMatch(productName::equals);

                boolean countUpdated =
                        remainingItems.size() == initialCount - 1;

                return productRemoved && countUpdated;

            } catch (StaleElementReferenceException e) {

                return false;
            }
        });

        logger.info("Product removed from cart: {}", productName);

        logger.info(
                "Cart item count updated from {} to {}",
                initialCount,
                getCartItemCount()
        );
    }

    public void continueShopping() {

        logger.info("Returning to inventory page");

        click(continueShoppingButton);

        waitForUrlContains("inventory.html");
        waitForVisibility(pageTitle);
    }

    public void proceedToCheckout() {

        logger.info("Proceeding to checkout");

        click(checkoutButton);

        waitForUrlContains("checkout-step-one.html");
        waitForVisibility(pageTitle);
    }
}