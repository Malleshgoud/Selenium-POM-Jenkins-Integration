package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;
import utils.ConfigReader;
import utils.DriverFactory;
import utils.ReportManager;

public class BrowserLaunchTest extends BaseTest{


    @Test
    public void browserTest() {

        WebDriver driver =
                DriverFactory.initializeDriver();

        System.out.println(
                "Browser Name : "
                        + ((RemoteWebDriver) driver)
                        .getCapabilities()
                        .getBrowserName());

        driver.quit();
    }


}