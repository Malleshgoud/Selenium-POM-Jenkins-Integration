package utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ScreenshotUtils {

    /*
     * Capture Screenshot
     *
     * Supports:
     * 1. Local WebDriver execution
     * 2. Jenkins execution
     * 3. GitHub Actions execution
     * 4. Docker Selenium Grid execution
     *
     * If WebDriver is null, skip screenshot safely.
     */
    public static String captureScreenshot(
            WebDriver driver,
            String stepName) {

        // Check whether WebDriver is initialized
        if (driver == null) {

            System.err.println(
                    "Screenshot skipped: WebDriver is NULL"
            );

            System.err.println(
                    "Screenshot Step: " + stepName
            );

            System.err.println(
                    "Thread ID: " +
                            Thread.currentThread().getId()
            );

            return null;
        }

        try {

            // Generate unique screenshot filename
            String timeStamp =
                    new SimpleDateFormat(
                            "yyyyMMdd_HHmmss_SSS"
                    ).format(new Date());

            String safeStepName =
                    stepName == null || stepName.isBlank()
                            ? "Screenshot"
                            : stepName.replaceAll(
                            "[^a-zA-Z0-9_-]",
                            "_"
                    );

            String fileName =
                    safeStepName + "_" +
                            timeStamp + "_" +
                            Thread.currentThread().getId() + "_" +
                            System.nanoTime() + ".png";

            /*
             * Store screenshots inside the reports folder.
             *
             * Local:
             * reports/screenshots/
             *
             * Docker:
             * /app/reports/screenshots/
             */
            String filePath =
                    "reports/screenshots/" + fileName;

            // Capture screenshot from WebDriver
            File source =
                    ((TakesScreenshot) driver)
                            .getScreenshotAs(
                                    OutputType.FILE
                            );

            File destination =
                    new File(filePath);

            // Create directory if it does not exist
            Files.createDirectories(
                    destination.toPath().getParent()
            );

            // Copy screenshot
            Files.copy(
                    source.toPath(),
                    destination.toPath(),
                    StandardCopyOption.REPLACE_EXISTING
            );

            System.out.println(
                    "Screenshot saved: " + filePath
            );

            /*
             * Return relative path for Extent Report.
             *
             * Extent Report:
             * reports/TestExecutionReport.html
             *
             * Screenshot:
             * reports/screenshots/image.png
             */
            return "screenshots/" + fileName;

        } catch (IOException | RuntimeException e) {

            System.err.println(
                    "Screenshot capture failed: " +
                            e.getMessage()
            );

            return null;
        }
    }


    /*
     * Capture and Attach Screenshot to Extent Report
     *
     * IMPORTANT:
     * Do not attach a screenshot if WebDriver is null.
     */
    public static void captureAndAttachScreenshot(
            WebDriver driver,
            String stepName,
            String message) {

        try {

            ExtentTest extentTest =
                    ExtentTestManager.getTest();

            if (extentTest == null) {

                System.err.println(
                        "ExtentTest is NULL. Screenshot not attached."
                );

                return;
            }

            String screenshotPath =
                    captureScreenshot(
                            driver,
                            stepName
                    );

            // Attach screenshot only when available
            if (screenshotPath != null) {

                extentTest.pass(
                        message,
                        MediaEntityBuilder
                                .createScreenCaptureFromPath(
                                        screenshotPath
                                )
                                .build()
                );

                System.out.println(
                        "Screenshot Path is => " +
                                screenshotPath
                );

            } else {

                // Preserve the log message without a screenshot
                extentTest.info(
                        message + " (Screenshot unavailable)"
                );
            }

        } catch (Exception e) {

            System.err.println(
                    "Unable to attach screenshot: " +
                            e.getMessage()
            );

            e.printStackTrace();
        }
    }
}