package com.hellobooks.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.interactions.Actions;
import java.time.Duration;
import java.util.List;

public abstract class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;
    protected JavascriptExecutor jsExecutor;
    
    // Common timeout values
    protected static final int DEFAULT_TIMEOUT = 10;
    protected static final int LONG_TIMEOUT = 20;
    protected static final int SHORT_TIMEOUT = 5;
    
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
        this.actions = new Actions(driver);
        this.jsExecutor = (JavascriptExecutor) driver;
        PageFactory.initElements(driver, this);
    }
    
    /**
     * Wait for element to be visible
     */
    protected void waitForElementToBeVisible(WebElement element) {
        wait.until(ExpectedConditions.visibilityOf(element));
    }
    
    /**
     * Wait for element to be clickable
     */
    protected void waitForElementToBeClickable(WebElement element) {
        wait.until(ExpectedConditions.elementToBeClickable(element));
    }
    
    /**
     * Wait for element to be present in DOM
     */
    protected void waitForElementToBePresent(By locator) {
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }
    
    /**
     * Wait for text to be present in element
     */
    protected void waitForTextToBePresentInElement(WebElement element, String text) {
        wait.until(ExpectedConditions.textToBePresentInElement(element, text));
    }
    
    /**
     * Wait for URL to contain specific text
     */
    protected void waitForUrlToContain(String urlFragment) {
        wait.until(ExpectedConditions.urlContains(urlFragment));
    }
    
    /**
     * Wait for URL to be specific URL
     */
    protected void waitForUrlToBe(String url) {
        wait.until(ExpectedConditions.urlToBe(url));
    }
    
    /**
     * Safe click with retry mechanism
     */
    protected void safeClick(WebElement element) {
        try {
            waitForElementToBeClickable(element);
            element.click();
        } catch (Exception e) {
            // Try JavaScript click as fallback
            jsExecutor.executeScript("arguments[0].click();", element);
        }
    }
    
    /**
     * Safe send keys with clear
     */
    protected void safeSendKeys(WebElement element, String text) {
        waitForElementToBeVisible(element);
        element.clear();
        element.sendKeys(text);
    }
    
    /**
     * Get text safely with timeout
     */
    protected String safeGetText(WebElement element) {
        try {
            waitForElementToBeVisible(element);
            return element.getText().trim();
        } catch (TimeoutException e) {
            return "";
        }
    }
    
    /**
     * Check if element is displayed
     */
    protected boolean isElementDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }
    
    /**
     * Check if element is enabled
     */
    protected boolean isElementEnabled(WebElement element) {
        try {
            return element.isEnabled();
        } catch (NoSuchElementException e) {
            return false;
        }
    }
    
    /**
     * Scroll to element
     */
    protected void scrollToElement(WebElement element) {
        jsExecutor.executeScript("arguments[0].scrollIntoView(true);", element);
    }
    
    /**
     * Wait for page to load completely
     */
    protected void waitForPageLoad() {
        wait.until(driver -> jsExecutor.executeScript("return document.readyState").equals("complete"));
    }
    
    /**
     * Get current page title
     */
    public String getPageTitle() {
        return driver.getTitle();
    }
    
    /**
     * Get current URL
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
    
    /**
     * Navigate to URL
     */
    public void navigateTo(String url) {
        driver.get(url);
        waitForPageLoad();
    }
    
    /**
     * Refresh page
     */
    public void refreshPage() {
        driver.navigate().refresh();
        waitForPageLoad();
    }
    
    /**
     * Get element attribute value
     */
    protected String getElementAttribute(WebElement element, String attributeName) {
        try {
            return element.getAttribute(attributeName);
        } catch (Exception e) {
            return "";
        }
    }
    
    /**
     * Wait for any of multiple elements to be visible
     */
    protected WebElement waitForAnyElementToBeVisible(By... locators) {
        for (By locator : locators) {
            try {
                WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(SHORT_TIMEOUT));
                return shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            } catch (TimeoutException e) {
                // Continue to next locator
            }
        }
        throw new TimeoutException("None of the expected elements were visible");
    }
    
    /**
     * Find element by multiple selectors
     */
    protected WebElement findElementByMultipleSelectors(String... selectors) {
        for (String selector : selectors) {
            try {
                return driver.findElement(By.cssSelector(selector));
            } catch (NoSuchElementException e) {
                // Continue to next selector
            }
        }
        throw new NoSuchElementException("Element not found with any of the provided selectors");
    }
    
    /**
     * Get all elements by multiple selectors
     */
    protected List<WebElement> findElementsByMultipleSelectors(String... selectors) {
        for (String selector : selectors) {
            try {
                List<WebElement> elements = driver.findElements(By.cssSelector(selector));
                if (!elements.isEmpty()) {
                    return elements;
                }
            } catch (Exception e) {
                // Continue to next selector
            }
        }
        return List.of(); // Return empty list
    }
}
