package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DriverFactory {

    //public static WebDriver driver;

    //thread localle variable to store WebDriver instance for each thread
    private static ThreadLocal<WebDriver> driver=new ThreadLocal<>();

    public static WebDriver getDriver() {
        return driver.get();
    }

    public static void setDriver(WebDriver driverInstance) {
        driver.set(driverInstance);
    }

    public static WebDriver initializeDriver() {

        String browser =
                System.getProperty(
                        "browser",
                        ConfigReader.getProperty("browser"));

        System.out.println(
                "Selected Browser : "
                        + browser);
        validateBrowser(browser);
        switch (browser.toLowerCase()) {
            case "chrome":
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--incognito");
                options.addArguments("--disable-notifications");
                options.addArguments("--disable-save-password-bubble");
                options.addArguments("--disable-popup-blocking");

                Map<String, Object> prefs = new HashMap<>();

                prefs.put("credentials_enable_service", false);
                prefs.put("profile.password_manager_enabled", false);

                options.setExperimentalOption("prefs", prefs);
               // driver = new ChromeDriver();
                driver.set(new ChromeDriver(options));
                break;

            case "edge":

                EdgeOptions edgeoptions =
                        new EdgeOptions();


                //edgeoptions.addArguments("--headless=new");
                edgeoptions.addArguments("--disable-gpu");
                edgeoptions.addArguments("--window-size=1920,1080");

                //driver = new EdgeDriver(edgeoptions);
                driver.set(new EdgeDriver(edgeoptions));

                break;

            case "firefox":

               // driver = new FirefoxDriver();
                driver.set(new FirefoxDriver());


                break;

            default:

                throw new RuntimeException(
                        "Invalid Browser : "
                                + browser);
        }
        System.out.println("Launching Browser....."+browser);

        driver.get().manage().window().maximize();
       // return driver;
        return driver.get();
    }
    public static void quitDriver() {

        if(driver.get() != null) {

            driver.get().quit();
            driver.remove();
        }
    }
    private static void validateBrowser(
            String browser) {

        List<String> validBrowsers =
                Arrays.asList(
                        "chrome",
                        "edge",
                        "firefox");

        if (!validBrowsers.contains(
                browser.toLowerCase())) {

            System.err.println(
                    "\n========================================");

            System.err.println(
                    "Invalid Browser : "
                            + browser);

            System.err.println(
                    "Supported Browsers :");

            validBrowsers.forEach(
                    System.err::println);

            System.err.println(
                    "========================================\n");

            throw new IllegalArgumentException(
                    "Invalid Browser : "
                            + browser);
        }
    }

}