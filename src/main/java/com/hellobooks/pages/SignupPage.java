package com.hellobooks.pages;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.By;
import java.util.List;

public class SignupPage extends BasePage {
    @FindBy(id = "terms")
    private WebElement termsCheckbox;

    @FindBy(id = "input_first_name")
    private WebElement firstNameField;

    @FindBy(id = "input_last_name")
    private WebElement lastNameField;

    @FindBy(id = "input_your_working_email")
    private WebElement emailField;

    @FindBy(id = "input_password")
    private WebElement passwordField;

    @FindBy(id = "input_confirm_password")
    private WebElement confirmPasswordField;

    @FindBy(xpath = "//button[@type='submit']")
    private WebElement signupButton;
    
    @FindBy(css = "a[href*='login']")
    private WebElement loginLink;
    
    @FindBy(css = "input[type='tel'], input[autocomplete*='otp'], input[name*='otp']")
    private WebElement otpField;
    
    @FindBy(css = "button[type='submit'], button.verify-otp, button:contains('Verify'), button:contains('Continue')")
    private WebElement verifyButton;

    // Try multiple common error selectors
    private final String[] errorSelectors = {
        ".error-message",
        ".MuiFormHelperText-root.Mui-error",
        ".invalid-feedback",
        ".text-red-600",
        ".text-danger",
        ".form-error",
        ".ant-form-item-explain-error",
        "[role='alert']",
        ".help-block",
        ".alert-danger",
        ".error"
    };
    
    // OTP field selectors
    private final String[] otpSelectors = {
        "input[type='tel']",
        "input[autocomplete*='otp']",
        "input[name*='otp']",
        "#otp",
        ".otp-input",
        "input[placeholder*='OTP']",
        "input[placeholder*='code']"
    };
    
    // Verify button selectors
    private final String[] verifyButtonSelectors = {
        "button[type='submit']",
        "button.verify-otp",
        "button:contains('Verify')",
        "button:contains('Continue')",
        "button:contains('Submit')",
        ".verify-btn",
        ".submit-btn"
    };

    public SignupPage(WebDriver driver) {
        super(driver);
    }

    public void acceptTerms() {
        if (isElementDisplayed(termsCheckbox)) {
            if (!termsCheckbox.isSelected()) {
                safeClick(termsCheckbox);
            }
        }
    }
    
    public void uncheckTerms() {
        if (isElementDisplayed(termsCheckbox)) {
            if (termsCheckbox.isSelected()) {
                safeClick(termsCheckbox);
            }
        }
    }
    
    public boolean isTermsChecked() {
        return isElementDisplayed(termsCheckbox) && termsCheckbox.isSelected();
    }

    public void fillSignupForm(String firstName, String lastName, String email, String password, String confirmPassword) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterEmail(email);
        enterPassword(password);
        enterConfirmPassword(confirmPassword);
    }

    public void enterFirstName(String firstName) {
        safeSendKeys(firstNameField, firstName);
    }

    public void enterLastName(String lastName) {
        safeSendKeys(lastNameField, lastName);
    }

    public void enterEmail(String email) {
        safeSendKeys(emailField, email);
    }

    public void enterPassword(String password) {
        safeSendKeys(passwordField, password);
    }

    public void enterConfirmPassword(String confirmPassword) {
        safeSendKeys(confirmPasswordField, confirmPassword);
    }

    public void clickSignup() {
        safeClick(signupButton);
    }
    
    public void clickLoginLink() {
        if (isElementDisplayed(loginLink)) {
            safeClick(loginLink);
        }
    }
    
    public boolean isLoginLinkPresent() {
        return isElementDisplayed(loginLink);
    }
    
    public void enterOTP(String otp) {
        WebElement otpElement = findElementByMultipleSelectors(otpSelectors);
        if (otpElement != null) {
            safeSendKeys(otpElement, otp);
        } else {
            throw new RuntimeException("OTP field not found");
        }
    }
    
    public void clickVerifyOTP() {
        WebElement verifyElement = findElementByMultipleSelectors(verifyButtonSelectors);
        if (verifyElement != null) {
            safeClick(verifyElement);
        } else {
            System.out.println("[WARN] Verify button not found, trying default button");
            safeClick(verifyButton);
        }
    }
    
    public boolean isOTPFieldVisible() {
        try {
            WebElement otpElement = findElementByMultipleSelectors(otpSelectors);
            return otpElement != null && isElementDisplayed(otpElement);
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean isVerifyButtonVisible() {
        try {
            WebElement verifyElement = findElementByMultipleSelectors(verifyButtonSelectors);
            return verifyElement != null && isElementDisplayed(verifyElement);
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessage() {
        for (String selector : errorSelectors) {
            try {
                WebElement el = driver.findElement(By.cssSelector(selector));
                if (isElementDisplayed(el) && !el.getText().trim().isEmpty()) {
                    return el.getText().trim();
                }
            } catch (Exception ignored) {}
        }
        return "";
    }
    
    public boolean isErrorMessageDisplayed() {
        return !getErrorMessage().isEmpty();
    }
    
    public String getFirstNameFieldValue() {
        return getElementAttribute(firstNameField, "value");
    }
    
    public String getLastNameFieldValue() {
        return getElementAttribute(lastNameField, "value");
    }
    
    public String getEmailFieldValue() {
        return getElementAttribute(emailField, "value");
    }
    
    public String getPasswordFieldType() {
        return getElementAttribute(passwordField, "type");
    }
    
    public String getConfirmPasswordFieldType() {
        return getElementAttribute(confirmPasswordField, "type");
    }
    
    public boolean isPasswordFieldMasked() {
        return "password".equals(getPasswordFieldType());
    }
    
    public boolean isConfirmPasswordFieldMasked() {
        return "password".equals(getConfirmPasswordFieldType());
    }
    
    public boolean isSignupButtonEnabled() {
        return isElementEnabled(signupButton);
    }
    
    public void clearAllFields() {
        clearFirstName();
        clearLastName();
        clearEmail();
        clearPassword();
        clearConfirmPassword();
    }
    
    public void clearFirstName() {
        waitForElementToBeVisible(firstNameField);
        firstNameField.clear();
    }
    
    public void clearLastName() {
        waitForElementToBeVisible(lastNameField);
        lastNameField.clear();
    }
    
    public void clearEmail() {
        waitForElementToBeVisible(emailField);
        emailField.clear();
    }
    
    public void clearPassword() {
        waitForElementToBeVisible(passwordField);
        passwordField.clear();
    }
    
    public void clearConfirmPassword() {
        waitForElementToBeVisible(confirmPasswordField);
        confirmPasswordField.clear();
    }
}
