package utils;

import com.aventstack.extentreports.ExtentTest;

public class ExtentTestManager {

    /*
     * ThreadLocal ExtentTest
     *
     * Each TestNG execution thread maintains
     * its own ExtentTest instance.
     *
     * Supports:
     * - Local execution
     * - Maven execution
     * - Jenkins
     * - GitHub Actions
     * - Docker Selenium Grid
     * - Parallel TestNG execution
     */
    private static final ThreadLocal<ExtentTest> test =
            new ThreadLocal<>();


    /*
     * Store ExtentTest for the current thread.
     */
    public static void setTest(ExtentTest extentTest) {

        test.set(extentTest);
    }


    /*
     * Get ExtentTest for the current thread.
     */
    public static ExtentTest getTest() {

        return test.get();
    }


    /*
     * Remove ExtentTest reference after execution.
     *
     * Prevents stale test references when TestNG
     * reuses worker threads.
     */
    public static void removeTest() {

        test.remove();
    }
}