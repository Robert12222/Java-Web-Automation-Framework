package pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CheckoutPage extends BasePage {

    private static final Logger logger =
            LoggerFactory.getLogger(CheckoutPage.class);

    // Common page elements

    private final By pageTitle =
            By.className("title");

    // Checkout step one: Customer information

    private final By firstNameInput =
            By.id("first-name");

    private final By lastNameInput =
            By.id("last-name");

    private final By postalCodeInput =
            By.id("postal-code");

    private final By continueButton =
            By.id("continue");

    private final By cancelButton =
            By.id("cancel");

    private final By errorMessage =
            By.cssSelector("[data-test='error']");

    // Checkout step two: Order overview

    private final By cartItems =
            By.className("cart_item");

    private final By productNames =
            By.className("inventory_item_name");

    private final By productPrices =
            By.className("inventory_item_price");

    private final By productQuantity =
            By.className("cart_quantity");

    private final By subtotalLabel =
            By.className("summary_subtotal_label");

    private final By taxLabel =
            By.className("summary_tax_label");

    private final By totalLabel =
            By.className("summary_total_label");

    private final By finishButton =
            By.id("finish");

    // Checkout complete

    private final By confirmationHeader =
            By.className("complete-header");

    private final By confirmationMessage =
            By.className("complete-text");

    private final By backHomeButton =
            By.id("back-to-products");

    public CheckoutPage(WebDriver driver) {
        super(driver);
    }

    // Customer information methods

    public void waitForInformationPage() {

        logger.info("Waiting for checkout information page");

        waitForUrlContains("checkout-step-one.html");
        waitForVisibility(firstNameInput);
    }

    public String getPageTitle() {

        return getText(pageTitle);
    }

    public boolean isCheckoutFormDisplayed() {

        return isDisplayed(firstNameInput)
                && isDisplayed(lastNameInput)
                && isDisplayed(postalCodeInput)
                && isDisplayed(continueButton)
                && isDisplayed(cancelButton);
    }

    public void enterFirstName(String firstName) {

        logger.info("Entering customer first name");

        enterText(firstNameInput, firstName);
    }

    public void enterLastName(String lastName) {

        logger.info("Entering customer last name");

        enterText(lastNameInput, lastName);
    }

    public void enterPostalCode(String postalCode) {

        logger.info("Entering customer postal code");

        enterText(postalCodeInput, postalCode);
    }

    public void enterCustomerInformation(
            String firstName,
            String lastName,
            String postalCode
    ) {

        logger.info("Entering customer checkout information");

        enterFirstName(firstName);
        enterLastName(lastName);
        enterPostalCode(postalCode);
    }

    public void clickContinue() {

        logger.info("Submitting customer information");

        click(continueButton);
    }

    public boolean isErrorMessageDisplayed() {

        return isDisplayed(errorMessage);
    }

    public String getErrorMessage() {

        String error = getText(errorMessage);

        logger.info("Checkout error message: {}", error);

        return error;
    }

    public void cancelCheckout() {

        logger.info("Cancelling checkout from information page");

        click(cancelButton);

        waitForUrlContains("cart.html");
        waitForVisibility(pageTitle);
    }

    // Order overview methods

    public void waitForOverviewPage() {

        logger.info("Waiting for checkout overview page");

        waitForUrlContains("checkout-step-two.html");
        waitForVisibility(subtotalLabel);
        waitForVisibility(totalLabel);
    }

    public int getProductCount() {

        waitForOverviewPage();

        int count = driver.findElements(cartItems).size();

        logger.info("Number of checkout products: {}", count);

        return count;
    }

    public List<String> getProductNames() {

        waitForOverviewPage();

        List<String> names = driver.findElements(productNames)
                .stream()
                .map(WebElement::getText)
                .toList();

        logger.info("Checkout product names: {}", names);

        return names;
    }

    public List<BigDecimal> getProductPrices() {

        waitForOverviewPage();

        List<BigDecimal> prices =
                driver.findElements(productPrices)
                        .stream()
                        .map(WebElement::getText)
                        .map(this::parseMoney)
                        .toList();

        logger.info("Checkout product prices: {}", prices);

        return prices;
    }

    public List<Integer> getProductQuantities() {

        waitForOverviewPage();

        List<Integer> quantities =
                driver.findElements(productQuantity)
                        .stream()
                        .map(WebElement::getText)
                        .map(String::trim)
                        .map(Integer::parseInt)
                        .toList();

        logger.info("Checkout product quantities: {}", quantities);

        return quantities;
    }

    // Financial validation methods

    private BigDecimal parseMoney(String text) {

        return new BigDecimal(
                text.substring(text.indexOf('$') + 1).trim()
        );
    }

    public BigDecimal getSubtotal() {

        BigDecimal subtotal = parseMoney(
                getText(subtotalLabel)
        );

        logger.info("Order subtotal: ${}", subtotal);

        return subtotal;
    }

    public BigDecimal getTax() {

        BigDecimal tax = parseMoney(
                getText(taxLabel)
        );

        logger.info("Order tax: ${}", tax);

        return tax;
    }

    public BigDecimal getTotal() {

        BigDecimal total = parseMoney(
                getText(totalLabel)
        );

        logger.info("Order total: ${}", total);

        return total;
    }

    public BigDecimal calculateExpectedSubtotal() {

        List<BigDecimal> prices = getProductPrices();
        List<Integer> quantities = getProductQuantities();

        if (prices.size() != quantities.size()) {

            throw new IllegalStateException(
                    "Product prices and quantities do not match"
            );
        }

        BigDecimal subtotal = BigDecimal.ZERO;

        for (int i = 0; i < prices.size(); i++) {

            BigDecimal itemTotal = prices.get(i)
                    .multiply(
                            BigDecimal.valueOf(quantities.get(i))
                    );

            subtotal = subtotal.add(itemTotal);
        }

        logger.info("Calculated expected subtotal: ${}", subtotal);

        return subtotal;
    }

    public BigDecimal calculateExpectedTotal() {

        BigDecimal expectedTotal =
                calculateExpectedSubtotal().add(getTax());

        logger.info("Calculated expected total: ${}", expectedTotal);

        return expectedTotal;
    }

    // Order completion methods

    public void finishCheckout() {

        logger.info("Completing customer purchase");

        click(finishButton);

        waitForCompletionPage();
    }

    public void waitForCompletionPage() {

        logger.info("Waiting for order confirmation page");

        waitForUrlContains("checkout-complete.html");
        waitForVisibility(confirmationHeader);
    }

    public String getConfirmationHeader() {

        return getText(confirmationHeader);
    }

    public String getConfirmationMessage() {

        return getText(confirmationMessage);
    }

    public boolean isOrderConfirmationDisplayed() {

        return isDisplayed(confirmationHeader)
                && isDisplayed(confirmationMessage)
                && isDisplayed(backHomeButton);
    }

    public void returnToInventory() {

        logger.info("Returning to inventory after checkout");

        click(backHomeButton);

        waitForUrlContains("inventory.html");
        waitForVisibility(pageTitle);
    }
}