# Selenium UI Automation Framework Guide

**Project**: SecureInsure — Core Insurance Management System
**Framework**: Selenium WebDriver 4.18.1 + TestNG 7.9.0
**Language**: Java 21
**Pattern**: Page Object Model (POM)

---

## 1. Framework Architecture

```
insurance-automation/
├── pom.xml                                    # Maven dependencies
├── src/test/
│   ├── resources/
│   │   ├── config.properties                  # Configuration
│   │   └── testng.xml                         # Test suite
│   └── java/com/secureinsure/
│       ├── base/
│       │   └── BaseTest.java                  # WebDriver lifecycle
│       ├── utils/
│       │   ├── WaitUtils.java                 # Explicit wait helpers
│       │   └── TestDataUtils.java             # Random data generators
│       ├── pages/                             # Page Object classes
│       │   ├── BasePage.java                  # Abstract base
│       │   ├── LoginPage.java
│       │   ├── DashboardPage.java
│       │   ├── CustomerListPage.java
│       │   ├── ProductCatalogPage.java
│       │   ├── PolicyListPage.java
│       │   ├── ClaimListPage.java
│       │   ├── PaymentListPage.java
│       │   ├── RenewalListPage.java
│       │   ├── NotificationPage.java
│       │   └── AuditLogPage.java
│       └── tests/                             # Test classes
│           ├── LoginTest.java           (5 tests)
│           ├── DashboardTest.java       (8 tests)
│           ├── NavigationTest.java      (8 tests)
│           ├── CustomerTest.java        (6 tests)
│           ├── ProductCatalogTest.java  (4 tests)
│           ├── PolicyTest.java          (5 tests)
│           ├── ClaimTest.java           (4 tests)
│           ├── PaymentTest.java         (2 tests)
│           ├── RenewalTest.java         (2 tests)
│           ├── NotificationTest.java    (5 tests)
│           └── AuditLogTest.java        (6 tests)
```

---

## 2. Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Programming Language | Java | 21 |
| Automation Library | Selenium WebDriver | 4.18.1 |
| Driver Management | WebDriverManager | 5.7.0 |
| Test Framework | TestNG | 7.9.0 |
| Reporting | ExtentReports | 5.1.1 |
| Build Tool | Apache Maven | 3.9.6 |

---

## 3. Configuration

### config.properties

```properties
base.url=http://localhost:5173
browser=chrome
headless=true
implicit.wait=10
explicit.wait=15
page.load.timeout=30
screenshot.on.failure=true
screenshot.dir=screenshots/
admin.email=admin@cis.com
admin.password=Admin@123
```

| Property | Description | Default |
|----------|-------------|---------|
| `base.url` | Application URL | http://localhost:5173 |
| `browser` | Browser to use (chrome/firefox) | chrome |
| `headless` | Run in headless mode | true |
| `implicit.wait` | Implicit wait in seconds | 10 |
| `explicit.wait` | Explicit wait in seconds | 15 |
| `page.load.timeout` | Page load timeout in seconds | 30 |
| `screenshot.on.failure` | Capture screenshot on test failure | true |
| `screenshot.dir` | Directory for failure screenshots | screenshots/ |

---

## 4. Design Patterns

### 4.1 Page Object Model (POM)

Each page of the application is represented by a Java class. The class encapsulates:
- **Locators**: Static `By` constants for all interactive elements
- **Actions**: Methods that perform user interactions (click, type, navigate)
- **Verifications**: Methods that check page state (isDisplayed, getText, getCount)

**Example — LoginPage.java**:
```java
public class LoginPage extends BasePage {
    private static final By EMAIL_INPUT = By.cssSelector("input[type='email']");
    private static final By PASSWORD_INPUT = By.cssSelector("input[type='password']");
    private static final By SIGN_IN_BUTTON = By.cssSelector("button[type='submit']");

    public DashboardPage login(String email, String password, WebDriverWait wait) {
        enterEmail(email);
        enterPassword(password);
        clickSignIn();
        waitUtils.waitForUrlContains("/dashboard");
        return new DashboardPage(driver, wait);
    }
}
```

