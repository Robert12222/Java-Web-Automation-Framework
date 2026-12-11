
package listeners;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.IExecutionListener;
import org.testng.Reporter;

import org.openqa.selenium.WebDriver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;

import tests.BaseTest;
import utils.BrowserConfig;
import utils.ScreenshotUtils;
import utils.DiagnosticsUtils;
import utils.ExtentReportManager;

public class TestListener implements
        ITestListener, IExecutionListener {

    private static final Logger logger =
            LoggerFactory.getLogger(TestListener.class);

    private static final String REPORT_TEST_ATTRIBUTE =
            "extentTest";

    private String getTestName(ITestResult result) {

        Object[] parameters = result.getParameters();

        if ("testInvalidLogin".equals(result.getName())
                && parameters.length > 0
                && parameters[0] instanceof String) {

            return result.getName() + " - " + parameters[0];
        }

        return result.getName();
    }

    private long getDuration(ITestResult result) {

        return result.getEndMillis()
                - result.getStartMillis();
    }

    private ExtentTest createReportTest(ITestResult result) {

        ExtentTest test = ExtentReportManager.createTest(
                getTestName(result),
                result.getTestClass().getName()
        );

        test.assignCategory(
                result.getMethod().getGroups()
        );

        test.assignDevice(
                BrowserConfig.getBrowser(result)
        );

        result.setAttribute(
                REPORT_TEST_ATTRIBUTE,
                test
        );

        return test;
    }

    private ExtentTest getReportTest(ITestResult result) {

        Object reportTest = result.getAttribute(
                REPORT_TEST_ATTRIBUTE
        );

        if (reportTest instanceof ExtentTest test) {

            return test;
        }

        return createReportTest(result);
    }

    @Override
    public void onExecutionStart() {

        logger.info("Initialising test execution report");

        ExtentReportManager.getInstance();
    }

    @Override
    public void onExecutionFinish() {

        logger.info("Finalising test execution report");

        ExtentReportManager.flushReport();
    }

    @Override
    public void onTestStart(ITestResult result) {

        logger.info("========================================");
        logger.info("STARTING TEST: {}", getTestName(result));
        logger.info("========================================");

        ExtentTest test = createReportTest(result);

        test.info("Test execution started");
    }

    @Override
    public void onTestSuccess(ITestResult result) {

        logger.info(
                "[PASS] {} | Duration: {} ms",
                getTestName(result),
                getDuration(result)
        );

        try {

            ExtentTest test = getReportTest(result);

            test.info(
                    "Execution duration: "
                    + getDuration(result) + " ms"
            );

            test.pass("Test completed successfully");

        } finally {

            ExtentReportManager.removeTest();
        }
    }

    @Override
    public void onTestFailure(ITestResult result) {

        String testName = getTestName(result);

        logger.error(
                "[FAIL] {} | Duration: {} ms",
                testName,
                getDuration(result)
        );

        ExtentTest test = getReportTest(result);

        try {

            test.info(
                    "Execution duration: "
                    + getDuration(result) + " ms"
            );

            if (result.getThrowable() != null) {

                logger.error(
                        "Failure type: {}",
                        result.getThrowable()
                                .getClass()
                                .getSimpleName()
                );

                logger.error(
                        "Failure reason: {}",
                        result.getThrowable().getMessage()
                );

                test.fail(result.getThrowable());

            } else {

                test.fail("Test failed");
            }

            WebDriver driver = null;

            Object testInstance = result.getInstance();

            if (testInstance instanceof BaseTest baseTest) {

                driver = baseTest.getDriver();

            } else {

                logger.warn(
                        "Browser unavailable: Test does not extend BaseTest"
                );
            }

            logger.info(
                    "Collecting failure evidence for: {}",
                    testName
            );

            // Capture screenshot

            try {

                Path screenshotPath =
                        ScreenshotUtils.captureScreenshot(
                                driver,
                                testName, BrowserConfig.getBrowser(result)
                        );

                if (screenshotPath != null) {

                    result.setAttribute(
                            "screenshotPath",
                            screenshotPath.toString()
                    );

                    Reporter.log(
                            "Failure screenshot: "
                            + screenshotPath
                    );

                    logger.info(
                            "Failure screenshot captured successfully"
                    );

                    attachScreenshot(test, screenshotPath);
                }

            } catch (Exception e) {

                logger.error(
                        "Screenshot collection failed", e
                );

                test.warning(
                        "Screenshot collection failed"
                );
            }

            // Capture page source and session diagnostics

            try {

                DiagnosticsUtils.captureDiagnostics(
                        driver,
                        testName,
                        result
                );

                Object pageSourcePath =
                        result.getAttribute("pageSourcePath");

                Object diagnosticsPath =
                        result.getAttribute("diagnosticsPath");

                if (pageSourcePath != null) {

                    Reporter.log(
                            "Failure page source: "
                            + pageSourcePath
                    );

                    attachEvidenceLink(
                            test,
                            "View HTML page source",
                            pageSourcePath.toString()
                    );
                }

                if (diagnosticsPath != null) {

                    Reporter.log(
                            "Failure diagnostics: "
                            + diagnosticsPath
                    );

                    attachEvidenceLink(
                            test,
                            "View session diagnostics",
                            diagnosticsPath.toString()
                    );
                }

            } catch (Exception e) {

                logger.error(
                        "Diagnostic collection failed", e
                );

                test.warning(
                        "Diagnostic collection failed"
                );
            }

            logger.info(
                    "Failure evidence collection finished for: {}",
                    testName
            );

        } finally {

            ExtentReportManager.removeTest();
        }
    }

    private void attachScreenshot(
            ExtentTest test,
            Path screenshotPath
    ) {

        try {

            byte[] screenshotBytes =
                    Files.readAllBytes(screenshotPath);

            String base64Screenshot =
                    Base64.getEncoder()
                            .encodeToString(screenshotBytes);

            test.fail(
                    "Failure screenshot",
                    MediaEntityBuilder
                            .createScreenCaptureFromBase64String(
                                    base64Screenshot
                            )
                            .build()
            );

            attachEvidenceLink(
                    test,
                    "Open original screenshot",
                    screenshotPath.toString()
            );

        } catch (Exception e) {

            logger.error(
                    "Failed to attach screenshot to report", e
            );

            test.warning(
                    "Screenshot saved but could not be embedded"
            );
        }
    }

    private void attachEvidenceLink(
            ExtentTest test,
            String label,
            String filePath
    ) {

        try {

            Path reportDirectory =
                    ExtentReportManager.getReportPath()
                            .getParent();

            Path evidencePath =
                    Path.of(filePath)
                            .toAbsolutePath()
                            .normalize();

            String relativePath =
                    reportDirectory.relativize(evidencePath)
                            .toString()
                            .replace("\\", "/");

            String safePath = relativePath
                    .replace("&", "&amp;")
                    .replace("\"", "&quot;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;");

            test.info(
                    "<a href=\"" + safePath
                    + "\" target=\"_blank\""
                    + " rel=\"noopener noreferrer\">"
                    + label + "</a>"
            );

        } catch (Exception e) {

            logger.error(
                    "Failed to attach evidence link", e
            );

            test.warning(
                    label + ": " + filePath
            );
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {

        logger.warn(
                "[SKIPPED] {}",
                getTestName(result)
        );

        try {

            ExtentTest test = getReportTest(result);

            if (result.getThrowable() != null) {

                test.skip(result.getThrowable());

            } else {

                test.skip("Test was skipped");
            }

        } finally {

            ExtentReportManager.removeTest();
        }
    }
}
