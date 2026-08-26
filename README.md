# Swag Labs Automation Framework

Selenium WebDriver + TestNG + Page Object Model (POM) + Data-Driven Testing (JSON)
for testing https://www.saucedemo.com/

## Project Structure

```
SwagLabsAutomation/
├── pom.xml
├── testng.xml
├── README.md
└── src/test/
    ├── java/
    │   ├── base/
    │   │   └── BaseTest.java          # Browser setup/teardown + shared login helper
    │   ├── pages/
    │   │   ├── LoginPage.java         # Login page locators & actions
    │   │   ├── InventoryPage.java     # Inventory page: products, cart badge, social links, logout
    │   │   └── CartPage.java          # Cart page + checkout step 1 & 2 locators & actions
    │   ├── utils/
    │   │   └── DataDriven.java        # jsonReader()/jsonArrayReader()/jsonStringReader()
    │   └── tests/
    │       ├── LoginTest.java         # Part 1 - Login scenarios (1, 2, 3)
    │       ├── InventoryTest.java     # Part 1 - Inventory page scenario (4)
    │       └── CartTest.java          # Part 2 - Cart/checkout scenarios (1-7)
    └── resources/
        └── testData.json              # All test data, incl. cartProducts / removeProduct / logoutTestProducts
```

## Prerequisites

- Java JDK 11+
- Maven 3.6+
- Google Chrome installed (WebDriverManager auto-downloads the matching ChromeDriver — no manual driver setup needed)

## How to Run

From the project root directory:

```bash
mvn clean test
```

This uses the Surefire plugin configured in `pom.xml` to run `testng.xml`,
which executes all classes in `tests/`.

To run a single class:

```bash
mvn test -Dtest=LoginTest
```

## Test Scenarios Covered

### Part 1 - Login & Inventory

| # | Scenario                                | Class            | Method                         |
|---|------------------------------------------|------------------|---------------------------------|
| 1 | Successful login                        | LoginTest        | testSuccessfulLogin             |
| 2 | Invalid login (wrong username/password) | LoginTest        | testInvalidLogin                |
| 3 | Login without password                  | LoginTest        | testLoginWithoutPassword        |
| 4 | Inventory page elements after login     | InventoryTest    | testInventoryPageElements       |

### Part 2 - Cart & Checkout

| # | Scenario                                          | Class     | Method                              |
|---|-----------------------------------------------------|-----------|--------------------------------------|
| 1 | Social links (LinkedIn/Facebook/X) open correct URL | CartTest  | testSocialLinks                     |
| 2 | Cart is empty right after login                     | CartTest  | testCartIsEmptyAfterLogin           |
| 3 | Add 3 products from JSON, verify order               | CartTest  | testAddThreeProductsFromJson        |
| 4 | Remove one product, verify remaining button states   | CartTest  | testRemoveOneProduct                |
| 5 | Verify cart total price matches checkout item total  | CartTest  | testCartTotalPriceMatchesCheckout   |
| 6 | Checkout blocked with an empty cart                  | CartTest  | testCheckoutWithEmptyCart           |
| 7 | Cart state after logout/login                        | CartTest  | testCartStateAfterLogoutLogin       |

## Notes

- All test data (credentials, cart products, remove product) is externalized in
  `src/test/resources/testData.json` and loaded via `DataDriven.jsonReader()`,
  `jsonArrayReader()`, and `jsonStringReader()`.
- All waits use explicit `WebDriverWait` (no `Thread.sleep()`).
- To run headless (e.g. in CI), uncomment the `--headless=new` line in `BaseTest.setUp()`.
- `standard_user` / `secret_sauce` are the known valid Swag Labs demo credentials.
- `testCheckoutWithEmptyCart` assumes the site shows an error using the same
  `h3[data-test='error']` component used elsewhere on the site. If the actual
  empty-cart error uses a different element, update the `errorMessage` locator
  in `CartPage`.
- `testCartStateAfterLogoutLogin` doesn't assume whether the cart persists or
  clears on logout - it asserts on whichever behavior is actually observed and
  prints which one occurred, per the assignment's intent of verifying real
  application behavior.
- `testSocialLinks` assumes the footer social icons use `.social_linkedin`,
  `.social_facebook`, and `.social_twitter` classes (the site's known markup)
  and open in a new tab; adjust the locators in `InventoryPage` if the site's
  markup differs.
