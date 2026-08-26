package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Object for the Swag Labs Cart page (cart.html) and the two checkout
 * steps that follow it (checkout-step-one.html, checkout-step-two.html).
 * Kept in a single class since the checkout flow is a short, linear
 * continuation of the cart the tests need to drive end-to-end.
 */
public class CartPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ---------- Cart page locators ----------
    private final By cartItems = By.className("cart_item");
    private final By cartItemNames = By.className("inventory_item_name");
    private final By checkoutButton = By.id("checkout");
    private final By continueShoppingButton = By.id("continue-shopping");
    // Same error component style used on the Login page ("h3[data-test='error']")
    private final By errorMessage = By.cssSelector("h3[data-test='error']");

    // ---------- Checkout step one locators ----------
    private final By firstNameField = By.id("first-name");
    private final By lastNameField = By.id("last-name");
    private final By postalCodeField = By.id("postal-code");
    private final By continueButton = By.id("continue");

    // ---------- Checkout step two locators ----------
    private final By itemTotalLabel = By.className("summary_subtotal_label");
    private final By finishButton = By.id("finish");

    // ---------- Constructor ----------
    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ---------- Cart page actions ----------

    /** Returns the names of the products currently in the cart, in display order. */
    public List<String> getCartItemNames() {
        List<WebElement> nameElements = driver.findElements(cartItemNames);
        List<String> names = new ArrayList<>();
        for (WebElement el : nameElements) {
            names.add(el.getText());
        }
        return names;
    }

    /** Returns true if the cart currently has no items. */
    public boolean isCartEmpty() {
        return driver.findElements(cartItems).isEmpty();
    }

    /** Returns the number of items currently in the cart. */
    public int getCartItemCount() {
        return driver.findElements(cartItems).size();
    }

    /**
     * Removes the given product from the cart.
     * Remove buttons follow the id pattern: remove-<slugified-name>
     */
    public void removeItem(String productName) {
        By removeButton = By.id("remove-" + InventoryPage.slugify(productName));
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(removeButton));
        button.click();
    }

    /** Clicks the "Checkout" button on the cart page. */
    public void clickCheckout() {
        WebElement checkout = wait.until(ExpectedConditions.elementToBeClickable(checkoutButton));
        checkout.click();
    }

    /** Clicks "Continue Shopping" to go back to the inventory page. */
    public void continueShopping() {
        WebElement continueShoppingBtn = wait.until(ExpectedConditions.elementToBeClickable(continueShoppingButton));
        continueShoppingBtn.click();
    }

    /**
     * Returns true if an error message (e.g. "cart is empty") is displayed.
     * Uses a short wait and does not throw if no error appears.
     */
    public boolean isErrorDisplayed() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(4));
            return shortWait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Returns the text of the currently displayed error message. */
    public String getErrorMessage() {
        WebElement errorEl = wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage));
        return errorEl.getText();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ---------- Checkout step one actions ----------

    /** Fills in the customer information form on checkout step one. */
    public void fillCheckoutInfo(String firstName, String lastName, String postalCode) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstNameField)).sendKeys(firstName);
        driver.findElement(lastNameField).sendKeys(lastName);
        driver.findElement(postalCodeField).sendKeys(postalCode);
    }

    /** Clicks "Continue" to move from checkout step one to step two (order overview). */
    public void clickContinue() {
        WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(continueButton));
        continueBtn.click();
    }

    // ---------- Checkout step two (overview) actions ----------

    /**
     * Returns the "Item total" shown on the checkout overview page,
     * parsed from text like "Item total: $58.97" into a double (58.97).
     */
    public double getItemTotal() {
        WebElement totalEl = wait.until(ExpectedConditions.visibilityOfElementLocated(itemTotalLabel));
        String text = totalEl.getText(); // e.g. "Item total: $58.97"
        String amount = text.substring(text.indexOf('$') + 1).trim();
        return InventoryPage.parsePrice("$" + amount);
    }

    /** Clicks "Finish" to complete the order on the overview page. */
    public void clickFinish() {
        WebElement finish = wait.until(ExpectedConditions.elementToBeClickable(finishButton));
        finish.click();
    }
}
