package tests;

import base.BaseTest;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;
import utils.DataDriven;

/**
 * Contains all login-related test scenarios:
 * 1. Successful login with valid credentials
 * 2. Invalid login with wrong credentials
 * 3. Login attempt with a missing password
 */
public class LoginTest extends BaseTest {

    /**
     * Scenario 1: Verify Successful Login
     * Uses valid credentials from testData.json and verifies redirection
     * to the inventory page.
     */
    @Test
    public void testSuccessfulLogin() {
        JSONObject validData = DataDriven.jsonReader("validLogin");
        String username = validData.getString("username");
        String password = validData.getString("password");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);

        String currentUrl = loginPage.getCurrentUrl();
        Assert.assertTrue(currentUrl.contains("/inventory.html"),
                "User was not redirected to the inventory page. Current URL: " + currentUrl);
    }

    /**
     * Scenario 2: Verify Invalid Login
     * Uses invalid credentials from testData.json and verifies the
     * correct error message is displayed.
     */
    @Test
    public void testInvalidLogin() {
        JSONObject invalidData = DataDriven.jsonReader("invalidLogin");
        String username = invalidData.getString("username");
        String password = invalidData.getString("password");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);

        String errorMessage = loginPage.getErrorMessage();
        Assert.assertTrue(errorMessage.contains("Username and password do not match"),
                "Expected error message not found. Actual message: " + errorMessage);
    }

    /**
     * Scenario 3: Verify Login Without Password
     * Uses a valid username with an empty password and verifies the
     * correct "Password is required" error message is displayed.
     */
    @Test
    public void testLoginWithoutPassword() {
        JSONObject noPasswordData = DataDriven.jsonReader("noPasswordLogin");
        String username = noPasswordData.getString("username");
        String password = noPasswordData.getString("password"); // expected to be empty ""

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);

        String errorMessage = loginPage.getErrorMessage();
        Assert.assertTrue(errorMessage.contains("Password is required"),
                "Expected error message not found. Actual message: " + errorMessage);
    }
}
