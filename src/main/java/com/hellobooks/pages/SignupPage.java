package com.hellobooks.pages;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class SignupPage {
    @FindBy(id = "terms")
    private WebElement termsCheckbox;
    public void acceptTerms() {
        wait.until(ExpectedConditions.elementToBeClickable(termsCheckbox));
        if (!termsCheckbox.isSelected()) {
            termsCheckbox.click();
        }
    }
    private WebDriver driver;
    private WebDriverWait wait;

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

    // Try multiple common error selectors
    private String[] errorSelectors = new String[] {
        ".error-message",
        ".MuiFormHelperText-root.Mui-error",
        ".invalid-feedback",
        ".text-red-600",
        ".text-danger",
        ".form-error",
        ".ant-form-item-explain-error",
        "[role='alert']",
        ".help-block",
        ".alert-danger"
    };

    public SignupPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }

    public void fillSignupForm(String firstName, String lastName, String email, String password, String confirmPassword) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterEmail(email);
        enterPassword(password);
        enterConfirmPassword(confirmPassword);
    }

    public void enterFirstName(String firstName) {
        wait.until(ExpectedConditions.visibilityOf(firstNameField));
        firstNameField.clear();
        firstNameField.sendKeys(firstName);
    }

    public void enterLastName(String lastName) {
        wait.until(ExpectedConditions.visibilityOf(lastNameField));
        lastNameField.clear();
        lastNameField.sendKeys(lastName);
    }

    public void enterEmail(String email) {
        wait.until(ExpectedConditions.visibilityOf(emailField));
        emailField.clear();
        emailField.sendKeys(email);
    }

    public void enterPassword(String password) {
        wait.until(ExpectedConditions.visibilityOf(passwordField));
        passwordField.clear();
        passwordField.sendKeys(password);
    }

    public void enterConfirmPassword(String confirmPassword) {
        wait.until(ExpectedConditions.visibilityOf(confirmPasswordField));
        confirmPasswordField.clear();
        confirmPasswordField.sendKeys(confirmPassword);
    }

    public void clickSignup() {
        wait.until(ExpectedConditions.elementToBeClickable(signupButton));
        signupButton.click();
    }

    public String getErrorMessage() {
        for (String selector : errorSelectors) {
            try {
                WebElement el = driver.findElement(org.openqa.selenium.By.cssSelector(selector));
                if (el.isDisplayed() && !el.getText().trim().isEmpty()) {
                    return el.getText().trim();
                }
            } catch (Exception ignored) {}
        }
        return "";
    }
}
