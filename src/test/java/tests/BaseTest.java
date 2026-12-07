package tests;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import utils.*;

public class BaseTest {

    protected static WebDriver driver;

    //present in the BaseTest class to clean the screenshots folder before the test suite starts
//but this is not recommanded real time projects because we may want to keep the screenshots of previous test runs for reference or debugging purposes.
//    @BeforeSuite
//    public void cleanScreenshotsFolder() {
//
//        ScreenshotUtils.deleteOldScreenshots();
//    }

    @BeforeMethod
    public void setup() {

          driver = DriverFactory.initializeDriver();
        Log.getLogger().info(
                "Browser Launched: " + System.getProperty("browser"));
        System.out.println("Browser Launched: " + System.getProperty("browser"));
          driver.get(ConfigReader.getProperty("url"));
        System.out.println("Navigated to URL: " + ConfigReader.getProperty("url"));
         System.out.println("Application Launched");

    }
    @AfterMethod
    public void tearDown() {

        if (driver != null) {

            driver.quit();

            System.out.println("Browser Closed");
        }
    }
    public static  WebDriver getDriver() {

        return driver;
    }
}