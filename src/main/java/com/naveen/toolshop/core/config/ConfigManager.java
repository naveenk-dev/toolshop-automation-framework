package com.naveen.toolshop.core.config;

import com.naveen.toolshop.exceptions.ConfigurationException;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;


public final class ConfigManager
{
    private static final Logger logger =
            LoggerFactory.getLogger(ConfigManager.class);

    //relative location of browser related config. properties
    private static final String BROWSER_CONFIG_FILE = "config/browser.properties";
    private static final String FRAMEWORK_CONFIG_FILE = "config/framework.properties";
    private static final String EMPTY_VALUE = "";

    //this object stores entire framwork configuration properties
    //those properties store as key-value pair
    private static final Properties sharedProperties =  new Properties();

    //static block executes automatically when
    //the JVM initializes a class.
    //we don't need to call it manually
    static
    {
        //note: Properties.load() replaces existing values
        //when the same keyis loaded again
        //This is not compile time loading
        //it is runtime class initialization, which happens
        //when the JVM initializes ConfigManager.
        loadProperties(FRAMEWORK_CONFIG_FILE);
        loadProperties(BROWSER_CONFIG_FILE);
    }
    private ConfigManager() {}

    private static void loadProperties(String filePath)
    {
        //The class loader searches for that resource on the classpath
        //if found, it returns an InputStream. If not found, it returns null.
        //this is a try with resource statement.
        //it automatically closes resources that implement
        //AutoCloseable when the try block exits
        //Without try-with-resources, you we need
        /***
        finally
        {
            if (inputStream != null)
            {
                inputStream.close();
            }
          }
         **/
        try(InputStream inputStream = ConfigManager.class.getClassLoader().getResourceAsStream(filePath))
        {
            //without this validation if we directly
            //load inputStream which is null will
            //give us a NullPointerException
            if(inputStream == null)
            {
                throw new ConfigurationException("File not found. Unable to load config file at location: " + filePath);
            }
            //read and store as key-value pairs
            ConfigManager.sharedProperties.load(inputStream);
        }
        catch(IOException exception)
        {
            //passing exception as the second argument preserves the
            //original exception as the cause
            //This is called exception chaining.
            throw new ConfigurationException("Failed to read configuration file at location: " + filePath);
        }
    }

    private static String getProperty(String key)
    {
        return sharedProperties.getProperty(key, null);
    }

    //if no nonblank jvm override exists,
    //retrieve property from sharedProperties
    //If missing, throw ConfigurationException.
    //ootherwise return the trimmed value.
    private static String getProperty(String key, String defaultValue)
    {
        //A value is considered blank if it is:
        //1. null
        //2. An empty string: ""
        //3. Only whitespace: "   "
        String systemValue = System.getProperty(key);
        if(!systemValue.isEmpty())
        {
            //this jvm overrided value(mvn test -Dbrowser=edge)
            //not a value from properties found value
            //if this executedd, exe of this method
            //stops here and exit the method
            return systemValue.trim();

        }
        String value = sharedProperties.getProperty(key);
        if(isBlank(value))
        {
            if(defaultValue != null)
            {
                return defaultValue;
            }
            throw new ConfigurationException("Missing property: "+key);
        }
        //this is the actual/real
        //properties found value
        return value.trim();
    }

    private static List<String> getList(String key)
    {
        return Arrays.stream(sharedProperties.getProperty(key, EMPTY_VALUE).split(",")).map(String::trim).filter(item -> !item.isEmpty()).collect(Collectors.toList());
    }

    private static boolean isBlank(String value)
    {
        return value == null || value.trim().isEmpty();
    }

    public static void logLoadedConfiguration()
    {
        logger.info("-------------------------naveenk-dev-------------------------");
        logger.info("Loaded configuration properties:");
        logger.info("Browser: {}",getBrowser());
        logger.info("Headless: {}", isHeadless());
        logger.info("Incognito: {}", isIncognito());
        logger.info("-------------------------------------------------------------");
    }



    //application url
    public static String getApplicationUrl()
    {
        return sharedProperties.getProperty("app.base.url");
    }



    //browser configurations
    public static String getBrowser()
    {
        return sharedProperties.getProperty("browser");
    }

    public static boolean isHeadless()
    {
        return Boolean.parseBoolean(sharedProperties.getProperty("headless", "false"));
    }

    public static boolean isIncognito()
    {
        return Boolean.parseBoolean(sharedProperties.getProperty("incognito",  "false"));
    }

    public static boolean shouldMaximizeWindow()
    {
        return Boolean.parseBoolean(sharedProperties.getProperty("maximize", "true"));
    }

    public static int getWindowWidth()
    {
        return Integer.parseInt(windowSizeParts()[0]);
    }

    public static int getWindowHeight()
    {
        return Integer.parseInt(windowSizeParts()[1]);
    }

    private static String[]  windowSizeParts()
    {
        String[] parts = sharedProperties.getProperty("window.size","1920,1080")
                .split(",");
        if(parts.length != 2)
        {
            throw new ConfigurationException("window.size must contain a comma separated window width&height values. eg:- 1920, 1080");
        }
        return new String[]{parts[0], parts[1]};
    }

    public static List<String> getBrowserArguments(String browser)
    {
        return getList(browser + ".arguments");
    }

    public static List<String> getHeadlessArguments(String browser)
    {
        return getList(browser + ".headless.arguments");
    }




    //time wait config.
    public static long getImplicitWait()
    {
        return Long.parseLong(
                sharedProperties.getProperty("implicit.wait", "0"));
    }

    public static long getExplicitWait()
    {
        return Long.parseLong(
                sharedProperties.getProperty("explicit.wait", "20"));
    }

    public static long getPageLoadTimeout()
    {
        return Long.parseLong(
                sharedProperties.getProperty("page.load.timeout", "60"));
    }


    //screenshot configurations
    public static boolean takeScreenshotOnPass()
    {
        return Boolean.parseBoolean(
                sharedProperties.getProperty("take.screenshot.on.pass", "false"));
    }
    public static boolean takeScreenshotOnFail() throws ConfigurationException
    {
        return Boolean.parseBoolean(
                sharedProperties.getProperty("take.screenshot.on.fail", "true"));
    }

}
