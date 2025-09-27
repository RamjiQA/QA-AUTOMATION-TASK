package com.hellobooks.tests;

import com.hellobooks.pages.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import io.github.cdimascio.dotenv.Dotenv;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.hellobooks.utils.ScreenshotUtil;

public class LoginValidationTest {
    private static final Dotenv dotenv = Dotenv.load();
    private WebDriver driver;
    private LoginPage loginPage;

    @BeforeMethod
    public void setUp() {
        String browser = dotenv.get("BROWSER", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(dotenv.get("HEADLESS", "false"));
        
        WebDriverManager.chromedriver().setup();
        ChromeOptions chromeOptions = new ChromeOptions();
        if (headless) chromeOptions.addArguments("--headless=new");
        driver = new ChromeDriver(chromeOptions);
        driver.manage().window().maximize();
        driver.get(dotenv.get("BASE_URL") + "/login");
        loginPage = new LoginPage(driver);
    }

    @Test(description = "TC023 - Invalid Login - Wrong Password")
    public void testInvalidLoginWrongPassword() {
        loginPage.enterEmail("samplemail178@gmail.com");
        loginPage.enterPassword("WrongPassword");
        loginPage.clickLogin();
        
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for wrong password");
    }

    @Test(description = "TC024 - Invalid Login - Unregistered Email")
    public void testInvalidLoginUnregisteredEmail() {
        loginPage.enterEmail("nonexistent@example.com");
        loginPage.enterPassword("AnyPassword");
        loginPage.clickLogin();
        
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for unregistered email");
    }

    @Test(description = "TC025 - Empty Fields - Email")
    public void testEmptyFieldsEmail() {
        // Leave email empty
        loginPage.enterPassword("Test@123");
        loginPage.clickLogin();
        
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for empty email");
    }

    @Test(description = "TC026 - Empty Fields - Password")
    public void testEmptyFieldsPassword() {
        loginPage.enterEmail("test@example.com");
        // Leave password empty
        loginPage.clickLogin();
        
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for empty password");
    }

    @Test(description = "TC027 - Password Security - Masking")
    public void testPasswordSecurityMasking() {
        loginPage.enterPassword("TestPassword123");
        
        Assert.assertTrue(loginPage.isPasswordFieldMasked(), 
            "Password field should be masked (type='password')");
    }

    @Test(description = "TC028 - Remember Me Functionality")
    public void testRememberMeFunctionality() {
        loginPage.enterEmail("samplemail178@gmail.com");
        loginPage.enterPassword("Sample@123");
        loginPage.checkRememberMe();
        loginPage.clickLogin();
        
        // Wait for login to complete
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Check if remember me was checked
        Assert.assertTrue(loginPage.isRememberMeChecked(), 
            "Remember me checkbox should be checked");
    }

    @Test(description = "TC032 - Email Format Validation")
    public void testEmailFormatValidation() {
        loginPage.enterEmail("test@"); // Invalid format
        loginPage.enterPassword("Test@123");
        loginPage.clickLogin();
        
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for invalid email format");
    }

    @Test(description = "TC031 - Rate Limiting - Multiple Failed Attempts")
    public void testRateLimitingMultipleFailedAttempts() {
        // Try multiple failed login attempts
        for (int i = 0; i < 6; i++) {
            loginPage.enterEmail("samplemail178@gmail.com");
            loginPage.enterPassword("WrongPassword" + i);
            loginPage.clickLogin();
            
            // Wait a bit between attempts
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // Check if rate limiting is applied
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
            "Rate limiting should be applied after multiple failed attempts");
    }

    @Test(description = "TC033 - Login Button State")
    public void testLoginButtonState() {
        // Initially button should be enabled
        Assert.assertTrue(loginPage.isLoginButtonEnabled(), 
            "Login button should be enabled initially");
        
        // After entering credentials, button should still be enabled
        loginPage.enterEmail("test@example.com");
        loginPage.enterPassword("Test@123");
        Assert.assertTrue(loginPage.isLoginButtonEnabled(), 
            "Login button should be enabled after entering credentials");
    }

    @Test(description = "TC034 - Field Clearing Functionality")
    public void testFieldClearingFunctionality() {
        loginPage.enterEmail("test@example.com");
        loginPage.enterPassword("Test@123");
        
        // Clear fields
        loginPage.clearAllFields();
        
        Assert.assertTrue(loginPage.getEmailFieldValue().isEmpty(), 
            "Email field should be cleared");
        Assert.assertTrue(loginPage.getPasswordFieldType().equals("password"), 
            "Password field should still be masked after clearing");
    }

    @Test(description = "TC035 - Navigation Links Presence")
    public void testNavigationLinksPresence() {
        Assert.assertTrue(loginPage.isSignupLinkPresent(), 
            "Signup link should be present on login page");
        Assert.assertTrue(loginPage.isForgotPasswordLinkPresent(), 
            "Forgot password link should be present on login page");
    }

    @Test(description = "TC036 - Page Title and URL")
    public void testPageTitleAndUrl() {
        String currentUrl = loginPage.getCurrentUrl();
        String pageTitle = loginPage.getPageTitle();
        
        Assert.assertTrue(currentUrl.contains("login"), 
            "URL should contain 'login'");
        Assert.assertFalse(pageTitle.isEmpty(), 
            "Page title should not be empty");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            ScreenshotUtil.takeScreenshot(driver, this.getClass().getSimpleName() + "_" + 
                Thread.currentThread().getStackTrace()[1].getMethodName());
            driver.quit();
        }
    }
}
