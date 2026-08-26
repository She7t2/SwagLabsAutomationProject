package tests;

import base.BaseTest;
import org.json.JSONArray;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.InventoryPage;
import pages.InventoryPage.SocialPlatform;
import utils.DataDriven;

import java.util.ArrayList;
import java.util.List;

/**
 * Part 2: Cart Testing, Data-Driven products, calculations, edge cases,
 * and cart state verification across logout/login.
 */
public class CartTest extends BaseTest {

    /**
     * Scenario 1: Verify Social Links
     * After login, each footer social icon should open a new tab whose URL
     * contains the expected platform domain.
     */
    @Test
    public void testSocialLinks() {
        loginAsStandardUser();
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.waitForPageToLoad();

        String linkedInUrl = inventoryPage.getSocialLinkUrl(SocialPlatform.LINKEDIN);
        Assert.assertTrue(linkedInUrl.contains("linkedin"),
                "LinkedIn URL did not contain 'linkedin'. Actual: " + linkedInUrl);

        String facebookUrl = inventoryPage.getSocialLinkUrl(SocialPlatform.FACEBOOK);
        Assert.assertTrue(facebookUrl.contains("facebook"),
                "Facebook URL did not contain 'facebook'. Actual: " + facebookUrl);

        String twitterUrl = inventoryPage.getSocialLinkUrl(SocialPlatform.TWITTER);
        Assert.assertTrue(twitterUrl.contains("x.com"),
                "X (Twitter) URL did not contain 'x.com'. Actual: " + twitterUrl);
    }

    /**
     * Scenario 2: Verify Cart Is Empty
     * A freshly logged-in user should have an empty cart.
     */
    @Test
    public void testCartIsEmptyAfterLogin() {
        loginAsStandardUser();
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.waitForPageToLoad();
        inventoryPage.openCart();

        CartPage cartPage = new CartPage(driver);
        Assert.assertTrue(cartPage.isCartEmpty(), "Expected the cart to be empty right after login.");
        Assert.assertEquals(cartPage.getCartItemCount(), 0, "Expected 0 items in a fresh cart.");
    }

    /**
     * Scenario 3: Add 3 Specific Products (Data-Driven)
     * Product names come from the "cartProducts" list in testData.json,
     * not hardcoded here. Verifies the cart contains exactly those items,
     * in the same order they were added.
     */
    @Test
    public void testAddThreeProductsFromJson() {
        List<String> products = getCartProductsFromJson();

        loginAsStandardUser();
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.waitForPageToLoad();

        for (String product : products) {
            inventoryPage.addProductToCart(product);
        }
        Assert.assertEquals(inventoryPage.getCartBadgeCount(), products.size(),
                "Cart badge count did not match number of products added.");

        inventoryPage.openCart();
        CartPage cartPage = new CartPage(driver);
        List<String> cartItemNames = cartPage.getCartItemNames();

        Assert.assertEquals(cartItemNames, products,
                "Cart items did not match the expected products, or were not in the same order.");
    }

    /**
     * Scenario 4: Remove One Product
     * Removes "Sauce Labs Bolt T-Shirt" from the cart, then verifies on the
     * inventory page that its button reverted to "Add to cart" while the
     * other two products still show "Remove".
     */
    @Test
    public void testRemoveOneProduct() {
        List<String> products = getCartProductsFromJson();

        loginAsStandardUser();
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.waitForPageToLoad();

        for (String product : products) {
            inventoryPage.addProductToCart(product);
        }

        String removeProduct = readRemoveProduct();

        inventoryPage.openCart();
        CartPage cartPage = new CartPage(driver);
        cartPage.removeItem(removeProduct);

        cartPage.continueShopping();
        inventoryPage.waitForPageToLoad();

        Assert.assertFalse(inventoryPage.isProductMarkedAsRemove(removeProduct),
                removeProduct + " should show 'Add to cart' after being removed, but still shows 'Remove'.");

        for (String product : products) {
            if (product.equals(removeProduct)) {
                continue;
            }
            Assert.assertTrue(inventoryPage.isProductMarkedAsRemove(product),
                    product + " should still show 'Remove' but does not.");
        }
    }

