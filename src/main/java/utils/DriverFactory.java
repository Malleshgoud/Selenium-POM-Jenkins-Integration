package utils;

import org.openqa.selenium.WebDriver;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

// Docker + Selenium Grid enhancement
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;
import java.net.MalformedURLException;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DriverFactory {

    /*
     * ThreadLocal WebDriver
     *
     * Each TestNG thread maintains its own WebDriver instance.
     *
     * Supports parallel execution for both:
     * 1. Local browser execution
     * 2. Remote Selenium Grid execution
     */
    private static final ThreadLocal<WebDriver> driver =
            new ThreadLocal<>();


    // Get WebDriver instance associated with current thread
    public static WebDriver getDriver() {

        return driver.get();
    }


    // Assign WebDriver instance to current thread
    public static void setDriver(WebDriver driverInstance) {

        driver.set(driverInstance);
    }


    /*
     * Initialize WebDriver
     *
     * Browser is selected dynamically using:
     * - Maven system property
     * - Configuration properties file
     *
     * Remote execution is controlled by:
     * -Dremote=true
     */
    public static WebDriver initializeDriver() {

        // Get browser from Maven or configuration file
        String browser = System.getProperty(
                "browser",
                ConfigReader.getProperty("browser")
        );

        // Validate browser before initialization
        validateBrowser(browser);


        /*
        mvn clean test -Dbrowser=chrome -Dremote=true
         * DOCKER ENHANCEMENT 1
         *
         * Determine browser execution mode.
         *
         * remote=false -> Local WebDriver
         * remote=true  -> Selenium Grid RemoteWebDriver
         *
         * Default is false to preserve existing execution.
         */
        boolean remote = Boolean.parseBoolean(
                System.getProperty("remote", "false")
        );


        /*
        mvn clean test -Dbrowser=chrome -Dremote=true -Dgrid.url=http://localhost:4444
         * DOCKER ENHANCEMENT 2
         *
         * Read Selenium Grid URL dynamically.
         *
         * Local Maven execution:
         * http://localhost:4444
         *
         * Docker Compose execution:
         * http://chrome:4444
         */
        String gridUrl = System.getProperty(
                "grid.url",
                "http://localhost:4444"
        );


        System.out.println(
                "Selected Browser : " + browser
        );

        System.out.println(
                "Remote Execution : " + remote
        );

        if (remote) {

            System.out.println(
                    "Selenium Grid URL : " + gridUrl
            );
        }


        /*
         * Browser Initialization
         *
         * Supports Chrome, Edge, and Firefox.
         *
         * RemoteWebDriver sends browser commands
         * to Selenium Grid when remote=true.
         */
        switch (browser.toLowerCase()) {

            // =========================
            // CHROME
            // =========================

            case "chrome":

                ChromeOptions options =
                        new ChromeOptions();

                // Existing Chrome configurations
                options.addArguments("--incognito");

                options.addArguments(
                        "--disable-notifications"
                );

                options.addArguments(
                        "--disable-save-password-bubble"
                );

                options.addArguments(
                        "--disable-popup-blocking"
                );


                // Disable Chrome password manager
                Map<String, Object> prefs =
                        new HashMap<>();

                prefs.put(
                        "credentials_enable_service",
                        false
                );

                prefs.put(
                        "profile.password_manager_enabled",
                        false
                );

                options.setExperimentalOption(
                        "prefs",
                        prefs
                );


                /*
                 * DOCKER ENHANCEMENT 3
                 *
                 * Remote Chrome execution.
                 *
                 * Chrome runs inside Selenium Docker container.
                 *
                 * TestNG and Maven execute separately.
                 *
                 * RemoteWebDriver connects to Selenium Grid.
                 */
                if (remote) {

                    try {

                        driver.set(
                                new RemoteWebDriver(
                                        new URL(gridUrl),
                                        options
                                )
                        );

                        System.out.println(
                                "Remote Chrome Started"
                        );

                    } catch (MalformedURLException e) {

                        throw new RuntimeException(
                                "Invalid Selenium Grid URL: "
                                        + gridUrl,
                                e
                        );
                    }

                } else {

                    /*
                     * Existing local Chrome execution.
                     *
                     * Used for:
                     * - IntelliJ
                     * - Jenkins
                     * - GitHub Actions
                     */
                    driver.set(
                            new ChromeDriver(options)
                    );

                    System.out.println(
                            "Local Chrome Started"
                    );
                }

                break;


            // =========================
            // EDGE
            // =========================

            case "edge":

                EdgeOptions edgeOptions =
                        new EdgeOptions();

                edgeOptions.addArguments("--disable-gpu");

                edgeOptions.addArguments(
                        "--window-size=1920,1080"
                );


                /*
                 * DOCKER ENHANCEMENT 4
                 *
                 * Supports Edge execution through Selenium Grid.
                 *
                 * Requires an Edge-capable Grid node.
                 */
                if (remote) {

                    try {

                        driver.set(
                                new RemoteWebDriver(
                                        new URL(gridUrl),
                                        edgeOptions
                                )
                        );

                        System.out.println(
                                "Remote Edge Started"
                        );

                    } catch (MalformedURLException e) {

                        throw new RuntimeException(
                                "Invalid Selenium Grid URL: "
                                        + gridUrl,
                                e
                        );
                    }

                } else {

                    driver.set(
                            new EdgeDriver(edgeOptions)
                    );

                    System.out.println(
                            "Local Edge Started"
                    );
                }

                break;

            // =========================
            // FIREFOX
            // =========================

            case "firefox":

                FirefoxOptions firefoxOptions =
                        new FirefoxOptions();


                /*
                 * DOCKER ENHANCEMENT 5
                 *
                 * Supports Firefox execution through Selenium Grid.
                 *
                 * Requires a Firefox-capable Grid node.
                 */
                if (remote) {

                    try {

                        driver.set(
                                new RemoteWebDriver(
                                        new URL(gridUrl),
                                        firefoxOptions
                                )
                        );

                        System.out.println(
                                "Remote Firefox Started"
                        );

                    } catch (MalformedURLException e) {

                        throw new RuntimeException(
                                "Invalid Selenium Grid URL: "
                                        + gridUrl,
                                e
                        );
                    }

                } else {

                    driver.set(
                            new FirefoxDriver(firefoxOptions)
                    );

                    System.out.println(
                            "Local Firefox Started"
                    );
                }

                break;


            default:

                throw new RuntimeException(
                        "Invalid Browser : " + browser
                );
        }


        /*
         * Maximize browser window.
         *
         * Works with the WebDriver instance
         * associated with current TestNG thread.
         */
        driver.get().manage().window().maximize();

        System.out.println(
                "Launching Browser : " + browser
        );

        return driver.get();
    }


    /*
     * Driver Cleanup
     *
     * Important for parallel execution.
     *
     * quit()   -> Terminates WebDriver session.
     * remove() -> Removes driver reference from current thread.
     */
    public static void quitDriver() {

        if (driver.get() != null) {

            try {

                driver.get().quit();

            } finally {

                driver.remove();
            }
        }
    }


    /*
     * Validate Browser
     *
     * Prevent execution with unsupported browsers.
     */
    private static void validateBrowser(String browser) {

        List<String> validBrowsers =
                Arrays.asList(
                        "chrome",
                        "edge",
                        "firefox"
                );

        if (browser == null ||
                !validBrowsers.contains(
                        browser.toLowerCase()
                )) {

            System.err.println(
                    "\n========================================"
            );

            System.err.println(
                    "Invalid Browser : " + browser
            );

            System.err.println(
                    "Supported Browsers :"
            );

            validBrowsers.forEach(
                    System.err::println
            );

            System.err.println(
                    "========================================\n"
            );

            throw new IllegalArgumentException(
                    "Invalid Browser : " + browser
            );
        }
    }
}