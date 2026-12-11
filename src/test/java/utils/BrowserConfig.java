
package utils;

import java.util.Locale;

import org.testng.ITestContext;
import org.testng.ITestResult;

public final class BrowserConfig {

    private BrowserConfig() {
    }

    public static String getBrowser(ITestContext context) {

        String browser = null;

        if (context != null
                && context.getCurrentXmlTest() != null) {

            browser = context.getCurrentXmlTest()
                    .getParameter("browser");
        }

        if (browser == null || browser.isBlank()) {

            browser = System.getProperty(
                    "browser", "chrome"
            );
        }

        return browser.trim().toLowerCase(Locale.ROOT);
    }

    public static String getBrowser(ITestResult result) {

        return getBrowser(result.getTestContext());
    }

    public static boolean isHeadless() {

        return Boolean.parseBoolean(
                System.getProperty("headless", "false")
        );
    }
}