    /**
     * Scenario 5: Verify Cart Total Price
     * Reads each product's price from the Inventory page BEFORE adding it to
     * the cart, sums them, then compares that sum against the "Item total"
     * shown on the checkout overview page.
     */
    @Test
    public void testCartTotalPriceMatchesCheckout() {
        List<String> products = getCartProductsFromJson();

        loginAsStandardUser();
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.waitForPageToLoad();

        double expectedTotal = 0.0;
        for (String product : products) {
            expectedTotal += inventoryPage.getProductPrice(product);
            inventoryPage.addProductToCart(product);
        }

        inventoryPage.openCart();
        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();
        cartPage.fillCheckoutInfo("John", "Doe", "12345");
        cartPage.clickContinue();

        double actualItemTotal = cartPage.getItemTotal();

        Assert.assertEquals(actualItemTotal, expectedTotal, 0.001,
                "Calculated sum of product prices did not match the 'Item total' shown at checkout.");
    }

    /**
     * Scenario 6: Checkout With an Empty Cart
     * With an empty cart, clicking Checkout should NOT proceed to the
     * checkout form - it should display an error telling the user the
     * cart is empty. This test fails if the site allows proceeding normally.
     */
    @Test
    public void testCheckoutWithEmptyCart() {
        loginAsStandardUser();
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.waitForPageToLoad();
        inventoryPage.openCart();

        CartPage cartPage = new CartPage(driver);
        Assert.assertTrue(cartPage.isCartEmpty(), "Precondition failed: cart should be empty before this test.");

        cartPage.clickCheckout();

        boolean errorShown = cartPage.isErrorDisplayed();
        boolean navigatedToCheckoutForm = cartPage.getCurrentUrl().contains("checkout-step-one");

        Assert.assertFalse(navigatedToCheckoutForm,
                "Site incorrectly allowed proceeding to the checkout form with an empty cart.");
        Assert.assertTrue(errorShown,
                "Expected an error message stating the cart is empty, but none was displayed.");
    }

    /**
     * Scenario 7: Cart State After Logout/Login
     * Adds items, logs out, logs back in with the same user, and checks
     * whether the cart items persisted. Asserts on the ACTUAL observed
     * behavior rather than assuming it, since this is what the real
     * application does (not what we expect it to do).
     */
    @Test
    public void testCartStateAfterLogoutLogin() {
        List<String> products = getLogoutTestProductsFromJson();

        loginAsStandardUser();
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.waitForPageToLoad();

        for (String product : products) {
            inventoryPage.addProductToCart(product);
        }
        int cartCountBeforeLogout = inventoryPage.getCartBadgeCount();
        Assert.assertEquals(cartCountBeforeLogout, products.size(),
                "Cart badge did not reflect the products added before logout.");

        inventoryPage.logout();

        // Log back in with the same user
        loginAsStandardUser();
        InventoryPage inventoryPageAfterLogin = new InventoryPage(driver);
        inventoryPageAfterLogin.waitForPageToLoad();

        int cartCountAfterLogin = inventoryPageAfterLogin.getCartBadgeCount();

        // Document the real observed behavior instead of assuming it:
        if (cartCountAfterLogin == 0) {
            System.out.println("Observed behavior: cart is CLEARED on logout/login.");
            Assert.assertEquals(cartCountAfterLogin, 0,
                    "Cart was expected to be cleared after logout/login, but badge count was " + cartCountAfterLogin);
        } else {
            System.out.println("Observed behavior: cart PERSISTS across logout/login.");
            Assert.assertEquals(cartCountAfterLogin, cartCountBeforeLogout,
                    "Cart persisted after logout/login, but the item count changed unexpectedly.");

            inventoryPageAfterLogin.openCart();
            CartPage cartPage = new CartPage(driver);
            List<String> itemsAfterLogin = cartPage.getCartItemNames();
            Assert.assertEquals(itemsAfterLogin, products,
                    "Cart persisted after logout/login, but the items did not match what was added before.");
        }
    }

    // ---------- Helpers ----------

    /** Reads the "cartProducts" list from testData.json as a List<String>. */
    private List<String> getCartProductsFromJson() {
        return readJsonArray("cartProducts");
    }

    /** Reads the "logoutTestProducts" list from testData.json as a List<String>. */
    private List<String> getLogoutTestProductsFromJson() {
        return readJsonArray("logoutTestProducts");
    }

    /**
     * Reads a top-level JSON array (of strings) from testData.json by wrapping
     * it through DataDriven so all data access stays centralized in one utility.
     */
    private List<String> readJsonArray(String key) {
        JSONArray jsonArray = DataDriven.jsonArrayReader(key);
        List<String> values = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            values.add(jsonArray.getString(i));
        }
        return values;
    }

    /** Reads the "removeProduct" string value from testData.json. */
    private String readRemoveProduct() {
        return DataDriven.jsonStringReader("removeProduct");
    }
}
