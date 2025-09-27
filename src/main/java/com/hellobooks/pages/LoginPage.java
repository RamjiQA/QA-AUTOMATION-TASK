package com.hellobooks.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.By;
import java.util.List;

public class LoginPage extends BasePage {

    @FindBy(id = "input_your_working_email")
    private WebElement emailField;

    @FindBy(id = "input_password")
    private WebElement passwordField;

    @FindBy(xpath = "//button[contains(@class,'hover:bg-blue-700 active:bg-blue-800 text-white border box-border border-blue-600 hover:border-blue-700 active:border-blue-800 disabled:opacity-50')]")
    private WebElement loginButton;

    @FindBy(css = ".error-message")
    private WebElement errorMessage;
    
    @FindBy(css = "input[type='checkbox'][name*='remember']")
    private WebElement rememberMeCheckbox;
    
    @FindBy(css = "a[href*='forgot']")
    private WebElement forgotPasswordLink;
    
    @FindBy(css = "a[href*='register']")
    private WebElement signupLink;

    // Multiple error message selectors for better coverage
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

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void enterEmail(String email) {
        safeSendKeys(emailField, email);
    }

    public void enterPassword(String password) {
        safeSendKeys(passwordField, password);
    }

    public void clickLogin() {
        safeClick(loginButton);
    }
    
    public void checkRememberMe() {
        if (isElementDisplayed(rememberMeCheckbox)) {
            if (!rememberMeCheckbox.isSelected()) {
                safeClick(rememberMeCheckbox);
            }
        }
    }
    
    public void uncheckRememberMe() {
        if (isElementDisplayed(rememberMeCheckbox)) {
            if (rememberMeCheckbox.isSelected()) {
                safeClick(rememberMeCheckbox);
            }
        }
    }
    
    public boolean isRememberMeChecked() {
        return isElementDisplayed(rememberMeCheckbox) && rememberMeCheckbox.isSelected();
    }
    
    public void clickForgotPassword() {
        if (isElementDisplayed(forgotPasswordLink)) {
            safeClick(forgotPasswordLink);
        }
    }
    
    public void clickSignupLink() {
        if (isElementDisplayed(signupLink)) {
            safeClick(signupLink);
        }
    }
    
    public boolean isForgotPasswordLinkPresent() {
        return isElementDisplayed(forgotPasswordLink);
    }
    
    public boolean isSignupLinkPresent() {
        return isElementDisplayed(signupLink);
    }

    public String getErrorMessage() {
        // Try to find error message using multiple selectors
        for (String selector : errorSelectors) {
            try {
                WebElement errorElement = driver.findElement(By.cssSelector(selector));
                if (isElementDisplayed(errorElement) && !errorElement.getText().trim().isEmpty()) {
                    return errorElement.getText().trim();
                }
            } catch (Exception e) {
                // Continue to next selector
            }
        }
        return "";
    }
    
    public boolean isErrorMessageDisplayed() {
        return !getErrorMessage().isEmpty();
    }
    
    public String getEmailFieldValue() {
        return getElementAttribute(emailField, "value");
    }
    
    public String getPasswordFieldType() {
        return getElementAttribute(passwordField, "type");
    }
    
    public boolean isPasswordFieldMasked() {
        return "password".equals(getPasswordFieldType());
    }
    
    public boolean isLoginButtonEnabled() {
        return isElementEnabled(loginButton);
    }
    
    public void clearEmailField() {
        waitForElementToBeVisible(emailField);
        emailField.clear();
    }
    
    public void clearPasswordField() {
        waitForElementToBeVisible(passwordField);
        passwordField.clear();
    }
    
    public void clearAllFields() {
        clearEmailField();
        clearPasswordField();
    }
}
