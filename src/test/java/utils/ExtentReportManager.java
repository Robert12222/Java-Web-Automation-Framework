package utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ExtentReportManager {

    private static final Logger logger =
            LoggerFactory.getLogger(ExtentReportManager.class);

    private static final Path REPORT_DIRECTORY =
            Path.of("target", "reports");

    private static final Path REPORT_PATH =
            REPORT_DIRECTORY.resolve("ExtentReport.html");

    private static ExtentReports extentReports;

    private static final ThreadLocal<ExtentTest> currentTest =
            new ThreadLocal<>();

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getInstance() {

        if (extentReports == null) {

            try {

                Files.createDirectories(REPORT_DIRECTORY);

            } catch (IOException e) {

                throw new IllegalStateException(
                        "Unable to create report directory", e
                );
            }

            logger.info("Initialising ExtentReports");

            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(
                            REPORT_PATH.toString()
                    );

            sparkReporter.config().setDocumentTitle(
                    "Java Web Automation Report"
            );

            sparkReporter.config().setReportName(
                    "SauceDemo Automation Test Results"
            );

            sparkReporter.config().setTheme(Theme.STANDARD);

            extentReports = new ExtentReports();

            extentReports.attachReporter(sparkReporter);

            extentReports.setSystemInfo(
                    "Application", "SauceDemo"
            );

            extentReports.setSystemInfo(
                    "Framework", "Java Selenium TestNG"
            );

            extentReports.setSystemInfo(
                    "Browser",
                    "See individual test browser tags"
            );

            extentReports.setSystemInfo(
                    "Headless",
                    System.getProperty("headless", "false")
            );

            extentReports.setSystemInfo(
                    "Operating System",
                    System.getProperty("os.name")
            );

            extentReports.setSystemInfo(
                    "Java Version",
                    System.getProperty("java.version")
            );

            logger.info(
                    "ExtentReports initialised successfully"
            );
        }

        return extentReports;
    }

    public static ExtentTest createTest(
            String testName,
            String description
    ) {

        ExtentTest test = getInstance().createTest(
                testName,
                description
        );

        currentTest.set(test);

        return test;
    }

    public static ExtentTest getTest() {

        return currentTest.get();
    }

    public static void removeTest() {

        currentTest.remove();
    }

    public static Path getReportPath() {

        return REPORT_PATH.toAbsolutePath();
    }

    public static synchronized void flushReport() {

        if (extentReports != null) {

            extentReports.flush();

            logger.info(
                    "Extent report generated: {}",
                    getReportPath()
            );
        }
    }
}
