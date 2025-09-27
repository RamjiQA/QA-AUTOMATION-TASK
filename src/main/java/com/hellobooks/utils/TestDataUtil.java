package com.hellobooks.utils;

import java.time.Instant;
import java.util.Random;

public class TestDataUtil {
    private static final Random random = new Random();
    
    // Valid test data
    public static class ValidData {
        public static final String FIRST_NAME = "QA";
        public static final String LAST_NAME = "Automation";
        public static final String PASSWORD = "Sample@123";
        public static final String ORGANIZATION_NAME = "Test Organization";
        public static final String MOBILE_NUMBER = "9876543210";
        public static final String ADDRESS_LINE1 = "123 Test Street";
        public static final String COUNTRY = "India";
        public static final String STATE = "Maharashtra";
        public static final String CITY = "Mumbai";
        public static final String ZIP_CODE = "400001";
    }
    
    // Invalid test data for negative testing
    public static class InvalidData {
        public static final String INVALID_EMAIL_NO_AT = "testexample.com";
        public static final String INVALID_EMAIL_NO_DOMAIN = "test@";
        public static final String INVALID_EMAIL_NO_TLD = "test@example";
        public static final String WEAK_PASSWORD = "abc123";
        public static final String SHORT_PASSWORD = "Abc1";
        public static final String PASSWORD_NO_SPECIAL = "Password123";
        public static final String PASSWORD_NO_UPPERCASE = "password123!";
        public static final String PASSWORD_NO_LOWERCASE = "PASSWORD123!";
        public static final String PASSWORD_NO_NUMBER = "Password!";
        public static final String INVALID_MOBILE = "123";
        public static final String INVALID_MOBILE_LONG = "123456789012345";
    }
    
    // XSS payloads for security testing
    public static class XSSPayloads {
        public static final String SCRIPT_TAG = "<script>alert('XSS')</script>";
        public static final String IMG_TAG = "<img src=x onerror=alert('XSS')>";
        public static final String ONCLICK = "javascript:alert('XSS')";
        public static final String IFRAME = "<iframe src='javascript:alert(\"XSS\")'></iframe>";
        public static final String SVG = "<svg onload=alert('XSS')>";
    }
    
    // SQL injection payloads
    public static class SQLInjectionPayloads {
        public static final String BASIC = "'; DROP TABLE users; --";
        public static final String UNION = "' UNION SELECT * FROM users --";
        public static final String OR_1_1 = "' OR '1'='1";
        public static final String OR_1_1_LIMIT = "' OR '1'='1' LIMIT 1 --";
    }
    
    // Generate unique email
    public static String generateUniqueEmail() {
        return "qa.automation" + Instant.now().getEpochSecond() + "@mailinator.com";
    }
    
    // Generate unique email with custom prefix
    public static String generateUniqueEmail(String prefix) {
        return prefix + Instant.now().getEpochSecond() + "@mailinator.com";
    }
    
    // Generate random string of specified length
    public static String generateRandomString(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }
    
    // Generate random number of specified length
    public static String generateRandomNumber(int length) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
    
    // Generate random mobile number
    public static String generateRandomMobile() {
        return "9" + generateRandomNumber(9);
    }
    
    // Generate long string for length validation
    public static String generateLongString(int length) {
        return "A".repeat(length);
    }
    
    // Generate test data for signup
    public static SignupTestData generateSignupTestData() {
        return new SignupTestData(
            ValidData.FIRST_NAME,
            ValidData.LAST_NAME,
            generateUniqueEmail(),
            ValidData.PASSWORD,
            ValidData.PASSWORD
        );
    }
    
    // Generate test data for login
    public static LoginTestData generateLoginTestData() {
        return new LoginTestData(
            "samplemail178@gmail.com", // Use existing test account
            ValidData.PASSWORD
        );
    }
    
    // Generate test data for onboarding
    public static OnboardingTestData generateOnboardingTestData() {
        return new OnboardingTestData(
            ValidData.ORGANIZATION_NAME,
            generateRandomMobile(),
            ValidData.ADDRESS_LINE1,
            ValidData.COUNTRY,
            ValidData.STATE,
            ValidData.CITY,
            ValidData.ZIP_CODE
        );
    }
    
    // Test data classes
    public static class SignupTestData {
        public final String firstName;
        public final String lastName;
        public final String email;
        public final String password;
        public final String confirmPassword;
        
        public SignupTestData(String firstName, String lastName, String email, String password, String confirmPassword) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.email = email;
            this.password = password;
            this.confirmPassword = confirmPassword;
        }
    }
    
    public static class LoginTestData {
        public final String email;
        public final String password;
        
        public LoginTestData(String email, String password) {
            this.email = email;
            this.password = password;
        }
    }
    
    public static class OnboardingTestData {
        public final String organizationName;
        public final String mobileNumber;
        public final String addressLine1;
        public final String country;
        public final String state;
        public final String city;
        public final String zipCode;
        
        public OnboardingTestData(String organizationName, String mobileNumber, String addressLine1, 
                                String country, String state, String city, String zipCode) {
            this.organizationName = organizationName;
            this.mobileNumber = mobileNumber;
            this.addressLine1 = addressLine1;
            this.country = country;
            this.state = state;
            this.city = city;
            this.zipCode = zipCode;
        }
    }
}
