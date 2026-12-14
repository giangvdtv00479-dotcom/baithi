package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ShowsPage;
import com.demo.selenium.utils.DriverFactory;
import com.demo.selenium.utils.ExtentReportManager;
import com.demo.selenium.utils.ScreenshotUtil;
import com.demo.selenium.utils.ServerManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.WebDriver;

import java.util.Optional;

public abstract class BaseSeleniumTest {

    protected WebDriver driver;
    protected String baseUrl;

    @RegisterExtension
    final AfterTestExecutionCallback reportAndScreenshotExtension = new AfterTestExecutionCallback() {
        @Override
        public void afterTestExecution(ExtensionContext context) {
            ExtentTest extentTest = ExtentReportManager.getCurrentTest();
            Optional<Throwable> failure = context.getExecutionException();
            String statusLabel = failure.isPresent() ? "FAIL" : "PASS";
            String screenshotPath = ScreenshotUtil.capture(driver, context.getDisplayName(), statusLabel);

            if (extentTest != null) {
                if (failure.isPresent()) {
                    if (screenshotPath != null) {
                        extentTest.fail(failure.get(),
                                MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                    } else {
                        extentTest.fail(failure.get());
                    }
                } else {
                    if (screenshotPath != null) {
                        extentTest.pass("Test passed",
                                MediaEntityBuilder.createScreenCaptureFromPath(screenshotPath).build());
                    } else {
                        extentTest.log(Status.PASS, "Test passed");
                    }
                }
            }
            ExtentReportManager.flush();
        }
    };

    @BeforeAll
    static void initSuite() {
        ServerManager.ensureStarted();
        ExtentReportManager.getExtent();
    }

    @AfterAll
    static void flushReport() {
        ExtentReportManager.flush();
    }

    @BeforeEach
    void setUpBrowser(TestInfo testInfo) {
        baseUrl = ServerManager.getBaseUrl();
        driver = DriverFactory.createDriver();
        String category = getClass().getSimpleName();
        ExtentReportManager.startTest(testInfo.getDisplayName(), category);
    }

    @AfterEach
    void tearDownBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
        ExtentReportManager.clearCurrentTest();
    }

    protected ShowsPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin123");
        return new ShowsPage(driver);
    }
}
