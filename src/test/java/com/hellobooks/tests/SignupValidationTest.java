package com.hellobooks.tests;

import com.hellobooks.pages.SignupPage;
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

public class SignupValidationTest {
    private static final Dotenv dotenv = Dotenv.load();
    private WebDriver driver;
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
        driver.get(dotenv.get("BASE_URL") + "/register");
        signupPage = new SignupPage(driver);
    }

    @Test(description = "TC002 - Required Field Validation - First Name")
    public void testRequiredFieldValidationFirstName() {
        // Leave first name empty
        signupPage.enterLastName("Test");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for empty first name");
    }

    @Test(description = "TC003 - Required Field Validation - Last Name")
    public void testRequiredFieldValidationLastName() {
        signupPage.enterFirstName("Test");
        // Leave last name empty
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for empty last name");
    }

    @Test(description = "TC004 - Required Field Validation - Email")
    public void testRequiredFieldValidationEmail() {
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("User");
        // Leave email empty
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for empty email");
    }

    @Test(description = "TC005 - Required Field Validation - Password")
    public void testRequiredFieldValidationPassword() {
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("User");
        signupPage.enterEmail("test@example.com");
        // Leave password empty
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for empty password");
    }

    @Test(description = "TC006 - Email Format Validation - Invalid Format")
    public void testEmailFormatValidationInvalid() {
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("User");
        signupPage.enterEmail("test@"); // Invalid format
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for invalid email format");
    }

    @Test(description = "TC007 - Email Format Validation - Missing @ Symbol")
    public void testEmailFormatValidationMissingAt() {
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("User");
        signupPage.enterEmail("testexample.com"); // Missing @
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for email missing @ symbol");
    }

    @Test(description = "TC009 - Password Policy - Weak Password")
    public void testPasswordPolicyWeakPassword() {
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("User");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("abc123"); // Weak password
        signupPage.enterConfirmPassword("abc123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for weak password");
    }

    @Test(description = "TC010 - Password Policy - Short Password")
    public void testPasswordPolicyShortPassword() {
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("User");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Abc1"); // Short password
        signupPage.enterConfirmPassword("Abc1");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for short password");
    }

    @Test(description = "TC011 - Password Policy - No Special Character")
    public void testPasswordPolicyNoSpecialChar() {
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("User");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Password123"); // No special character
        signupPage.enterConfirmPassword("Password123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for password without special character");
    }

    @Test(description = "TC012 - Password Confirmation Mismatch")
    public void testPasswordConfirmationMismatch() {
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("User");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@456"); // Different password
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
            "Error message should be displayed for password mismatch");
    }

    @Test(description = "TC014 - XSS Security Test - First Name")
    public void testXSSSecurityFirstName() {
        signupPage.enterFirstName("<script>alert('XSS')</script>");
        signupPage.enterLastName("User");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        // Check if input is sanitized (should not contain script tags)
        String firstNameValue = signupPage.getFirstNameFieldValue();
        Assert.assertFalse(firstNameValue.contains("<script>"), 
            "XSS payload should be sanitized in first name field");
    }

    @Test(description = "TC015 - XSS Security Test - Last Name")
    public void testXSSSecurityLastName() {
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("<img src=x onerror=alert('XSS')>");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        // Check if input is sanitized
        String lastNameValue = signupPage.getLastNameFieldValue();
        Assert.assertFalse(lastNameValue.contains("<img"), 
            "XSS payload should be sanitized in last name field");
    }

    @Test(description = "TC016 - Input Length Validation - Long First Name")
    public void testInputLengthValidationLongFirstName() {
        String longFirstName = "A".repeat(300); // 300 characters
        signupPage.enterFirstName(longFirstName);
        signupPage.enterLastName("User");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        // Should either show error or truncate input
        String actualValue = signupPage.getFirstNameFieldValue();
        Assert.assertTrue(actualValue.length() <= 256 || signupPage.isErrorMessageDisplayed(), 
            "Long first name should be truncated or show validation error");
    }

    @Test(description = "TC018 - Terms and Conditions - Not Accepted")
    public void testTermsAndConditionsNotAccepted() {
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("User");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        // Do not accept terms
        signupPage.clickSignup();
        
        Assert.assertTrue(signupPage.isErrorMessageDisplayed() || !signupPage.isSignupButtonEnabled(), 
            "Error should be displayed or signup should be disabled when terms are not accepted");
    }

    @Test(description = "TC020 - OTP Verification - Invalid OTP")
    public void testOTPVerificationInvalid() {
        // First complete signup form
        signupPage.enterFirstName("Test");
        signupPage.enterLastName("User");
        signupPage.enterEmail("test@example.com");
        signupPage.enterPassword("Test@123");
        signupPage.enterConfirmPassword("Test@123");
        signupPage.acceptTerms();
        signupPage.clickSignup();
        
        // Wait for OTP field to appear
        try {
            Thread.sleep(3000); // Wait for OTP field
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        if (signupPage.isOTPFieldVisible()) {
            signupPage.enterOTP("123456"); // Invalid OTP
            signupPage.clickVerifyOTP();
            
            Assert.assertTrue(signupPage.isErrorMessageDisplayed(), 
                "Error message should be displayed for invalid OTP");
        }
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
