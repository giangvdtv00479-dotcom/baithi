package com.demo.selenium.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import java.io.File;

public final class ExtentReportManager {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getExtent() {
        if (extent == null) {
            File dir = new File("target/reports");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("target/reports/selenium-extent-report.html");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Cinema Ticket Mini - Selenium POM Report");
            spark.config().setReportName("Selenium WebDriver E2E Test Report (POM + Screenshots)");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Cinema Ticket Mini (SOF309)");
            extent.setSystemInfo("Framework", "Selenium 4.27.0 + JUnit 5 + POM");
            extent.setSystemInfo("Headless", System.getProperty("headless", "true"));
            extent.setSystemInfo("Base URL", ServerManager.getBaseUrl());
            Runtime.getRuntime().addShutdownHook(new Thread(ExtentReportManager::flush));
        }
        return extent;
    }

    public static ExtentTest startTest(String name, String category) {
        ExtentTest test = getExtent().createTest(name);
        if (category != null && !category.isBlank()) {
            test.assignCategory(category);
        }
        CURRENT_TEST.set(test);
        return test;
    }

    public static ExtentTest getCurrentTest() {
        return CURRENT_TEST.get();
    }

    public static void clearCurrentTest() {
        CURRENT_TEST.remove();
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
