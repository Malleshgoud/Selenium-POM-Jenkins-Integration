package tests;

import listeners.RetryAnalyzer;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import testdataProvider.TestDataProvider;
import utils.ConfigReader;
import utils.DriverFactory;
import utils.Log;

public class DebugPurposeTest  extends BaseTest{


    @Test
    public void browserTest() {

        WebDriver driver =
                DriverFactory.initializeDriver();

        String browser =
                System.getProperty(
                        "browser",
                        ConfigReader.getProperty("browser"));



        System.out.println(
                "Browser Name : "
                        + ((RemoteWebDriver) driver)
                        .getCapabilities()
                        .getBrowserName());

        driver.quit();
    }

    /*
    no need to add retryAnalyser in @test becuase we added IAnnotationTransformer in testng.xml file which will automatically apply retryAnalyzer to all the test methods in the project. So we can remove the retryAnalyzer from @test annotation.
     */
    private static int executionCount = 0;

    @Test
    public void verifyRetryAnalyzer() {

        executionCount++;

        System.out.println(
                "Execution Count : "
                        + executionCount);

        if (executionCount < 3) {

            Assert.fail(
                    "Intentional Failure");
        }
    }

    @Test(
            dataProvider = "loginData",
            dataProviderClass =
                    TestDataProvider.class)
    public void verifyLogin(
            String username,
            String password) {

        System.out.println(
                "Executing for : "
                        + username);

    }
}