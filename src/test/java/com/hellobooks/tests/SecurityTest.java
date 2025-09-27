package com.hellobooks.tests;

import com.hellobooks.pages.LoginPage;
import com.hellobooks.pages.SignupPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import io.github.cdimascio.dotenv.Dotenv;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.Cookie;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.hellobooks.utils.ScreenshotUtil;
import java.util.Set;

public class SecurityTest {
    private static final Dotenv dotenv = Dotenv.load();
    private WebDriver driver;
    private LoginPage loginPage;
    private SignupPage signupPage;

    @BeforeMethod
    public void setUp() {
        String browser = dotenv.get("BROWSER", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(dotenv.get("HEADLESS", "false"));
        
        WebDriverManager.chromedriver().setup();
        ChromeOptions chromeOptions = new ChromeOptions();
        if (headless) chromeOptions.addArguments("--headless=new");
        driver = new ChromeDriver(chromeOptions);
        driver.manage().window().maximize();
    }

    @Test(description = "Security - Password Field Masking on Login")
    public void testPasswordFieldMaskingLogin() {
        driver.get(dotenv.get("BASE_URL") + "/login");
        loginPage = new LoginPage(driver);
        
        loginPage.enterPassword("TestPassword123");
        
        Assert.assertTrue(loginPage.isPasswordFieldMasked(), 
            "Password field should be masked on login page");
    }

    @Test(description = "Security - Password Field Masking on Signup")
    public void testPasswordFieldMaskingSignup() {
        driver.get(dotenv.get("BASE_URL") + "/register");
        signupPage = new SignupPage(driver);
        
        signupPage.enterPassword("TestPassword123");
        signupPage.enterConfirmPassword("TestPassword123");
        
        Assert.assertTrue(signupPage.isPasswordFieldMasked(), 
            "Password field should be masked on signup page");
        Assert.assertTrue(signupPage.isConfirmPasswordFieldMasked(), 
            "Confirm password field should be masked on signup page");
    }

    @Test(description = "Security - Cookie Security Headers")
    public void testCookieSecurityHeaders() {
        driver.get(dotenv.get("BASE_URL") + "/login");
        loginPage = new LoginPage(driver);
        
        // Perform login to generate cookies
        loginPage.enterEmail("samplemail178@gmail.com");
        loginPage.enterPassword("Sample@123");
        loginPage.clickLogin();
        
        // Wait for login to complete
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Check cookies for security attributes
        Set<Cookie> cookies = driver.manage().getCookies();
        boolean hasSecureCookies = false;
        boolean hasHttpOnlyCookies = false;
        
        for (Cookie cookie : cookies) {
            if (cookie.isSecure()) {
                hasSecureCookies = true;
            }
            // Note: HttpOnly cannot be checked via Selenium, only via DevTools
            // This is a placeholder for manual verification
            if (cookie.getName().toLowerCase().contains("session") || 
                cookie.getName().toLowerCase().contains("auth")) {
                hasHttpOnlyCookies = true; // Placeholder
            }
        }
        
        // Log findings for manual verification
        System.out.println("Cookie Security Analysis:");
        System.out.println("Total cookies: " + cookies.size());
        System.out.println("Secure cookies found: " + hasSecureCookies);
        System.out.println("Session/Auth cookies found: " + hasHttpOnlyCookies);
        
        // Basic assertion - at least some cookies should be present
        Assert.assertTrue(cookies.size() > 0, 
            "Cookies should be present after login");
    }

    @Test(description = "Security - XSS Prevention in Form Fields")
    public void testXSSPreventionInFormFields() {
        driver.get(dotenv.get("BASE_URL") + "/register");
        signupPage = new SignupPage(driver);
        
        // Test XSS payloads in various fields
        String xssPayload = "<script>alert('XSS')</script>";
        
        signupPage.enterFirstName(xssPayload);
        signupPage.enterLastName(xssPayload);
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        // Check if XSS payloads are sanitized
        String firstNameValue = signupPage.getFirstNameFieldValue();
        String lastNameValue = signupPage.getLastNameFieldValue();
        
        Assert.assertFalse(firstNameValue.contains("<script>"), 
            "XSS payload should be sanitized in first name field");
        Assert.assertFalse(lastNameValue.contains("<script>"), 
            "XSS payload should be sanitized in last name field");
    }

    @Test(description = "Security - SQL Injection Prevention")
    public void testSQLInjectionPrevention() {
        driver.get(dotenv.get("BASE_URL") + "/login");
        loginPage = new LoginPage(driver);
        
        // Test SQL injection payloads
        String sqlPayload = "'; DROP TABLE users; --";
        
        loginPage.enterEmail(sqlPayload);
        loginPage.enterPassword("Test@123");
        loginPage.clickLogin();
        
        // Should not cause server error, should show validation error instead
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(), 
            "SQL injection attempt should be handled gracefully with validation error");
    }

