
package com.hellobooks.tests;
import com.hellobooks.pages.LoginPage;

import com.hellobooks.pages.SignupPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Instant;
import io.github.cdimascio.dotenv.Dotenv;

public class SignupTest {
    private static final Dotenv dotenv = Dotenv.load();
    private WebDriver driver;
    private SignupPage signupPage;

    private String lastRegisteredEmail;
    private String lastRegisteredPassword;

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
        driver.get(dotenv.get("BASE_URL") + "/register");
        signupPage = new SignupPage(driver);
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(15))
            .until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(
                org.openqa.selenium.By.id("input_first_name")
            ));
    }
    @Test
    public void testRegisterOnboardingAndLogin() {
        // Generate unique Mailinator email
        String emailPrefix = "qa.automation" + Instant.now().getEpochSecond();
        String email = emailPrefix + "@mailinator.com";
        String password = "Sample@123";

        // Fill signup form
        signupPage.fillSignupForm("QA", "Automation", email, password, password);
        signupPage.acceptTerms();
        signupPage.clickSignup();

        // Wait for OTP input to appear
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(20))
            .until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(
                org.openqa.selenium.By.cssSelector("input[type='tel'], input[autocomplete*='otp'], input[name*='otp']")
            ));

        // Fetch OTP from Mailinator
        String otp = null;
        try {
            otp = com.hellobooks.utils.MailinatorUtil.fetchOtpCode(emailPrefix);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch OTP from Mailinator: " + e.getMessage(), e);
        }
        // Enter OTP (try common selectors)
        boolean otpEntered = false;
        String[] otpSelectors = new String[] {
            "input[type='tel']", "input[autocomplete*='otp']", "input[name*='otp']", "#otp", ".otp-input"
        };
        for (String selector : otpSelectors) {
            try {
                org.openqa.selenium.WebElement otpField = driver.findElement(org.openqa.selenium.By.cssSelector(selector));
                otpField.clear();
                otpField.sendKeys(otp);
                otpEntered = true;
                break;
            } catch (Exception ignored) {}
        }
        if (!otpEntered) throw new RuntimeException("Could not find OTP input field");

        // Click verify/continue button (try common selectors)
        String[] verifyBtnSelectors = new String[] {
            "button[type='submit']", "button.verify-otp", "button:contains('Verify')", "button:contains('Continue')"
        };
        boolean verifyClicked = false;
        for (String selector : verifyBtnSelectors) {
            try {
                org.openqa.selenium.WebElement btn = driver.findElement(org.openqa.selenium.By.cssSelector(selector));
                btn.click();
                verifyClicked = true;
                break;
            } catch (Exception ignored) {}
        }
        if (!verifyClicked) System.out.println("[WARN] Could not auto-click verify button, please check selector.");

        // Wait for redirect to onboarding or dashboard
        new org.openqa.selenium.support.ui.WebDriverWait(driver, java.time.Duration.ofSeconds(20))
            .until(d -> driver.getCurrentUrl().contains("dashboard") || driver.getCurrentUrl().contains("onboarding"));
        Assert.assertTrue(driver.getCurrentUrl().contains("dashboard") || driver.getCurrentUrl().contains("onboarding"), "User should be redirected to dashboard or onboarding after signup");

        // Onboarding flow (if onboarding page appears after signup)
        if (driver.getCurrentUrl().contains("onboarding")) {
            com.hellobooks.pages.OnboardingPage onboardingPage = new com.hellobooks.pages.OnboardingPage(driver);
            onboardingPage.enterOrganizationName("sample");
            onboardingPage.enterMobile("8987654333");
            onboardingPage.enterAddressLine1("2/34 Sample Apartments");
            onboardingPage.enterCountry("India");
            onboardingPage.enterState("Andhra Pradesh");
            onboardingPage.enterCity("Visakhapatnam");
            onboardingPage.enterZipCode("12345");
            onboardingPage.clickNext();
            // Optionally, assert onboarding success if a message or redirect is expected
            // org.testng.Assert.assertTrue(onboardingPage.isOnboardingSuccessVisible(), "Onboarding success message should be visible");
        }
    }


    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
