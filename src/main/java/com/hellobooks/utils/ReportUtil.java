package com.hellobooks.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.OutputType;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportUtil {
    private static final String SCREENSHOT_DIR = "screenshots";
    private static final String REPORT_DIR = "target/allure-results";
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    
    public static void takeScreenshot(WebDriver driver, String testName) {
        try {
            createDirectories();
            
            String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
            String fileName = String.format("%s_%s.png", testName, timestamp);
            
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path destination = Paths.get(SCREENSHOT_DIR, fileName);
            Files.copy(screenshot.toPath(), destination);
            
            System.out.println("Screenshot saved: " + destination.toAbsolutePath());
            
        } catch (IOException e) {
            System.err.println("Failed to save screenshot: " + e.getMessage());
        }
    }
    
    private static void createDirectories() throws IOException {
        Files.createDirectories(Paths.get(SCREENSHOT_DIR));
        Files.createDirectories(Paths.get(REPORT_DIR));
    }
    
    public static void logTestFailure(String testName, String className, long duration, Throwable throwable) {
        System.out.println("=== TEST FAILED ===");
        System.out.println("Test: " + testName);
        System.out.println("Class: " + className);
        System.out.println("Duration: " + duration + "ms");
        
        if (throwable != null) {
            System.out.println("Error: " + throwable.getMessage());
            System.out.println("Stack Trace:");
            throwable.printStackTrace();
        }
        System.out.println("==================");
    }
    
    public static void logTestSuccess(String testName, String className, long duration) {
        System.out.println("=== TEST PASSED ===");
        System.out.println("Test: " + testName);
        System.out.println("Class: " + className);
        System.out.println("Duration: " + duration + "ms");
        System.out.println("==================");
    }
    
    public static void logTestSkipped(String testName, String className, String reason) {
        System.out.println("=== TEST SKIPPED ===");
        System.out.println("Test: " + testName);
        System.out.println("Class: " + className);
        System.out.println("Reason: " + (reason != null ? reason : "Unknown"));
        System.out.println("===================");
    }
    
    public static void generateTestSummary(int total, int passed, int failed, int skipped) {
        System.out.println("\n=== TEST EXECUTION SUMMARY ===");
        System.out.println("Total Tests: " + total);
        System.out.println("Passed: " + passed);
        System.out.println("Failed: " + failed);
        System.out.println("Skipped: " + skipped);
        System.out.println("Success Rate: " + String.format("%.2f%%", (double) passed / total * 100));
        System.out.println("=============================\n");
    }
    
    public static void logDefect(String defectId, String title, String severity, String steps, String actual, String expected) {
        System.out.println("\n=== DEFECT LOGGED ===");
        System.out.println("Defect ID: " + defectId);
        System.out.println("Title: " + title);
        System.out.println("Severity: " + severity);
        System.out.println("Steps to Reproduce: " + steps);
        System.out.println("Actual Result: " + actual);
        System.out.println("Expected Result: " + expected);
        System.out.println("====================\n");
    }
}