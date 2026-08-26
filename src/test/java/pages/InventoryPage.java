package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for the Swag Labs Inventory (Products) page.
 * Contains locators and actions used to verify the page after a successful login,
 * to add products to the cart, and to interact with the footer social links.
 */
public class InventoryPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    /** The three social platforms linked in the page footer. */
    public enum SocialPlatform {
        LINKEDIN, FACEBOOK, TWITTER
    }

    // ---------- Locators ----------
    private final By cartIcon = By.className("shopping_cart_link");
    private final By cartBadge = By.className("shopping_cart_badge");
    private final By inventoryItems = By.className("inventory_item");
    private final By inventoryContainer = By.id("inventory_container");

    // Hamburger menu / logout
    private final By menuButton = By.id("react-burger-menu-btn");
    private final By logoutLink = By.id("logout_sidebar_link");

    // Footer social links
    private final By linkedInLink = By.cssSelector(".social_linkedin a");
    private final By facebookLink = By.cssSelector(".social_facebook a");
    private final By twitterLink = By.cssSelector(".social_twitter a");

    // ---------- Constructor ----------
    public InventoryPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ---------- Basic page checks ----------

    /** Waits until the inventory page has fully loaded. */
    public void waitForPageToLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(inventoryContainer));
    }

    /** Returns the browser/page title (e.g. "Swag Labs"). */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /** Returns true if the shopping cart icon is displayed. */
    public boolean isCartIconDisplayed() {
        WebElement cart = wait.until(ExpectedConditions.visibilityOfElementLocated(cartIcon));
        return cart.isDisplayed();
    }

    /** Returns the number of products currently displayed on the inventory page. */
    public int getProductCount() {
        List<WebElement> items = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(inventoryItems));
        return items.size();
    }

    /** Returns the current page URL - useful for verifying redirection after login. */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ---------- Cart interactions ----------

    /** Clicks the cart icon to navigate to the cart page. */
    public void openCart() {
        WebElement cart = wait.until(ExpectedConditions.elementToBeClickable(cartIcon));
        cart.click();
    }

    /** Returns the number shown on the cart badge, or 0 if no badge is displayed (empty cart). */
    public int getCartBadgeCount() {
        List<WebElement> badges = driver.findElements(cartBadge);
        if (badges.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(badges.get(0).getText().trim());
    }

    /**
     * Clicks the "Add to cart" button for the given product name.
     * Product buttons on Swag Labs follow the id pattern: add-to-cart-<slugified-name>
     */
    public void addProductToCart(String productName) {
        By addToCartButton = By.id("add-to-cart-" + slugify(productName));
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(addToCartButton));
        button.click();
    }

    /**
     * Returns true if the given product's button currently reads "Remove"
     * (i.e. the product is already in the cart). Returns false if it reads "Add to cart".
     */
    public boolean isProductMarkedAsRemove(String productName) {
        By removeButton = By.id("remove-" + slugify(productName));
        return !driver.findElements(removeButton).isEmpty();
    }

    /**
     * Returns the price of the given product as displayed on the Inventory page,
     * parsed from text like "$29.99" into a double (29.99).
     */
    public double getProductPrice(String productName) {
        By productContainer = By.xpath(
                "//div[@class='inventory_item_name' and text()='" + productName + "']"
                        + "/ancestor::div[@class='inventory_item']//div[@class='inventory_item_price']"
        );
        WebElement priceElement = wait.until(ExpectedConditions.visibilityOfElementLocated(productContainer));
        return parsePrice(priceElement.getText());
    }

    /** Converts a product name into the id-friendly slug Swag Labs uses for its buttons. */
    public static String slugify(String productName) {
        return productName.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }

    /** Parses a price string like "$29.99" into a double. */
    public static double parsePrice(String priceText) {
        return Double.parseDouble(priceText.replace("$", "").trim());
    }

    // ---------- Menu / Logout ----------

    /** Opens the hamburger side menu. */
    public void openMenu() {
        WebElement menu = wait.until(ExpectedConditions.elementToBeClickable(menuButton));
        menu.click();
    }

    /** Opens the side menu and clicks "Logout". */
    public void logout() {
        openMenu();
        WebElement logout = wait.until(ExpectedConditions.elementToBeClickable(logoutLink));
        logout.click();
    }

    // ---------- Footer social links ----------

    /**
     * Clicks the given social icon (which opens in a new browser tab),
     * captures the URL of the newly opened tab, then closes that tab and
     * switches focus back to the original window.
     */
    public String getSocialLinkUrl(SocialPlatform platform) {
        By locator;
        switch (platform) {
            case LINKEDIN:
                locator = linkedInLink;
                break;
            case FACEBOOK:
                locator = facebookLink;
                break;
            case TWITTER:
                locator = twitterLink;
                break;
            default:
                throw new IllegalArgumentException("Unsupported platform: " + platform);
        }

        String originalWindow = driver.getWindowHandle();
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(locator));
        link.click();

        wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        for (String handle : driver.getWindowHandles()) {
            if (!handle.equals(originalWindow)) {
                driver.switchTo().window(handle);
                break;
            }
        }

        wait.until(webDriver -> webDriver.getCurrentUrl() != null && !webDriver.getCurrentUrl().isEmpty());
        String newTabUrl = driver.getCurrentUrl();

        driver.close();
        driver.switchTo().window(originalWindow);

        return newTabUrl;
    }
}
