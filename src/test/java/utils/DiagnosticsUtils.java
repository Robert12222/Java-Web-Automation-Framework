package utils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.function.Supplier;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import org.testng.ITestResult;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DiagnosticsUtils {

    private static final Logger logger =
            LoggerFactory.getLogger(DiagnosticsUtils.class);

    private static final Path DIAGNOSTICS_DIRECTORY =
            Path.of("target", "diagnostics");

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern(
                    "yyyy-MM-dd_HH-mm-ss-SSS"
            );

    private DiagnosticsUtils() {
    }

    public static void captureDiagnostics(
            WebDriver driver,
            String testName,
            ITestResult result
    ) {

        String browser = BrowserConfig.getBrowser(result);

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

        String filePrefix =
                safeTestName + "_"
                + safeBrowser + "_"
                + timestamp + "_"
                + uniqueId;

        try {

            Files.createDirectories(DIAGNOSTICS_DIRECTORY);

        } catch (Exception e) {

            logger.error(
                    "Failed to create diagnostics directory", e
            );

            return;
        }

        capturePageSource(driver, filePrefix, result);

        captureSessionDiagnostics(
                driver,
                testName,
                filePrefix,
                result
        );
    }

    private static void capturePageSource(
            WebDriver driver,
            String filePrefix,
            ITestResult result
    ) {

        if (driver == null) {

            logger.warn(
                    "Page source unavailable: No active browser"
            );

            return;
        }

        try {

            Path pageSourcePath =
                    DIAGNOSTICS_DIRECTORY.resolve(
                            filePrefix + "_page-source.html"
                    );

            Files.writeString(
                    pageSourcePath,
                    driver.getPageSource(),
                    StandardCharsets.UTF_8
            );

            result.setAttribute(
                    "pageSourcePath",
                    pageSourcePath.toAbsolutePath().toString()
            );

            logger.info(
                    "Page source saved: {}",
                    pageSourcePath.toAbsolutePath()
            );

        } catch (Exception e) {

            logger.error("Failed to capture page source", e);
        }
    }

    private static void captureSessionDiagnostics(
            WebDriver driver,
            String testName,
            String filePrefix,
            ITestResult result
    ) {

        try {

            Path diagnosticsPath =
                    DIAGNOSTICS_DIRECTORY.resolve(
                            filePrefix + "_diagnostics.txt"
                    );

            StringBuilder details = new StringBuilder();

            details.append(
                    "========================================\n"
            );

            details.append(
                    "TEST FAILURE DIAGNOSTICS\n"
            );

            details.append(
                    "========================================\n\n"
            );

            details.append("Test name: ")
                    .append(testName)
                    .append("\n");

            details.append("Test class: ")
                    .append(result.getTestClass().getName())
                    .append("\n");

            details.append("Timestamp: ")
                    .append(LocalDateTime.now())
                    .append("\n");

            details.append("Duration: ")
                    .append(
                            result.getEndMillis()
                            - result.getStartMillis()
                    )
                    .append(" ms\n");

            details.append("Requested browser: ")
                    .append(
                            BrowserConfig.getBrowser(result)
                    )
                    .append("\n");

            details.append("Headless mode: ")
                    .append(
                            System.getProperty("headless", "false")
                    )
                    .append("\n");

            details.append("Operating system: ")
                    .append(System.getProperty("os.name"))
                    .append("\n");

            details.append("Java version: ")
                    .append(System.getProperty("java.version"))
                    .append("\n");

            details.append("Thread: ")
                    .append(Thread.currentThread().getName())
                    .append("\n");

            details.append("\n--- Browser Session ---\n\n");

            if (driver != null) {

                details.append("Current URL: ")
                        .append(safeRead(driver::getCurrentUrl))
                        .append("\n");

                details.append("Page title: ")
                        .append(safeRead(driver::getTitle))
                        .append("\n");

                if (driver instanceof RemoteWebDriver remoteDriver) {

                    details.append("Session ID: ")
                            .append(safeRead(
                                    () -> remoteDriver.getSessionId()
                            ))
                            .append("\n");

                    Capabilities capabilities =
                            remoteDriver.getCapabilities();

                    details.append("Browser name: ")
                            .append(safeRead(
                                    capabilities::getBrowserName
                            ))
                            .append("\n");

                    details.append("Browser version: ")
                            .append(safeRead(
                                    capabilities::getBrowserVersion
                            ))
                            .append("\n");

                    details.append("Platform: ")
                            .append(safeRead(
                                    capabilities::getPlatformName
                            ))
                            .append("\n");
                }

            } else {

                details.append(
                        "No active browser session available.\n"
                );
            }

            details.append("\n--- Failure Information ---\n\n");

            Throwable failure = result.getThrowable();

            if (failure != null) {

                details.append("Exception type: ")
                        .append(failure.getClass().getName())
                        .append("\n");

                details.append("Failure message: ")
                        .append(failure.getMessage())
                        .append("\n");

                StringWriter stackTrace = new StringWriter();

                failure.printStackTrace(
                        new PrintWriter(stackTrace)
                );

                details.append("\n--- Stack Trace ---\n\n")
                        .append(stackTrace);

            } else {

                details.append(
                        "No exception information available.\n"
                );
            }

            details.append("\n--- Failure Evidence ---\n\n");

            details.append("Screenshot: ")
                    .append(result.getAttribute("screenshotPath"))
                    .append("\n");

            details.append("Page source: ")
                    .append(result.getAttribute("pageSourcePath"))
                    .append("\n");

            Files.writeString(
                    diagnosticsPath,
                    details.toString(),
                    StandardCharsets.UTF_8
            );

            result.setAttribute(
                    "diagnosticsPath",
                    diagnosticsPath.toAbsolutePath().toString()
            );

            logger.info(
                    "Session diagnostics saved: {}",
                    diagnosticsPath.toAbsolutePath()
            );

        } catch (Exception e) {

            logger.error(
                    "Failed to capture session diagnostics", e
            );
        }
    }

    private static String safeRead(Supplier<?> supplier) {

        try {

            return String.valueOf(supplier.get());

        } catch (Exception e) {

            return "Unavailable: "
                    + e.getClass().getSimpleName();
        }
    }
}