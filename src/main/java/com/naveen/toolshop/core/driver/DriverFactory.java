package com.naveen.toolshop.core.driver;

import com.naveen.toolshop.constants.FrameworkConstants;
import com.naveen.toolshop.core.config.ConfigManager;
import com.naveen.toolshop.exceptions.DriverInitializationException;
import io.github.bonigarcia.wdm.WebDriverManager;
import io.github.bonigarcia.wdm.config.WebDriverManagerException;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

/*we made this class final because it's designed for
browser initialization. so inorder to prevent inheriting
or overriding the behavior we did so.
 */

//creates and initializes browser instances
public final class DriverFactory
{
    //we made logger reference to make it belongs
    //to class rather than each object

    /*LogManager.getLogger(DriverFactory.class) creates
    or retrieves a logger associated with this class.
     */
    private static final Logger logger =
            LoggerFactory.getLogger(DriverFactory.class);

    //we made this private, coz all our methods are static
    //so no need to create an object
    private DriverFactory()
    {}

    public static void initializeDriver()
    {
        String browser = ConfigManager.getBrowser();

        //browser, return values of isHeadless(), isIncognito()
        //methods are called 'supplied args'
        //this is called parameterised logging
        logger.info("Starting browser : {}", browser);
        logger.info("Headless mode: {}", ConfigManager.isHeadless());
        logger.info("Incognito mode: {}", ConfigManager.isIncognito());

        //why we declare driver outside of try{} block
        // is because we need access of
        //this var inside the catch block also
        WebDriver driver = null;

        try
        {
            driver = createWebDriver(browser);

            /*this is useful to save our created WebDriver
            instance. DriverFactory creates the driver.
            DriverManager manages its storage and access.
             */
            DriverManager.setDriver(driver);
            configureDriver(driver);
            logger.info("{} browser launched successfully", browser);
        }
        catch (Exception exception)
        {
            //this'll try to close the broswer
            quitQuietly(driver);

            //this removes the driver reference from itself
            DriverManager.unloadDriver();

            //we are giving a frameworkspecific error message
            // without losing the original failure
            //this's called exception wrapping
            throw new DriverInitializationException("Failed to initialize the browser: "+browser, exception);
        }

    }

    private static WebDriver createWebDriver(String browser)
    {
        return switch (browser)
        {
            case "chrome" -> createChromeDriver();
            case "edge" -> createEdgeDriver();
            case "firefox" -> createFirefoxDriver();
            //case "safari" -> createSafariDriver();

            default -> throw new DriverInitializationException(
                    "Unsupported browser configured : " + browser);
        };
    }

    private static void configureDriver(WebDriver driver)
    {
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(ConfigManager.getImplicitWait()));

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigManager.getPageLoadTimeout()));

        if(ConfigManager.isHeadless())
        {
            //Configure implicit wait,
            //Configure page load timeout.
            //stop execution of this method
            //till this point and exits immediately
            return;
        }

        if(ConfigManager.shouldMaximizeWindow())
        {
            driver.manage().window().maximize();
        }

        else
        {
            driver.manage().window().setSize(new Dimension(ConfigManager.getWindowWidth(), ConfigManager.getWindowHeight()));
        }


    }

    //WebDriverManager is a java library that helps resolve
    //and manage browser driver binaries.

    //driver binaries are the actual executable files(.exe) that
    //allow sealenium to communicate with and control web browsers.

    private static WebDriver createChromeDriver()
    {
        //our lambda expression has no args
        /*
            resolveDriverBinary
            ( "ChromeDriver", new Runnable()
            {
                @Override
                public void run()
                {
                    WebDriverManager.chromedriver().setup();
                }
            });
         */
        resolveDriverBinary("ChromeDriver", () -> WebDriverManager.chromedriver().setup());

        //ChromeOptions allows you to customize chrome before launching
        //such as headless mode, incognito mode, download preference
        //browser args, notifications settings, ettc.
        ChromeOptions options = new ChromeOptions();

        //NORMAL --> Wait for the page load event
        //EAGER -->	Return when the DOM is ready
        //NONE --> Do not wait for page loading
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);

        applyChromiumSettings(options, "chrome", "--incognito");
        return new ChromeDriver(options);
    }

    private static WebDriver createEdgeDriver( )
    {
        resolveDriverBinary("EdgeDriver", () -> WebDriverManager.edgedriver().setup());
        EdgeOptions options = new EdgeOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);

        //incognito in chrome == inprivate in edge
        applyChromiumSettings(options, "edge", "--inprivate");
        return new EdgeDriver(options);
    }

    private static WebDriver createFirefoxDriver()
    {
        resolveDriverBinary("FirefoxDriver",
                () -> WebDriverManager.firefoxdriver().setup());
        FirefoxOptions options = new FirefoxOptions();
        options.setPageLoadStrategy(PageLoadStrategy.NORMAL);

        //reason why we create a new mutable ArrayList<>  through constructor
        //instead of directly writing List<String> arguments = List.of("--start-maximized")
        //is coz the returning List from COnfigManager can be immutable.
        // so we can't modify it later(add, remove the arguments)

        //Note:
        //trying to add to an immutable List returns UnsupportedOperationException
        List<String> arguments = new ArrayList<>
                (ConfigManager.getBrowserArguments("firefox"));

        //--incognito in chrome == -private in firefox
        if (ConfigManager.isIncognito())
        {
            arguments.add("-private");
        }

        if (ConfigManager.isHeadless())
        {
            arguments.addAll(ConfigManager.getHeadlessArguments("firefox"));
            arguments.add("--width=" + ConfigManager.getWindowWidth());
            arguments.add("--height=" + ConfigManager.getWindowHeight());
        }
        //this passes the complete list of browser arguments to Firefox
        options.addArguments(arguments);
        return new FirefoxDriver(options);
    }

    //? is called a wildcard in Java generics.
    //It allows the method to accept the applicable
    //ChromiumOptions parameterization without specifying
    // its concrete generic type.
    private static void applyChromiumSettings(ChromiumOptions<?> options, String browser, String incognitoArgument)
    {
        //why use Object is
        //cause preference values can have different data types,
        //such as String, Boolean and Integer.
        Map<String, Object> preferences = new HashMap<>();

        //his sets the Chromium notification preference to block notifications
        preferences.put("profile.default_content_setting_values.notifications", 2);
        preferences.put("download.default_directory", FrameworkConstants.DOWNLOAD_FOLDER);

        //this passes the prefernces to the browser options
        options.setExperimentalOption("prefs", preferences);
        List<String> arguments = new ArrayList<>(ConfigManager.getBrowserArguments(browser));

        if (ConfigManager.isIncognito())
        {
            arguments.add(incognitoArgument);
        }

        if (ConfigManager.isHeadless())
        {
            arguments.addAll(ConfigManager.getHeadlessArguments(browser));
            arguments.add("--window-size="
                    + ConfigManager.getWindowWidth()+ "," + ConfigManager.getWindowHeight());
        }
        options.addArguments(arguments);
    }

    private static void resolveDriverBinary(String driverName, Runnable setup)
    {
        try
        {
            setup.run();
            logger.info("{} resolved using WebDriverManager", driverName);
        }
        catch (WebDriverManagerException exception)
        {
            logger.warn("WebDriverManager could not resolve {}. Falling back to Selenium Manager or system PATH", driverName);
        }
    }

    private static void quitQuietly(WebDriver driver)
    {
        if (driver == null)
        {
            return;
        }

        try
        {
            driver.quit();
        }
        catch (Exception exception)
        {
            logger.warn(
                    "Could not close browser after failed initialization : {}",
                    exception.getMessage());
        }
    }

}
