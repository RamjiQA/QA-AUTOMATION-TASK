package com.hellobooks.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class OnboardingPage {
    private WebDriver driver;
    private WebDriverWait wait;

    @FindBy(id = "input_organization_name")
    private WebElement orgNameField;

    @FindBy(xpath = "//input[@type='tel']")
    private WebElement mobileField;

    @FindBy(id = "input_address_line_1")
    private WebElement addressLine1Field;

    @FindBy(xpath = "//input[@placeholder='Select country']")
    private WebElement countryField;

    @FindBy(xpath = "//input[@placeholder='Select province/state']")
    private WebElement stateField;

    @FindBy(xpath = "//input[@placeholder='Select city']")
    private WebElement cityField;

    @FindBy(id = "input_zip_code")
    private WebElement zipCodeField;

    @FindBy(xpath = "//div[contains(@class,'text-nowrap')]")
    private WebElement nextButton;

    @FindBy(css = ".onboarding-success")
    private WebElement onboardingSuccessMessage;

    public OnboardingPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }


    public void enterOrganizationName(String orgName) {
        wait.until(ExpectedConditions.visibilityOf(orgNameField));
        orgNameField.clear();
        orgNameField.sendKeys(orgName);
    }

    public void enterMobile(String mobile) {
        wait.until(ExpectedConditions.visibilityOf(mobileField));
        mobileField.clear();
        mobileField.sendKeys(mobile);
    }

    public void enterAddressLine1(String address) {
        wait.until(ExpectedConditions.visibilityOf(addressLine1Field));
        addressLine1Field.clear();
        addressLine1Field.sendKeys(address);
    }

    public void enterCountry(String country) {
        wait.until(ExpectedConditions.visibilityOf(countryField));
        countryField.clear();
        countryField.sendKeys(country);
        // Optionally select from dropdown if needed
        countryField.sendKeys(org.openqa.selenium.Keys.ENTER);
    }

    public void enterState(String state) {
        wait.until(ExpectedConditions.visibilityOf(stateField));
        stateField.clear();
        stateField.sendKeys(state);
        stateField.sendKeys(org.openqa.selenium.Keys.ENTER);
    }

    public void enterCity(String city) {
        wait.until(ExpectedConditions.visibilityOf(cityField));
        cityField.clear();
        cityField.sendKeys(city);
        cityField.sendKeys(org.openqa.selenium.Keys.ENTER);
    }

    public void enterZipCode(String zip) {
        wait.until(ExpectedConditions.visibilityOf(zipCodeField));
        zipCodeField.clear();
        zipCodeField.sendKeys(zip);
    }

    public void clickNext() {
        wait.until(ExpectedConditions.elementToBeClickable(nextButton));
        nextButton.click();
    }

    public boolean isOnboardingSuccessVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOf(onboardingSuccessMessage));
            return onboardingSuccessMessage.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