### 4.2 BasePage Abstraction

All page objects extend `BasePage`, which provides:
- `click(By locator)` — waits for element to be clickable, then clicks
- `type(By locator, String text)` — clears field and types text
- `getText(By locator)` — waits for element to be visible, returns text
- `isDisplayed(By locator)` — checks if element is displayed (no-throw)
- `findElements(By locator)` — returns list of matching elements
- `scrollToElement(By locator)` — scrolls element into viewport
- `clickByJs(By locator)` — clicks via JavaScript (fallback for obscured elements)

### 4.3 BaseTest Lifecycle

```
@BeforeSuite    → loadConfig()         # Load config.properties
@BeforeClass    → setUp()              # Create WebDriver instance
@BeforeMethod   → (per test class)     # Navigate to starting page
@Test           → test method          # Execute test
@AfterMethod    → captureScreenshot()  # Screenshot on failure
@AfterClass     → tearDown()           # Quit WebDriver
```

### 4.4 Wait Strategy

The framework uses a layered wait approach:
1. **Implicit wait** (10s): Global fallback for element discovery
2. **Explicit waits** (15s): Targeted waits in `WaitUtils` for specific conditions
3. **Sleep buffers**: Short `Thread.sleep()` calls for async UI updates (500ms–1500ms)

**WaitUtils methods**:
- `waitForVisible(By locator)` — ExpectedConditions.visibilityOfElementLocated
- `waitForClickable(By locator)` — ExpectedConditions.elementToBeClickable
- `waitForText(By locator, String text)` — ExpectedConditions.textToBePresentInElement
- `waitForUrlContains(String urlPart)` — ExpectedConditions.urlContains
- `waitForPageLoad()` — JavaScript document.readyState check
- `sleep(long ms)` — Thread.sleep wrapper for async operations

---

## 5. Running Tests

### Prerequisites

1. Java 21 installed with `JAVA_HOME` set
2. Maven 3.9.6 on PATH
3. SecureInsure backend running on port 8080
4. SecureInsure frontend running on port 5173

### Commands

```bash
# Run all tests
cd insurance-automation
mvn test

# Run specific test class
mvn test -Dtest=LoginTest

# Run specific test method
mvn test -Dtest=LoginTest#testValidAdminLogin

# Run with visible browser (non-headless)
# Edit config.properties: headless=false
mvn test

# Run with Firefox
# Edit config.properties: browser=firefox
mvn test

# Run specific TestNG suite
mvn test -DsuiteXmlFile=src/test/resources/testng.xml
```

---

## 6. Test Classes Reference

### LoginTest (5 tests)
| Test | Description |
|------|-------------|
| testLoginPageDisplayed | Verify email and password fields visible |
| testValidAdminLogin | Login with admin credentials, verify redirect to /dashboard |
| testInvalidPassword | Login with wrong password, verify stays on /login |
| testEmptyFieldsValidation | Click Sign In with empty fields, verify stays on /login |
| testSignInButtonPresent | Verify Sign In button is present and enabled |

### DashboardTest (8 tests)
| Test | Description |
|------|-------------|
| testDashboardDisplayed | Verify dashboard page loads after login |
| testDashboardTitle | Verify heading contains "Dashboard" |
| testStatCardsDisplayed | Verify at least 4 stat cards |
| testRecentActivitySection | Verify Recent Activity section present |
| testSidebarNavigation | Verify at least 8 sidebar links |
| testSidebarDashboardLink | Verify "Dashboard" link in sidebar |
| testSidebarCustomersLink | Verify "Customers" link in sidebar |
| testSidebarPoliciesLink | Verify "Policies" link in sidebar |

