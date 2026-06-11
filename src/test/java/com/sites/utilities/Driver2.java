//package com.sites.utilities;
//
//
//
//import org.openqa.selenium.WebDriver;
//import org.openqa.selenium.firefox.FirefoxDriver;
//import org.openqa.selenium.firefox.FirefoxOptions;
//import org.openqa.selenium.firefox.FirefoxProfile;
//
//    public class Driver2 {
//
//        private static WebDriver driver;
//
//        public static WebDriver get() {
//            if (driver == null) {
//                // Firefox profilini oluştur
//                FirefoxProfile profile = new FirefoxProfile();
//
//                // SOCKS5 proxy tanımı
//                profile.setPreference("network.proxy.type", 1);
//                profile.setPreference("network.proxy.socks", "140.228.25.125");
//                profile.setPreference("network.proxy.socks_port", 49156);
//
//                // SOCKS versiyonu
//                profile.setPreference("network.proxy.socks_version", 5);
//
//                // Auth için kullanıcı adı ve şifreyi otomatik girme (önemli!)
//                profile.setPreference("signon.autologin.proxy", true);
//                profile.setPreference("network.proxy.username", "linkinqark1");
//                profile.setPreference("network.proxy.password", "sPjpZ4Svw5");
//
//                // Auth popup çıkmasın
//                profile.setPreference("network.automatic-ntlm-auth.allow-non-fqdn", true);
//                profile.setPreference("network.negotiate-auth.allow-non-fqdn", true);
//                profile.setPreference("network.http.phishy-userpass-length", 255);
//
//                FirefoxOptions options = new FirefoxOptions();
//                options.setProfile(profile);
//
//                // Firefox başlat
//                driver = new FirefoxDriver(options);
//            }
//
//            return driver;
//        }
//
//        public static void closeDriver() {
//            if (driver != null) {
//                driver.quit();
//                driver = null;
//            }
//        }
//    }
//
//
