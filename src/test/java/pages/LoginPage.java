package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object for the Swag Labs Login page.
 * Contains all locators and actions related to logging in.
 */
public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // ---------- Locators ----------
    private final By usernameField = By.id("user-name");
    private final By passwordField = By.id("password");
    private final By loginButton = By.id("login-button");
    private final By errorMessage = By.cssSelector("h3[data-test='error']");

    // ---------- Constructor ----------
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ---------- Actions ----------

    /** Enters the given username into the username field. */
    public void enterUsername(String username) {
        WebElement usernameEl = wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
        usernameEl.clear();
        usernameEl.sendKeys(username);
    }

    /** Enters the given password into the password field. */
    public void enterPassword(String password) {
        WebElement passwordEl = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField));
        passwordEl.clear();
        passwordEl.sendKeys(password);
    }

    /** Clicks the Login button. */
    public void clickLogin() {
        WebElement loginBtn = wait.until(ExpectedConditions.elementToBeClickable(loginButton));
        loginBtn.click();
    }

    /**
     * Convenience method: performs a full login using the given credentials.
     */
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    /**
     * Returns the text of the error message displayed after a failed login attempt.
     */
    public String getErrorMessage() {
        WebElement errorEl = wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage));
        return errorEl.getText();
    }

    /**
     * Returns true if an error message is currently displayed on the page.
     */
    public boolean isErrorDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Returns the current page URL. */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
