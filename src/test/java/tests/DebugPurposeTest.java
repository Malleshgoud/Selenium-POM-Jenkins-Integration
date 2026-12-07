package tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Test;
import utils.ConfigReader;
import utils.DriverFactory;
import utils.Log;

public class DebugPurposeTest extends BaseTest{


    @Test
    public void browserTest() {

        WebDriver driver =
                DriverFactory.initializeDriver();

        String browser =
                System.getProperty(
                        "browser",
                        ConfigReader.getProperty("browser"));

        Log.getLogger().info(
                "Browser Launched: "
                        + browser);

        System.out.println(
                "Browser Name : "
                        + ((RemoteWebDriver) driver)
                        .getCapabilities()
                        .getBrowserName());

        driver.quit();
    }


}