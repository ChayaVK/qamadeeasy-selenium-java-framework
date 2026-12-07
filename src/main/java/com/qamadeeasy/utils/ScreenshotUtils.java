package com.qamadeeasy.utils;

import com.qamadeeasy.constants.FrameworkConstants;
import com.qamadeeasy.driver.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Screenshots of the current thread's browser, as bytes, Base64 text or a file. */
public final class ScreenshotUtils {

    private ScreenshotUtils() {
    }

    public static byte[] asBytes() {
        return ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
    }

    public static String asBase64() {
        return ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BASE64);
    }

    public static Path saveToFile(String testName) {
        try {
            Files.createDirectories(FrameworkConstants.SCREENSHOTS_FOLDER);
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
            Path file = FrameworkConstants.SCREENSHOTS_FOLDER.resolve(testName + "_" + stamp + ".png");
            return Files.write(file, asBytes());
        } catch (IOException e) {
            return null;
        }
    }
}
