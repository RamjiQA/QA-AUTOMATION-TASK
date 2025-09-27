

package com.hellobooks.tests;
import io.qameta.allure.*;
import io.github.cdimascio.dotenv.Dotenv;
import com.hellobooks.pages.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@Epic("HelloBooks Login")
@Feature("Login Flow")
public class LoginTest {
    private static final Dotenv dotenv = Dotenv.load();
    private WebDriver driver;
    private LoginPage loginPage;
    @Test
    @Story("Security - Password Masking")
    @Description("Verify that the password input is masked (type='password') and clipboard copy is blocked if required.")
    public void testPasswordFieldSecurity() {
        // Check password field is masked
        org.openqa.selenium.WebElement passwordField = driver.findElement(org.openqa.selenium.By.id("input_password"));
        String type = passwordField.getAttribute("type");
        Assert.assertEquals(type, "password", "Password field should be masked (type='password')");

        // Clipboard copy prevention (optional, if required by policy)
        // Try to select and copy password value
        passwordField.sendKeys("TestPassword123");
        passwordField.sendKeys(org.openqa.selenium.Keys.CONTROL, "a");
        passwordField.sendKeys(org.openqa.selenium.Keys.CONTROL, "c");
        // Try to read clipboard (not possible directly in Selenium, so this is a placeholder for manual check)
        // If you want to automate, use JavaScript to try to read clipboard, but browsers may block this for security
        // Example: ((JavascriptExecutor)driver).executeScript("return navigator.clipboard.readText();");
        // For now, just document that clipboard copy prevention is not enforced by automation
    }

    @BeforeMethod
    public void setUp() {
        String browser = dotenv.get("BROWSER", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(dotenv.get("HEADLESS", "false"));
        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                org.openqa.selenium.firefox.FirefoxOptions ffOptions = new org.openqa.selenium.firefox.FirefoxOptions();
                if (headless) ffOptions.addArguments("-headless");
                driver = new org.openqa.selenium.firefox.FirefoxDriver(ffOptions);
                break;
            case "edge":
                WebDriverManager.edgedriver().setup();
                org.openqa.selenium.edge.EdgeOptions edgeOptions = new org.openqa.selenium.edge.EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless=new");
                driver = new org.openqa.selenium.edge.EdgeDriver(edgeOptions);
                break;
            default:
                WebDriverManager.chromedriver().setup();
                org.openqa.selenium.chrome.ChromeOptions chromeOptions = new org.openqa.selenium.chrome.ChromeOptions();
                if (headless) chromeOptions.addArguments("--headless=new");
                driver = new org.openqa.selenium.chrome.ChromeDriver(chromeOptions);
        }
        driver.manage().window().maximize();
        driver.get(dotenv.get("BASE_URL") + "/login");
        loginPage = new LoginPage(driver);
    }


    @Test
    @Story("Valid Login")
    @Description("Login with valid credentials and verify dashboard redirect.")
    public void testValidLogin() {
        loginPage.enterEmail("samplemail178@gmail.com");
        loginPage.enterPassword("Sample@123");
        loginPage.clickLogin();
        // Wait for redirect to onboarding page (increase timeout and print actual URL)
        try {
            new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(20))
                .until(d -> driver.getCurrentUrl().contains("onboarding"));
        } catch (Exception e) {
            System.out.println("[DEBUG] Timeout waiting for onboarding. Current URL: " + driver.getCurrentUrl());
            throw e;
        }
        String actualUrl = driver.getCurrentUrl();
        System.out.println("[DEBUG] Actual URL after login: " + actualUrl);
        Assert.assertTrue(actualUrl.contains("onboarding"), "User should be redirected to onboarding after login. Actual URL: " + actualUrl);
    }

    @Test
    @Story("Invalid Login")
    @Description("Login with invalid credentials and verify error message.")
    public void testInvalidLogin() {
        loginPage.enterEmail("invaliduser@example.com");
        loginPage.enterPassword("WrongPassword");
        loginPage.clickLogin();
        Assert.assertTrue(loginPage.getErrorMessage().toLowerCase().contains("invalid") || loginPage.getErrorMessage().equals("*"), "Error message should be shown for invalid login");
    }


    @io.qameta.allure.Attachment(value = "Screenshot on Failure", type = "image/png")
    public byte[] saveScreenshot(byte[] screenShot) {
        return screenShot;
    }

    @org.testng.annotations.AfterMethod
    public void captureFailure(org.testng.ITestResult result) {
        if (!result.isSuccess() && driver != null) {
            // Save screenshot to Allure report
            try {
                byte[] screenshot = ((org.openqa.selenium.TakesScreenshot) driver).getScreenshotAs(org.openqa.selenium.OutputType.BYTES);
                saveScreenshot(screenshot);
            } catch (Exception ignored) {}
            // Also save to local file for legacy reporting
            com.hellobooks.utils.ScreenshotUtil.takeScreenshot(driver, result.getName());
        }
        if (driver != null) {
            driver.quit();
        }
    }
}
