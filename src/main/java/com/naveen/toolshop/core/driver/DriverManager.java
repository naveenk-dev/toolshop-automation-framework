package com.naveen.toolshop.core.driver;

//this responsibility is to manage WebDriver
//instances separately for each execution thread
//useful for parallel test exe.

//imagine our TestNG suite executes three test classes in parallel:
//thread 1 --> Login test --> Chrome browser
//thread 2 --> Search test --> Chrome browser
//thread 3 --> Offer test --> Chrome browser

//each thread must work with its own browser instance. if all threads share one static Webriver variable, they may overwrite each other's driver references and interfere with one another
//our DriverManager solves this using java's threadLocal.

import com.naveen.toolshop.exceptions.DriverInitializationException;
import org.openqa.selenium.WebDriver;

import java.sql.Driver;

public class DriverManager
{
    //sstores a separate WebDriver reference for each thread
    //ThreadLocal is a java class that allows each thread
    //to maintain its own independent value
    //One container... separate values per thread
    //static means the ThreadLocal container is shared by all threads
    //ThreadLocal means each thread gets its own value inside that container
    private static final ThreadLocal<WebDriver> driverThreadLocal =
            new ThreadLocal<WebDriver>();

    private DriverManager(){}

    public static WebDriver getDriver()
    {
        WebDriver driver = driverThreadLocal.get();
        if(driver == null)
        {
            throw new DriverInitializationException("Webdriver was not initialized" +
                    "for thread: "+Thread.currentThread().getName()+". Please ensure that the DriverFactory.initializeDriver() method runs/executes before accesing DriverManager");
        }
        return driver;
    }

    //this method stores a WebDriver instance
    //in the ThreadLocal container for the currently
    //executing thread. only stores the reference to an
    //already created WebDriver
    public static void setDriver(WebDriver driver)
    {
        driverThreadLocal.set(driver);
    }

    //checks weather adriver ref. is available for current thread
    public static boolean hasDriver()
    {
        return driverThreadLocal.get() != null;
    }

    //just remove driver ref. for current
    //thread. don't quit(close) browser
    //After this operation, the browser session might still be running..
    //but the current thread no longer has its stored reference through DriverManager.
    public static void unloadDriver()
    {
        driverThreadLocal.remove();
    }

    public static void quitDriver()
    {
        WebDriver driver = driverThreadLocal.get();
        if(driver == null)
        {
            return;
        }
        try
        {
            driver.quit();
        }
        finally
        {
            driverThreadLocal.remove();
        }
    }








}
