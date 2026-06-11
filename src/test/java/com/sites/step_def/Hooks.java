package com.sites.step_def;

import com.sites.utilities.ConfigReader;
import com.sites.utilities.Driver;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;


import java.time.Duration;

public class Hooks {

//    @Before
//    public void setUp(){
//        String browser = ConfigReader.get("browser");
//        File plugin = null;
//        try {
//            plugin = ProxyAuthPlugin.createProxyAuthExtension("140.228.25.125", 49156, "linkinqark1", "sPjpZ4Svw5");
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//
//        if(browser.equalsIgnoreCase("chrome-headless")){
//            Driver.get().manage().window().setSize(new Dimension(1920,1080));
//            ChromeOptions options = new ChromeOptions();
//
//
//            options.addExtensions(plugin);
//            options.addArguments("--start-maximized");
//
//        }else {
//
//            ChromeOptions options = new ChromeOptions();
//            options.addExtensions(plugin);
//            options.addArguments("--start-maximized");
//
//            Driver.get().manage().window().maximize();
//        }
//    }

    public static WebDriver driver;


    @Before
    public void setUp() {

//
//        Exceloperations.prepareExcelDownloadFolder();
//
//            ChromeOptions options = new ChromeOptions();
//
//
//            driver = new ChromeDriver(options);
        Driver.get().manage().window().setSize(new Dimension(1920,1080));
        Driver.get().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        Driver.get().manage().window().maximize();
    }





    // 6. Türkiye kontrolü
//        Driver.get().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));


//    @After
//    public void tearDown(Scenario scenario){
//
//        String browser = ConfigReader.get("browser");
//        if(scenario.isFailed()){  //&&(!browser.equalsIgnoreCase("chrome-headless"))
//            final byte[] screenshot = ((TakesScreenshot) Driver.get()).getScreenshotAs(OutputType.BYTES);
//            scenario.attach(screenshot,"image/png","screenshot");
//        }
//        Driver.closeDriver();
//    }
}