### NavigationTest (8 tests)
| Test | Description |
|------|-------------|
| testNavigateToCustomers | Click Customers link, verify URL contains /customers |
| testNavigateToProducts | Click Products link, verify URL contains /products |
| testNavigateToPolicies | Click Policies link, verify URL contains /policies |
| testNavigateToClaims | Click Claims link, verify URL contains /claims |
| testNavigateToPayments | Click Payments link, verify URL contains /payments |
| testNavigateToNotifications | Click Notifications link, verify URL |
| testNavigateToAuditLog | Click Audit link, verify URL contains /audit |
| testNavigateToRenewals | Click Renewals link, verify URL contains /renewals |

### CustomerTest (6 tests)
| Test | Description |
|------|-------------|
| testCustomerPageDisplayed | Verify customer list page loads |
| testCustomerPageHeading | Verify heading contains "Customer" |
| testRegisterButtonDisplayed | Verify Register button visible for admin |
| testCustomerTableHasData | Verify table loads without errors |
| testCustomerTableHeaders | Verify at least 3 column headers |
| testPaginationPresent | Verify pagination when data exists |

### ProductCatalogTest (4 tests)
| Test | Description |
|------|-------------|
| testProductCatalogDisplayed | Verify product catalog page loads |
| testProductCatalogHeading | Verify heading contains "Product" |
| testProductCardsDisplayed | Verify at least 1 product card |
| testProductNamesVisible | Verify product names are visible |

### PolicyTest (5 tests)
| Test | Description |
|------|-------------|
| testPolicyPageDisplayed | Verify policy list page loads |
| testPolicyPageHeading | Verify heading contains "Polic" |
| testPolicyTableLoads | Verify table loads without errors |
| testPolicyStatusBadges | Verify status badges on rows |
| testPolicyPagination | Verify pagination when data exists |

### ClaimTest (4 tests)
| Test | Description |
|------|-------------|
| testClaimsPageDisplayed | Verify claims page loads |
| testClaimsPageHeading | Verify heading contains "Claim" |
| testFileClaimButtonDisplayed | Verify File Claim button visible |
| testClaimsTableLoads | Verify table loads without errors |

### PaymentTest (2 tests), RenewalTest (2 tests)
Page display and table loading verification.

### NotificationTest (5 tests)
| Test | Description |
|------|-------------|
| testNotificationPageDisplayed | Verify notification page loads |
| testAllTabDisplayed | Verify All tab present |
| testUnreadTabDisplayed | Verify Unread tab present |
| testMarkAllReadButton | Verify Mark All Read button present |
| testClickUnreadTab | Verify tab switching works |

### AuditLogTest (6 tests)
| Test | Description |
|------|-------------|
| testAuditLogPageDisplayed | Verify audit log page loads |
| testAuditLogHeading | Verify heading contains "Audit" |
| testAuditLogTableHasEntries | Verify at least 1 audit entry |
| testActionBadgesDisplayed | Verify action badges on entries |
| testEntityFilterPresent | Verify entity filter dropdown |
| testAuditLogPagination | Verify pagination displayed |

---

## 7. Extending the Framework

### Adding a New Page Object

1. Create a new class extending `BasePage` in `pages/`
2. Define `static final By` locators for all elements
3. Create action methods (click, type, select) and verification methods (isDisplayed, getText)
4. Accept `WebDriver` and `WebDriverWait` in the constructor, call `super(driver, wait)`

### Adding a New Test Class

1. Create a new class extending `BaseTest` in `tests/`
2. Override `setUp()` to login and navigate to the target page
3. Write `@Test` methods using page object methods and TestNG assertions
4. Add the class to `testng.xml`

### Locator Strategy Priority

1. `By.cssSelector` — preferred for class-based and attribute selectors
2. `By.xpath` — for text-based matching and complex relationships
3. `By.id` — when unique IDs are available
4. Avoid: `By.className` (fragile with utility classes), `By.linkText` (locale-dependent)
