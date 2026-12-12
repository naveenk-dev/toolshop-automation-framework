package com.naveen.toolshop.tests.base;

import com.naveen.toolshop.core.config.ConfigManager;
import com.naveen.toolshop.core.driver.DriverFactory;
import com.naveen.toolshop.core.driver.DriverManager;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.testng.annotations.*;


//BaseTest class is the central lifecycle controller for out testNg automation framwork.
//itt manages the execution lifecycle of every test class that extends it

//1->Initialize the framework before the test suite
//2->Set the application context
//3->Initialize the browser
//4->Launch the application
//5->Execute test methods
//6->Close the browser and clear thread-specific context
//7->Generate and flush the execution report
public class BaseTest
{
    protected static final Logger logger = LoggerFactory.getLogger(BaseTest.class);

    @BeforeSuite(alwaysRun = true)
    public void beforeSuite()
    {
        ConfigManager.logLoadedConfiguration();
        logger.info("ToolShop automation framework initialized");

    }

    @BeforeMethod(alwaysRun = true)
    public void setUp()
    {
        DriverFactory.initializeDriver();
        logger.info("Opening Application: {}", ConfigManager.getApplicationUrl());
        launchApplication();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown()
    {
        logger.info("Closing Application");
        DriverManager.quitDriver();
    }

    protected void launchApplication()
    {
        DriverManager.getDriver().get(ConfigManager.getApplicationUrl());
    }
}