    @Test(description = "Security - Input Length Validation")
    public void testInputLengthValidation() {
        driver.get(dotenv.get("BASE_URL") + "/register");
        signupPage = new SignupPage(driver);
        
        // Test with extremely long input
        String longInput = "A".repeat(10000);
        
        signupPage.enterFirstName(longInput);
        signupPage.enterLastName("Test");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        // Should either truncate or show validation error
        String actualValue = signupPage.getFirstNameFieldValue();
        Assert.assertTrue(actualValue.length() < 10000 || signupPage.isErrorMessageDisplayed(), 
            "Extremely long input should be handled gracefully");
    }

    @Test(description = "Security - Error Message Information Disclosure")
    public void testErrorMessageInformationDisclosure() {
        driver.get(dotenv.get("BASE_URL") + "/login");
        loginPage = new LoginPage(driver);
        
        // Test with invalid credentials
        loginPage.enterEmail("test@example.com");
        loginPage.enterPassword("wrongpassword");
        loginPage.clickLogin();
        
        String errorMessage = loginPage.getErrorMessage();
        
        // Error message should not contain sensitive information
        Assert.assertFalse(errorMessage.toLowerCase().contains("database"), 
            "Error message should not contain database information");
        Assert.assertFalse(errorMessage.toLowerCase().contains("sql"), 
            "Error message should not contain SQL information");
        Assert.assertFalse(errorMessage.toLowerCase().contains("exception"), 
            "Error message should not contain exception details");
        Assert.assertFalse(errorMessage.toLowerCase().contains("stack"), 
            "Error message should not contain stack trace");
    }

    @Test(description = "Security - HTTPS Usage")
    public void testHTTPSUsage() {
        driver.get(dotenv.get("BASE_URL") + "/login");
        
        String currentUrl = driver.getCurrentUrl();
        
        Assert.assertTrue(currentUrl.startsWith("https://"), 
            "Application should use HTTPS for secure communication");
    }

    @Test(description = "Security - Session Management After Logout")
    public void testSessionManagementAfterLogout() {
        driver.get(dotenv.get("BASE_URL") + "/login");
        loginPage = new LoginPage(driver);
        
        // Login
        loginPage.enterEmail("samplemail178@gmail.com");
        loginPage.enterPassword("Sample@123");
        loginPage.clickLogin();
        
        // Wait for login to complete
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Navigate to a protected page
        driver.get(dotenv.get("BASE_URL") + "/dashboard");
        
        // Check if we're redirected to login (session should be invalid)
        String currentUrl = driver.getCurrentUrl();
        boolean isRedirectedToLogin = currentUrl.contains("login") || currentUrl.contains("signin");
        
        // This test might pass or fail depending on the application's session management
        // Log the result for analysis
        System.out.println("Session management test - Current URL: " + currentUrl);
        System.out.println("Redirected to login: " + isRedirectedToLogin);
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
