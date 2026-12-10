package tests;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import utils.*;

public class BaseTest {

   // protected static WebDriver driver;

    //present in the BaseTest class to clean the screenshots folder before the test suite starts
//but this is not recommanded real time projects because we may want to keep the screenshots of previous test runs for reference or debugging purposes.
//    @BeforeSuite
//    public void cleanScreenshotsFolder() {
//
//        ScreenshotUtils.deleteOldScreenshots();
//    }

    @BeforeMethod
    public void setup() {

        DriverFactory.initializeDriver();

        System.out.println(
                "Thread ID : "
                        + Thread.currentThread().getId());

        System.out.println(
                "Launching Browser : "
                        + ConfigReader.getProperty("url"));
        Log.getLogger().info(
                "Browser Launched: " + System.getProperty("browser"));

          DriverFactory.getDriver().get(ConfigReader.getProperty("url"));
        System.out.println("Navigated to URL: " + ConfigReader.getProperty("url"));
         System.out.println("Application Launched");

    }
    @AfterMethod
    public void tearDown() {

        DriverFactory.quitDriver();

        System.out.println(
                "Browser Closed");
    }

}