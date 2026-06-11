package com.sites.utilities;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;

import java.io.File;
import java.util.HashMap;
import java.util.Map;


public class Driver {

    private static WebDriver driver;



    public static WebDriver get() {

        if (driver == null) {
            String browser = ConfigReader.get("browser");
            switch (browser) {
                case "chrome":





                    ChromeOptions options = new ChromeOptions();
                    HashMap<String, Object> prefs = new HashMap<String, Object>();
//
//                    options.addArguments("--proxy-server=socks5://140.228.25.125:49156");
//                    options.addExtensions(pluginFile); // eklentiyi yükle
                    options.addArguments("--start-maximized");



                    options.addArguments("--kiosk-printing");
                    options.addArguments("--disable-extensions");


                    String desktopPath = System.getProperty("user.home") + File.separator + "Desktop";
                    String downloadPath = desktopPath + File.separator + "excelFile"+File.separator + "Denge";
                    prefs.put("download.default_directory", downloadPath);
                    prefs.put("download.prompt_for_download", false);
                    prefs.put("plugins.always_open_pdf_externally", true);
//                    prefs.put("download.default_directory","src/test/resources/files/GelenFaturaSistem");
//                    options.addArguments("--download.prompt_for_download=false");
//                    options.addArguments("--download.default_directory=src/test/resources/files/GelenFaturaSistem");
                    options.setExperimentalOption("prefs", prefs);
                    options.addArguments("download.prompt_for_download=false");




//                    String defaultDirectory2 = System.getProperty("user.dir") + File.separator + "src" + File.separator + "test" + File.separator + "resources" + File.separator + "files" + File.separator + "GelenFaturaPDF";
//                    options.setExperimentalOption("prefs", Map.of(
//                            "plugins.always_open_pdf_externally", true,
//                            "download.default_directory", defaultDirectory2
//                    ));
                    driver = new ChromeDriver(options);
                    break;
                case "chrome-headless":
                    WebDriverManager.chromedriver().setup();
                    ChromeOptions optionss = new ChromeOptions();
                    optionss.addArguments("--always-authorize-plugins=true");
                    optionss.addArguments("--headless=new");
                    HashMap<String, Object> prefss = new HashMap<String, Object>();
                    optionss.addArguments("--kiosk-printing");
                    optionss.addArguments("--disable-extensions");

//                    optionss.addArguments("--headless", "--disable-gpu", "--disable-dev-shm-usage");//
//
//                    prefss.put("behavior", "allow");


//                    prefss.put("download.default_directory","C:\\Users\\Yns\\Desktop\\Azerbaycan_Run\\Melasoft\\src\\test\\resources\\files\\GelenFaturaSistem");
//                    options.addArguments("--download.prompt_for_download=false");
//                    options.addArguments("--download.default_directory=C:\\Users\\Yns\\Desktop\\Azerbaycan_Run\\Melasoft\\src\\test\\resources\\files\\GelenFaturaPDF");

//                    optionss.setExperimentalOption("prefs", prefss);

//                    options.addArguments("download.prompt_for_download=false");

                    String defaultDirectory1 = System.getProperty("user.dir") + File.separator + "src" + File.separator + "test" + File.separator + "resources" + File.separator + "files" + File.separator + "GelenFaturaPDF";
                    optionss.setExperimentalOption("prefs", Map.of(
                            "plugins.always_open_pdf_externally", true,
                            "download.default_directory", defaultDirectory1
                    ));


//                    Map<String, Object> profile = new HashMap<>();
//                    profile.put("password_manager_enabled", false);
//                    profile.put("default_content_setting_values", Map.of("automatic_downloads", 1));
//
//                    prefss.put("profile", profile);
//
//                    optionss.setExperimentalOption("prefs", prefss);
                    driver = new ChromeDriver(optionss);
                    break;
                case "firefox":
                    driver = new FirefoxDriver();
                    break;
                case "firefox-headless":
                    FirefoxOptions options1 = new FirefoxOptions();
                    options1.addArguments("--headless=firefox");
                    driver = new FirefoxDriver(options1);
                    break;
                case "safari":
                    if (!System.getProperty("os.name").toLowerCase().contains("mac"))
                        throw new WebDriverException("Your OS doesn't support Safari");
//                    WebDriverManager.getInstance(SafariDriver.class).setup();
                    driver = new SafariDriver();
                    break;
            }
        }

        return driver;
    }

    public static void closeDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }
}
