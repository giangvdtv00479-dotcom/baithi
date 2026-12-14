package com.demo.selenium.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ScreenshotUtil {

    private static final Path SCREENSHOT_DIR = Path.of("target", "reports", "screenshots");
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtil() {
    }

    /**
     * Chụp ảnh màn hình vào target/reports/screenshots/ và trả về đường dẫn tương đối
     * tính từ target/reports/ để nhúng vào ExtentReport.
     */
    public static String capture(WebDriver driver, String testName, String status) {
        if (driver == null || !(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            String safeName = testName.replaceAll("[^a-zA-Z0-9_-]", "_");
            if (safeName.length() > 60) {
                safeName = safeName.substring(0, 60);
            }
            String fileName = safeName + "_" + status + "_" + LocalDateTime.now().format(FORMATTER) + ".png";
            Path destination = SCREENSHOT_DIR.resolve(fileName);
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Files.copy(src.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
            return "screenshots/" + fileName;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
