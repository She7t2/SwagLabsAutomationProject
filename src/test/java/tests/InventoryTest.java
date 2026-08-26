package tests;

import base.BaseTest;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.InventoryPage;
import pages.LoginPage;
import utils.DataDriven;

/**
 * Contains tests that verify the Inventory page elements
 * after a successful login.
 */
public class InventoryTest extends BaseTest {

    private static final int EXPECTED_PRODUCT_COUNT = 6;
    private static final String EXPECTED_PAGE_TITLE = "Swag Labs";

    /**
     * Scenario 4: Verify Inventory Page Elements After Login
     * Logs in with valid credentials, then verifies:
     *  - Page title is "Swag Labs"
     *  - The cart icon is displayed
     *  - There are 6 products displayed
     */
    @Test
    public void testInventoryPageElements() {
        // Step 1: Login with valid credentials from JSON
        JSONObject validData = DataDriven.jsonReader("validLogin");
        String username = validData.getString("username");
        String password = validData.getString("password");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);

        // Step 2: Verify inventory page elements
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.waitForPageToLoad();

        // Verify page title
        String actualTitle = inventoryPage.getPageTitle();
        Assert.assertEquals(actualTitle, EXPECTED_PAGE_TITLE,
                "Page title does not match expected value.");

        // Verify cart icon is displayed
        Assert.assertTrue(inventoryPage.isCartIconDisplayed(),
                "Cart icon is not displayed on the inventory page.");

        // Verify product count
        int actualProductCount = inventoryPage.getProductCount();
        Assert.assertEquals(actualProductCount, EXPECTED_PRODUCT_COUNT,
                "Number of products displayed does not match expected count.");
    }
}
