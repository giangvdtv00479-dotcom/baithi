package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.util.concurrent.ConcurrentHashMap;

public class ExtentTestNGListener implements ITestListener {

    private static ExtentReports extent;
    private static final ConcurrentHashMap<String, ExtentTest> TEST_MAP = new ConcurrentHashMap<>();

    private static synchronized ExtentReports getExtent() {
        if (extent == null) {
            File reportDir = new File("target/reports");
            if (!reportDir.exists()) {
                reportDir.mkdirs();
            }
            ExtentSparkReporter spark = new ExtentSparkReporter("target/reports/testng-extent-report.html");
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("Cinema Ticket Mini - TestNG Report");
            spark.config().setReportName("TestNG + Mockito Servlet Test Report");
            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "Cinema Ticket Mini (SOF309)");
            extent.setSystemInfo("Framework", "TestNG 7.10.2 + Mockito 5.14.2");
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        }
        return extent;
    }

    private String key(ITestResult result) {
        return result.getTestClass().getName() + "#" + result.getMethod().getMethodName();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String desc = result.getMethod().getDescription();
        String name = (desc != null && !desc.isEmpty()) ? desc : result.getMethod().getMethodName();
        ExtentTest test = getExtent().createTest(name);
        for (String group : result.getMethod().getGroups()) {
            test.assignCategory(group);
        }
        TEST_MAP.put(key(result), test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTest test = TEST_MAP.get(key(result));
        if (test != null) {
            test.log(Status.PASS, "Test passed");
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = TEST_MAP.get(key(result));
        if (test != null) {
            test.log(Status.FAIL, result.getThrowable());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = TEST_MAP.get(key(result));
        if (test != null) {
            test.log(Status.SKIP, result.getThrowable());
        }
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
