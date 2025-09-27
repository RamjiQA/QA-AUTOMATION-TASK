package com.hellobooks.tests;

import com.hellobooks.pages.OnboardingPage;
import com.hellobooks.pages.SignupPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Instant;

public class OnboardingTest {
    private WebDriver driver;
    private SignupPage signupPage;
    private OnboardingPage onboardingPage;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://dev.hellobooks.ai/signup");
        signupPage = new SignupPage(driver);
    }

    @Test
    public void testOnboardingFlow() {
        String uniqueEmail = "qa.automation+" + Instant.now().getEpochSecond() + "@example.com";
            signupPage.enterFirstName("Test");
            signupPage.enterLastName("OrgUser");
        signupPage.enterEmail(uniqueEmail);
        signupPage.enterPassword("ValidPassword123");
            signupPage.enterConfirmPassword("ValidPassword123");
        signupPage.clickSignup();
        // Assume onboarding page appears after signup
        onboardingPage = new OnboardingPage(driver);
    onboardingPage.enterOrganizationName("Test Organization");
    onboardingPage.clickNext();
        Assert.assertTrue(onboardingPage.isOnboardingSuccessVisible(), "Onboarding success message should be visible");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
