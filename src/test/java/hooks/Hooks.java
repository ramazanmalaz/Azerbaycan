package hooks;


import org.junit.Before;

public class Hooks {


    @Before
    public void setUp() {
//        // 1. Türkiye proxy IP ve portu (güncel çalışır örnek)
//        String proxyAddress = "185.153.179.225:8080";
//
//        // 2. Proxy ayarlarını yapılandır
//        Proxy proxy = new Proxy();
//        proxy.setHttpProxy(proxyAddress);
//        proxy.setSslProxy(proxyAddress);
//
//        // 3. Chrome seçenekleri oluştur
//        ChromeOptions options = new ChromeOptions();
//        options.setProxy(proxy);
//        options.addArguments("--start-maximized");
//
//        // 4. WebDriver başlat
//        ChromeDriver driver = new ChromeDriver(options);
    }


//    @After
//    public void tearDownScenarios(Scenario scenario) {
//        //System.out.println("After Metotu");
//        if (scenario.isFailed()) {
//            byte[] failedScreenshot = (byte[]) ((TakesScreenshot) Driver.get()).getScreenshotAs(OutputType.BYTES);
//
//            scenario.attach(failedScreenshot, "image/png", "failed_scenario_" + scenario.getName());
//            Driver.closeDriver();
//        }
//
//    }
}
