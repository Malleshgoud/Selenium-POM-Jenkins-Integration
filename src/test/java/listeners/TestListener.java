package listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;

import org.testng.IConfigurationListener;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import utils.DriverFactory;
import utils.ExtentManager;
import utils.ExtentTestManager;
import utils.ScreenshotUtils;

public class TestListener
        implements ITestListener, IConfigurationListener {

    /*
     * One ExtentReports instance for the reporting lifecycle.
     *
     * Individual ExtentTest objects are managed through
     * ExtentTestManager, which should use ThreadLocal.
     */
    private static final ExtentReports extent =
            ExtentManager.getInstance();


    /*
     * Create an ExtentTest for the current execution thread.
     */
    private ExtentTest createTest(String testName) {

        ExtentTest extentTest;

        synchronized (extent) {
            extentTest = extent.createTest(testName);
        }

        ExtentTestManager.setTest(extentTest);

        return extentTest;
    }


    /*
     * Retrieve the current thread's ExtentTest.
     *
     * If reporting was not initialized, create an entry
     * rather than throwing another NullPointerException.
     */
    private ExtentTest getOrCreateTest(String testName) {

        ExtentTest extentTest =
                ExtentTestManager.getTest();

        if (extentTest == null) {

            System.err.println(
                    "ExtentTest was NULL for: " + testName
            );

            extentTest = createTest(testName);
        }

        return extentTest;
    }


    /*
     * TEST START
     *
     * Create a separate report entry for each test.
     */
    @Override
    public void onTestStart(ITestResult result) {

        createTest(result.getName());

        System.out.println(
                "STARTED : " + result.getName()
        );
    }


    /*
     * TEST SUCCESS
     */
    @Override
    public void onTestSuccess(ITestResult result) {

        ExtentTest test =
                getOrCreateTest(result.getName());

        test.pass("Test Passed");

        System.out.println(
                "PASSED : " + result.getName()
        );
    }


    /*
     * TEST FAILURE
     *
     * 1. Preserve the original exception.
     * 2. Record failure in Extent Report.
     * 3. Capture screenshot only if WebDriver exists.
     */
    @Override
    public void onTestFailure(ITestResult result) {

        System.err.println(
                "FAILED : " + result.getName()
        );

        Throwable failure = result.getThrowable();

        // Print the original failure before reporting
        if (failure != null) {
            failure.printStackTrace();
        }

        ExtentTest test =
                getOrCreateTest(result.getName());

        if (failure != null) {
            test.fail(failure);
        } else {
            test.fail("Test failed without an exception");
        }

        // Capture screenshot from the current thread's driver
        String screenshotPath =
                ScreenshotUtils.captureScreenshot(
                        DriverFactory.getDriver(),
                        result.getName()
                );

        // Attach screenshot only when available
        if (screenshotPath != null) {

            try {

                test.fail(
                        "Failure Screenshot",
                        MediaEntityBuilder
                                .createScreenCaptureFromPath(
                                        screenshotPath
                                )
                                .build()
                );

            } catch (Exception e) {

                System.err.println(
                        "Screenshot attachment failed: "
                                + e.getMessage()
                );
            }

        } else {

            test.info(
                    "Screenshot unavailable because WebDriver "
                            + "was not initialized or capture failed."
            );
        }
    }


    /*
     * TEST SKIPPED
     */
    @Override
    public void onTestSkipped(ITestResult result) {

        ExtentTest test =
                getOrCreateTest(result.getName());

        if (result.getThrowable() != null) {

            test.skip(result.getThrowable());

        } else {

            test.skip("Test Skipped");
        }

        System.out.println(
                "SKIPPED : " + result.getName()
        );
    }


    /*
     * CONFIGURATION FAILURE
     *
     * Important for Docker troubleshooting.
     *
     * If @BeforeSuite, @BeforeClass or @BeforeMethod fails,
     * print the original exception.
     *
     * This helps identify the cause when no tests execute.
     */
    @Override
    public void onConfigurationFailure(
            ITestResult result) {

        System.err.println(
                "CONFIGURATION FAILED : "
                        + result.getName()
        );

        Throwable failure = result.getThrowable();

        if (failure != null) {

            failure.printStackTrace();

        }

        ExtentTest test = createTest(
                "Configuration Failure: " + result.getName()
        );

        if (failure != null) {
            test.fail(failure);
        } else {
            test.fail("Configuration failed without an exception");
        }
    }


    /*
     * FLUSH EXTENT REPORT
     *
     * Writes the test information to the HTML report.
     */
    @Override
    public void onFinish(ITestContext context) {

        synchronized (extent) {
            extent.flush();
        }

        System.out.println(
                "Extent Report Generated"
        );
    }
}