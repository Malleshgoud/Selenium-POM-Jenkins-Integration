package utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager {

    private static ExtentReports extent;

    public static ExtentReports getInstance() {

        if(extent == null) {

            ExtentSparkReporter sparkReporter =
            new ExtentSparkReporter(
                    "reports/TestExecutionReport.html");
            sparkReporter.config().setDocumentTitle(
                    "Automation Test Execution Report");

            sparkReporter.config().setReportName(
                    "SauceDemo Framework Report");

            extent = new ExtentReports();

            extent.attachReporter(sparkReporter);

            extent.setSystemInfo(
                    "ProjectName",
                    ConfigReader.getProperty("ApplicationName"));


            extent.setSystemInfo(
                    "Browser",
                    ConfigReader.getProperty(
                            "browser"));

            extent.setSystemInfo(
                    "Author",
                    "Mallesh Goud");
        }

        return extent;
    }
}