package com.hellobooks.utils;

import io.github.cdimascio.dotenv.Dotenv;

public class ConfigUtil {
    private static final Dotenv dotenv = Dotenv.load();
    
    // Environment variables with defaults
    public static final String BASE_URL = dotenv.get("BASE_URL", "https://dev.hellobooks.ai");
    public static final String BROWSER = dotenv.get("BROWSER", "chrome").toLowerCase();
    public static final boolean HEADLESS = Boolean.parseBoolean(dotenv.get("HEADLESS", "false"));
    public static final int IMPLICIT_WAIT = Integer.parseInt(dotenv.get("IMPLICIT_WAIT", "10"));
    public static final int EXPLICIT_WAIT = Integer.parseInt(dotenv.get("EXPLICIT_WAIT", "10"));
    public static final int PAGE_LOAD_TIMEOUT = Integer.parseInt(dotenv.get("PAGE_LOAD_TIMEOUT", "30"));
    
    // Test data
    public static final String TEST_EMAIL_PREFIX = dotenv.get("TEST_EMAIL_PREFIX", "qa.automation");
    public static final String TEST_EMAIL_DOMAIN = dotenv.get("TEST_EMAIL_DOMAIN", "mailinator.com");
    public static final String TEST_PASSWORD = dotenv.get("TEST_PASSWORD", "Sample@123");
    
    // OTP handling
    public static final String OTP_MODE = dotenv.get("OTP_MODE", "mailinator"); // mailinator, manual, mock
    public static final String MANUAL_OTP = dotenv.get("MANUAL_OTP", "");
    
    // Reporting
    public static final String SCREENSHOT_PATH = dotenv.get("SCREENSHOT_PATH", "screenshots");
    public static final String REPORT_PATH = dotenv.get("REPORT_PATH", "target/allure-results");
    public static final boolean ENABLE_VIDEO_RECORDING = Boolean.parseBoolean(dotenv.get("ENABLE_VIDEO_RECORDING", "false"));
    
    // Retry configuration
    public static final int MAX_RETRY_ATTEMPTS = Integer.parseInt(dotenv.get("MAX_RETRY_ATTEMPTS", "3"));
    public static final int RETRY_DELAY = Integer.parseInt(dotenv.get("RETRY_DELAY", "1000"));
    
    // Browser options
    public static final boolean DISABLE_IMAGES = Boolean.parseBoolean(dotenv.get("DISABLE_IMAGES", "false"));
    public static final boolean DISABLE_JAVASCRIPT = Boolean.parseBoolean(dotenv.get("DISABLE_JAVASCRIPT", "false"));
    public static final String WINDOW_SIZE = dotenv.get("WINDOW_SIZE", "1920x1080");
    
    public static String getTestEmail() {
        return TEST_EMAIL_PREFIX + System.currentTimeMillis() + "@" + TEST_EMAIL_DOMAIN;
    }
    
    public static String getTestEmail(String suffix) {
        return TEST_EMAIL_PREFIX + suffix + "@" + TEST_EMAIL_DOMAIN;
    }
    
    public static void printConfiguration() {
        System.out.println("=== Test Configuration ===");
        System.out.println("Base URL: " + BASE_URL);
        System.out.println("Browser: " + BROWSER);
        System.out.println("Headless: " + HEADLESS);
        System.out.println("Implicit Wait: " + IMPLICIT_WAIT + "s");
        System.out.println("Explicit Wait: " + EXPLICIT_WAIT + "s");
        System.out.println("Page Load Timeout: " + PAGE_LOAD_TIMEOUT + "s");
        System.out.println("OTP Mode: " + OTP_MODE);
        System.out.println("Screenshot Path: " + SCREENSHOT_PATH);
        System.out.println("Report Path: " + REPORT_PATH);
        System.out.println("Max Retry Attempts: " + MAX_RETRY_ATTEMPTS);
        System.out.println("Window Size: " + WINDOW_SIZE);
        System.out.println("========================");
    }
}
