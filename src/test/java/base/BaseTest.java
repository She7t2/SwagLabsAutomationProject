package base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import pages.LoginPage;
import utils.DataDriven;
import org.json.JSONObject;

import java.time.Duration;

/**
 * BaseTest handles common WebDriver setup and teardown logic
 * that is shared across all test classes.
 */
public class BaseTest {

    // protected so subclasses (LoginTest, InventoryTest) can access it
    protected WebDriver driver;

    protected static final String BASE_URL = "https://www.saucedemo.com/";

    /**
     * Runs before every @Test method.
     * Initializes the Chrome browser and navigates to the Swag Labs URL.
     */
    @BeforeMethod
    public void setUp() {
        // Automatically download/manage the correct ChromeDriver binary
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        // Uncomment the line below to run tests in headless mode (e.g. CI pipelines)
        // options.addArguments("--headless=new");
        options.addArguments("--start-maximized");
        options.addArguments("--remote-allow-origins=*");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        driver.get(BASE_URL);
    }

    /**
     * Runs after every @Test method.
     * Closes the browser and releases resources.
     */
    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Shared helper used by multiple test classes (LoginTest, InventoryTest, CartTest)
     * to log in with the valid credentials stored in testData.json.
     * Keeps individual test methods focused on the scenario being verified,
     * instead of repeating login boilerplate everywhere.
     */
    protected void loginAsStandardUser() {
        JSONObject validData = DataDriven.jsonReader("validLogin");
        String username = validData.getString("username");
        String password = validData.getString("password");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(username, password);
    }
}
