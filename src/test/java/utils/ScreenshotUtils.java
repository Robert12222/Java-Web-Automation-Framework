package utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.OutputType;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ScreenshotUtils {

    private static final Logger logger =
            LoggerFactory.getLogger(ScreenshotUtils.class);

    private static final Path SCREENSHOT_DIRECTORY =
            Path.of("target", "screenshots");

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS");

    private ScreenshotUtils() {
    }

    public static Path captureScreenshot(
            WebDriver driver,
            String testName, String browser
    ) {

        if (!(driver instanceof TakesScreenshot)) {

            logger.warn(
                    "Screenshot unavailable: No supported browser session"
            );

            return null;
        }

        try {

            Files.createDirectories(SCREENSHOT_DIRECTORY);

            

            String timestamp =
                    LocalDateTime.now().format(FORMATTER);

            String safeTestName = testName.replaceAll(
                    "[^a-zA-Z0-9_-]", "_"
            );

            String safeBrowser = browser.replaceAll(
                    "[^a-zA-Z0-9_-]", "_"
            );

            String uniqueId = UUID.randomUUID()
                    .toString()
                    .substring(0, 8);

            String fileName =
                    safeTestName + "_"
                    + safeBrowser + "_"
                    + timestamp + "_"
                    + uniqueId + ".png";

            Path screenshotPath =
                    SCREENSHOT_DIRECTORY.resolve(fileName);

            byte[] screenshot =
                    ((TakesScreenshot) driver)
                            .getScreenshotAs(OutputType.BYTES);

            Files.write(screenshotPath, screenshot);

            logger.info(
                    "Screenshot saved: {}",
                    screenshotPath.toAbsolutePath()
            );

            return screenshotPath.toAbsolutePath();

        } catch (Exception e) {

            logger.error("Failed to capture screenshot", e);

            return null;
        }
    }
}