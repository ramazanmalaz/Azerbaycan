package com.sites.step_def.Kadioglu;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import com.sites.pages.*;
import com.sites.step_def.*;
import com.sites.step_def.ExcelTool.DovizExcelConverter;
import com.sites.step_def.ExcelTool.ExcelExporter;
import com.sites.step_def.Services_ai.DeepSeekClient;
import com.sites.step_def.Trendyol.TrendyolStepDef;
import com.sites.step_def.Xml_Helpers.XmlDownloader;
import com.sites.step_def.Xml_Helpers.XmlDownloader2;
import com.sites.step_def.Xml_Helpers.XmlFileHelper;
import com.sites.utilities.BrowserUtilities;
import com.sites.utilities.ConfigReader;
import com.sites.utilities.Driver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;


public class KadioStepDef {

    static ETaxesPage eTaxesPage = new ETaxesPage();
    BasePage basePage = new BasePage();

    KadiogluPage kadiogluPage = new KadiogluPage();

    String XMLurl = "";

    String ip = "";

    private String extractIpFromHtml(String html) {
        // <pre> ile </pre> arasındaki içeriği çekmek için regex
        Pattern pattern = Pattern.compile("<pre[^>]*>(.*?)</pre>", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(html);

        if (matcher.find()) {
            return matcher.group(1).trim();  // sadece IP adresi kısmını döndürür
        }

        return null;
    }

    @Then("ip Test")
    public void ip_Test() {


//        System.out.println("IP Adresi: " + Driver.get().getPageSource());

        ip = Driver.get().getPageSource();
        ip = extractIpFromHtml(ip);
        System.out.println("ip : " + ip);

    }


    @When("log in to Kadio site")
    public void log_in_to_Kadio() throws InterruptedException {


        BrowserUtilities.waitUntilPageLoaded();
        String url = "Kadio";

        String cari = "Cari" + url;
        System.out.println(cari);
        BrowserUtilities.staticWait(1);

        cari = ConfigReader.get(cari);
        kadiogluPage.CariHesapKodio.sendKeys(cari);


        String user = "User" + url;
        System.out.println(user);
        BrowserUtilities.staticWait(1);

        user = ConfigReader.get(user);
        kadiogluPage.UserNameKadio.sendKeys(user);


        //       BrowserUtilities.explicitlyWaitVisible( oksitPage.userPassW);
        String pass = "Pass" + url;
        System.out.println(pass);
        String pass1 = ConfigReader.get(pass);
        kadiogluPage.PassKadio.sendKeys(pass1);
        kadiogluPage.GirisKaido.click();


        BrowserUtilities.staticWait(10);

        try {
            kadiogluPage.BugunTekrarGosterme.click();
//        }catch (NoSuchElementException | ElementNotInteractableException e){
//
//            System.out.println("Pop cıkmadı");

        } catch (Exception e) {
            System.out.println("Pop cıkmadı");
        }
    }


    @Then("navigate xml page")
    public void navigate_xml_page() throws InterruptedException {
        BrowserUtilities.waitUntilPageLoaded();
//        kadiogluPage.XMLserviceGit.click();
//        BrowserUtilities.waitUntilPageLoaded();


        kadiogluPage.MusteriHizmetleri.click();

        kadiogluPage.xmlServiseAltBaslik.click();

        BrowserUtilities.waitUntilPageLoaded();

        if (kadiogluPage.Ip2gir.getAttribute("value").equalsIgnoreCase(ip)) {

            System.out.println("Sistemdeki ip adresi : " + kadiogluPage.Ip2gir.getAttribute("value"));

            System.out.println();
            System.out.println("Gecerli ip adresim : " + ip);

            System.err.println("ip adresim kayıtlı");
        } else {

            System.out.println("Sistemdeki ip adresi : " + kadiogluPage.Ip2gir.getAttribute("value"));

            System.out.println();
            System.out.println("Gecerli ip adresim : " + ip);

            try {
                if (!(kadiogluPage.DegisiklikYapilamazMesaji.isDisplayed())) {

                    System.out.println();
                    BrowserUtilities.scrollToElement(kadiogluPage.xmlURL);
                    XMLurl = BrowserUtilities.getElementValue(kadiogluPage.xmlURL);

                    System.out.println(XMLurl);

                    basePage.navigateUrl(XMLurl);


//                        System.err.println("ip adreseim kayıtlı değil.");
//                        kadiogluPage.Ip2gir.clear();
//                        kadiogluPage.Ip2gir.sendKeys(ip);
//
//                        String value = BrowserUtilities.getElementValue(kadiogluPage.Ip2gir);
//                        if (value.equalsIgnoreCase(ip)) {
//                            System.out.println("ip yazıldı");
//                        } else {
//                            System.out.println("ip sisteme yazılamdı");
//                        }
//                        kadiogluPage.KaydetGuncelleButton.click();
                } else {
                    System.out.println("sistemde ip adresi değiştirme süresi dolmadı : " + kadiogluPage.DegisiklikYapilamazMesaji.getText());
                }
            } catch (NoSuchElementException e) {
                System.out.println("islem yapılamz mesajı gorunmuyor ! ");

                if (kadiogluPage.Ip2gir.getAttribute("value").equalsIgnoreCase(ip)) {
                    System.out.println("İp aresi sistemde kayıtlı");
                }else{

//                System.err.println("ip adreseim kayıtlı değil.");
                kadiogluPage.Ip2gir.clear();
                kadiogluPage.Ip2gir.sendKeys(ip);

                String value = BrowserUtilities.getElementValue(kadiogluPage.Ip2gir);
                if (value.equalsIgnoreCase(ip)) {
                    System.out.println("ip yazıldı");
                } else {
                    System.out.println("ip sisteme yazılamdı");
                }
                kadiogluPage.KaydetGuncelleButton.click();

                }
            }
//                        System.err.println("ip adreseim kayıtlı değil.");
//                        kadiogluPage.Ip2gir.clear();
//                        kadiogluPage.Ip2gir.sendKeys(ip);
//
//                        String value = BrowserUtilities.getElementValue(kadiogluPage.Ip2gir);
//                        if (value.equalsIgnoreCase(ip)) {
//                            System.out.println("ip yazıldı");
//                        } else {
//                            System.out.println("ip sisteme yazılamdı");
//                        }
//                        kadiogluPage.KaydetGuncelleButton.click();
        }
        BrowserUtilities.scrollToElement(kadiogluPage.xmlURL);
        XMLurl = BrowserUtilities.getElementValue(kadiogluPage.xmlURL);

        System.out.println(XMLurl);

        BrowserUtilities.staticWait(3);
    }

    @Then("Kadioglu data save xml")
    public void Kadioglu_data_save_xml() throws IOException {


       
//        String xmlUrl = ConfigReader.get("KadioXmlUrl");
        String branchName = "Kadioglu"; // Buradan değiştirilebilir
        Path desktop = DesktopPathResolver.getDesktopDirectory();
        Path outputDirPath = desktop.resolve("excelFile");
        Files.createDirectories(outputDirPath);

// Eğer String istiyorsan:
        String outputDir = outputDirPath.toString();

//        String outputDir = "C:\\Users\\Yns\\Desktop\\excelFile"; // Çıktı klasörü (Windows örnek)
        try {
            XmlDownloader downloader = new XmlDownloader();
            String xmlContent = downloader.downloadXml(ConfigReader.get("KadioXmlUrl"));

            XmlFetcherKadioglu fetcher = new XmlFetcherKadioglu();
            List<ProductInfo> products = fetcher.fetch(xmlContent, branchName);

            ExcelExporter exporter = new ExcelExporter();
            String outPutName = exporter.export(products, outputDir, branchName);

            System.out.println("Excel export tamamlandı: " + branchName);


            System.out.println("");
            System.out.println("Excel export tamamlandı: " + branchName);
            System.out.println("Exporter döndürdü (adı/yol): " + outPutName);

            DovizExcelConverter dec = new DovizExcelConverter();

            Path exportDir = Paths.get(outputDir);                 // export'a verdiğin klasör
            Path inputPath = Paths.get(outPutName);                // exporter sadece isim döndürdüyse nispi olur
            if (!inputPath.isAbsolute()) {                         // nispi ise, klasörle birleştir
                inputPath = exportDir.resolve(outPutName);
            }
            inputPath = inputPath.toAbsolutePath().normalize();
            System.out.println("INPUT FILE  → " + inputPath);


            Path outputDirPath2 = desktop.resolve("LastExcelFile");
            Files.createDirectories(outputDirPath2);
            String output3 = outputDirPath2.toString();
            System.out.println(output3);

            dec.convertExcelWithFx(String.valueOf(inputPath), output3);

        } catch (Exception e) {
            e.printStackTrace();
        }
//
//        BrowserUtilities.staticWait(10);
//        BrowserUtilities.waitUntilPageLoaded();
//        String XMLurl=ConfigReader.get("OksiteXML");
//
//
//
//        List<ProductInfo> urunler = OksitSeleniumXMLParser.loadViaSelenium(XMLurl);
//
//        System.out.println("Sonuc ");
//        for (ProductInfo p : urunler) {
//            System.out.println(p);
//        }
    }


    @And("save all data from the XML to Excel for Kadioglu")
    public void save_all_data_from_the_XML_to_Excel_for_Kadioglu() {
        XMLurl = "http://www.bilgisayarim.com.tr/xml?clientcode=31361&username=admin&password=TABK9P6S";
        String xmlUrl = XMLurl;
        String branchName = "Kadioglu"; // Buradan değiştirilebilir
        Path desktop = DesktopPathResolver.getDesktopDirectory();
        Path outputDirPath = desktop.resolve("excelFileFull");
//        Files.createDirectories(outputDirPath);



// Eğer String istiyorsan:

        String outputDir = outputDirPath.toString();

        String url = XMLurl;

        try {
//            String XMLurl = "http://www.bilgisayarim.com.tr/xml?clientcode=31361&username=admin&password=TABK9P6S";
//            String branchName = "Kadioglu";
//            Path desktop = Path.of(System.getProperty("user.home"), "Desktop");
//            Path outputDirPath = desktop.resolve("excelFile");
            Files.createDirectories(outputDirPath);
//            String outputDir = outputDirPath.toString();

            XmlDownloader2 downloader = new XmlDownloader2();
            System.out.println("Downloading XML from: " + XMLurl);
            String body = downloader.downloadXml2(XMLurl);
            System.out.println("Downloaded length: " + (body == null ? 0 : body.length()));

            // write body to temp and ensure parseable
            Path tmp = XmlFileHelper.writeStringToTempFile(body);
            System.out.println("Temp written: " + tmp.toAbsolutePath());
            Path usable = XmlFileHelper.ensureStaxParsable(tmp);
            System.out.println("Usable xml file: " + usable.toAbsolutePath());

            // debug: print snippet (ilk 1500 char) to confirm structure
            String snippet = Files.readString(usable);
            System.out.println("=== XML SNIPPET START ===");
            System.out.println(snippet.length() > 1500 ? snippet.substring(0, 1500) : snippet);
            System.out.println("=== XML SNIPPET END ===");

            // detect product tag
            String productTag = ProductTagDetector.detectProductTag(usable);
            System.out.println("Detected product tag: " + productTag);

            if (productTag == null) {
                // fallback attempt
                String[] fallbacks = {"Urun", "urun", "item", "product", "Product"};
                for (String f : fallbacks) {
                    System.out.println("Trying fallback tag: " + f);
                    List<String> testHeader = StaxHeaderCollector.collectHeaders(usable, f);
                    if (!testHeader.isEmpty()) {
                        productTag = f;
                        break;
                    }
                }
            }

            if (productTag == null) {
                System.err.println("Unable to detect product tag. Aborting.");
                return;
            }

            // collect headers
            List<String> headers = StaxHeaderCollector.collectHeaders(usable, productTag);
            System.out.println("Headers found: " + headers.size());
            headers.forEach(h -> System.out.println(" - " + h));

            if (headers.isEmpty()) {
                System.err.println("No headers found. Aborting.");
                return;
            }

            // export
            Path out = StaxToXlsxExporter.export(usable, headers, productTag, outputDir);
            System.out.println("Excel exported to: " + out.toAbsolutePath());

        } catch (Exception ex) {
            ex.printStackTrace();
        }

    }


    @Then("Test2")
    public void Test2() throws Exception {

//        String path = "C:\\Users\\Yns\\Downloads\\xml_products_20250921_022825.xlsx";
//        int urlCol = 28;      // URL'lerin olduğu sütun (A -> 0)
//        int imageCol = 45;    // Resmin ekleneceği sütun (B -> 1)
//        int startRow = 1;    // başlık varsa 1 (ilk veri satırı)
//        int timeoutMs = 10000;
//
//        ExcelImageInserter eii=new ExcelImageInserter();
//        eii.insertImages(path, urlCol, imageCol, startRow, timeoutMs);


        //sk-6597db1442c54bf7be3f54a91fc5b51d

        //sk-0426e26fc05344fab7f1be4c04caec87


//            if (key == null) throw new IllegalStateException("Set DEEPSEEK_API_KEY env var first");
//            DeepSeekClient client = new DeepSeekClient(key, "https://api.deepseek.com");
//            String model = "deepseek-chat"; // veya "deepseek-reasoner"
//            String prompt = "Merhaba, bana 3 maddede Java'da try-with-resources nasıl çalışır açıkla.";
//            String answer = client.sendTextAndGetString(model, prompt);
//            System.out.println("Cevap: " + answer);

        String key = getDeepSeekKey();
        DeepSeekClient client = new DeepSeekClient(key, "https://api.deepseek.com");
        String model = "deepseek-chat";
        String prompt = "Merhaba, bana 3 maddede Java'da try-with-resources nasıl çalışır açıkla.";
        String answer = client.sendTextAndGetString(model, prompt);
        System.out.println("Cevap: " + answer);


    }


    @Then("Test3")
    public void Test3() throws Exception {
        TrendyolStepDef trendyolStepDef = new TrendyolStepDef();
        String userHome = System.getProperty("user.home");
        // Downloads klasörüne yol oluştur
        Path downloadPath = Paths.get(userHome, "Downloads", "2110-17bin ürün-gemini denetlemeden geçecek-pttavm.xlsx");
        String path = downloadPath.toString();
        BrowserUtilities.waitUntilPageLoaded();
        basePage.navigateUrl(ConfigReader.get("GeminiUrl"));

        KadiogluPage kadiogluPage=new KadiogluPage();


        int responceListSayac=1;
        String baslik = "Ürün Adı";
        int sayac = 1550;
        int satirSayisi = sayac + 50;
//        try {
//            satirSayisi = TrendyolStepDef.sayilariSay(path, baslik);
//            System.out.println("\"" + baslik + "\" başlığı altındaki dolu satır sayısı: " + satirSayisi);
//        } catch (IOException e) {
//            System.err.println("Dosya okuma hatası: " + e.getMessage());
//        }
        trendyolStepDef.addWordIfNotExists(path, 1, "Information");
        trendyolStepDef.addWordIfNotExists(path, 1, "Gemini Cevaplar");
        trendyolStepDef.addWordIfNotExists(path, 1, "Gemini Acıklama");


        String StartbaslikCheck="Gemini Cevaplar";
        int strt1=0;
        int strt2=0;

        try {
            strt1 = trendyolStepDef.satirSayisiSonDoluyaKadar(path, StartbaslikCheck);
            System.out.println( StartbaslikCheck + "\" başlığı altındaki dolu satır sayısı: " + strt1 );
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }
        StartbaslikCheck="Information";
        try {
            strt2 = trendyolStepDef.satirSayisiSonDoluyaKadar(path, StartbaslikCheck);
            System.out.println( StartbaslikCheck + "\" başlığı altındaki dolu satır sayısı: " + strt1 );
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }



        //ürün baslangıc
         sayac = Math.max(strt1, strt2)+1;
         satirSayisi = sayac + 2;
        try {
            satirSayisi = trendyolStepDef.sayilariSay(path, baslik);
            System.out.println("\"" + baslik + "\" başlığı altındaki dolu satır sayısı: " + satirSayisi);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }
        int sayac2 = 0;

        final String API_KEY3= ConfigReader.get("GeminiYnsss03");
        final String API_KEY2 = ConfigReader.get("GeminiUnicorn5");
        final String API_KEY = ConfigReader.get("GeminiYns23");;

        System.out.println("sayac : " + sayac);
        System.out.println("satirSayisi : " + satirSayisi);
       while (sayac < satirSayisi+1) {
//
//            basePage.openHomePage("TrendyolUrunEkle2");
//            BrowserUtilities.waitUntilPageLoaded();
//        }

           // --- okuma
           // String ManufacturerCode = readByHeader(path, "Manufacturer Code", sayac);

           // --- yazma
           //  trendyolStepDef.writeByHeader(path, "Information", sayac, "the product has been added before");

           System.err.println("-------------------------------------------------------------------------------");
           System.err.println("-------------------------------------------------------------------------------");
           System.out.println("işlem yapılan satır : "+sayac);
           String Metin1 = trendyolStepDef.readByHeader(path, "KADIOĞLU", sayac);
//           System.out.println(trendyolStepDef.readByHeader(path, "Kadı", sayac));

//           String Metin2 = trendyolStepDef.readAdjacentByHeader(path, "Kadı", sayac);
//           System.out.println(trendyolStepDef.readAdjacentByHeader(path, "Kadı", sayac));

           String Metin3 = trendyolStepDef.readByHeader(path, "Ürün Adı", sayac);
//           System.out.println(trendyolStepDef.readByHeader(path, "Ürün Adı", sayac));

//           String Metin4 = trendyolStepDef.readAdjacentByHeader(path, "Ürün Adı", sayac);
//           System.out.println(trendyolStepDef.readAdjacentByHeader(path, "Ürün Adı", sayac));


           String SoruMetni1 = "senin bir şitkerin satınalma sorumlusu gibi davranmanı istiyorum\n" +
                   "\n" +
                   "sana verilen ürünlerin benzer isimlerde iki farklı siteden alınmıs fiyat ve listeleri var?\n" +
                   "\n" +
                   "sunu ögrenmek istiyorum bu iki üründe de aynı ürün mü?\n" +
                   "\n" +
                   "biri (soldaki ürün isimleri)\n" +
                   "\n" +
                   "https://www.bilgisayarim.com.tr/default.aspx\n" +
                   "\n" +
                   "digeri (sağdaki ürün isimleri)\n" +
                   "\n" +
                   "TRENDYOL sitesinden alındı.\n" +
                   "\n" +
                   "ürünlerin\n" +
                   "\n" +
                   "* barkod numaralarını\n" +
                   "\n" +
                   "* ya da EAN numaralarını bu yukarda verdiğim stilerde  ve ikini olarak google aracılıgı ile baska sitelerden de aratarak öğren\n" +
                   "url lerdeki görselleri de incele"+
                   "\n" +
                   "bu aynı satırdaki iki ürünün aynı olup olmadıgını öğrenmek\n" +
                   "\n" +
                   "EAN numarası ve aynı zamanda  görsellerinde bakarak birerbir aynı öı numa karar vermen gerekiyor" +
                   "\n" +
                   "Seri numarası, marka ve model bilgileri de aynı olmak zorunda muadil bir ürün aynı yazmak zarara sebep olur"+
                   "\n" +
                   " bundan %100 eminsen 'Ayni' diye kısa cevap ver baska bir cevap verme" +

                   "\n" +
                   "eger değilse önce 'Farkli' de sonra da alt satırda neden aynı olmadığını acıkla " +
                   "\n" +
                   "eger yeterli veri bulamadıysan 'yeterli veri bulunamadı' de ve alt satırda bu işlemle alakalı bulabildiğin verileri Acıkla" +
                   "\n" +
                   "\n" +
                   "\n" +
                   "burda onemli olan kesin ve net bir liste olusturmak ?\n" +
                   "\n" +
                   "son kontrol makamı ve denetci olmanı istediğim için hassas davranmam acele etmeden detaylı inceleme yaparak kesin net ve dogru bilgi vermen cok önemli";



           //(veya https://www.oksid.com.tr ya da https://www.oksid.com.tr/ buraya Oksid bileşime ait olan ve tr ip'si ile girilen oksid.com.tr)
           String SoruMetnix=
                   "\"Rol: Bir şirketin satınalma sorumlusu gibi davran. Sana iki ürün verilecek (soldaki ürün = kaynağı: bilgisayarim.com.tr  soldaki ürün = kaynağı: https://www.bilgisayarim.com.tr/default.aspx " +"\n" +
                           "                    , "+
                           "\n"+" sağdaki ürün = kaynağı: ptt avm, https://www.pttavm.com/. Amacın: bu iki satırdaki ürünlerin GERÇEKTEN aynı ürün olup olmadığını kesin ve net şekilde belirlemek. Cevap formatı ve adımlar aşağıdaki gibidir.\n" +
                           "\n" +
                   "Gereksinimler / Adımlar:\n" +
                   "1) Her iki ürün için şu bilgileri web üzerinden topla: ürün başlığı, üretici (brand), model / MPN / parça numarası, EAN/UPC/barkod, teknik özellikler (port sayısı, port hızları, PoE tipi ve toplam PoE gücü (ör. 102W), uplink tipi), ve ürün görselleri (ürünün ön, arka ve etiket/sticker görselleri).\n" +
                   "2) Görselleri de kullanarak (gerekirse ters görsel arama) etiket/port düzeni ve kutu/etiket üzerindeki model/barkod bilgilerini kontrol et.\n" +
                   "3) Değerlendirme mantığı:\n" +
                   "   - Eğer EAN/UPC/Barkod aynı ise: kesinlikle 'Ayni'.\n" +
                   "   - EAN yoksa ama üretici + MPN/model aynı ve teknik özellikler birebir aynı, görseller eşleşiyorsa: 'Ayni'.\n" +
                   "   - Eğer model/MPN farklı veya teknik özelliklerde tutarsızlık varsa: 'Farkli'.\n" +
                   "   - Eğer gerekli bilgilerin çoğunu bulamazsan: 'yeterli veri bulunamadı'.\n" +
                   "4) Seri numarasının (SN) aynı olması **gerekmez**; SN genelde birim bazlıdır, bu yüzden SN eşleşmesi kriter yapma.\n" +
                   "5) Her iddianın yanına **kaynak URL** ekle (en az 2 farklı güvenilir kaynak — üretici sitesi ve bir perakendeci veya GS1/benzeri).\n" +
                   "6) Kısa cevap **sadece** bir satır olmalı: 'Ayni' veya 'Farkli' veya 'yeterli veri bulunamadı'. Sonrasında alt satırda ayrıntılı delilleri, bulunan EAN/MPN/özellikleri ve kaynak URL'leri listele.\n" +
                   "\n" +
                   "Çıktı formatı örneği:\n" +
                   "Tek satır: Ayni\n" +
                   "Alt satır (detay): \n" +
                   "- Sol ürün: [başlık], EAN: xxx, MPN: yyy, özellikler: ...\n" +
                   "- Sağ ürün: [başlık], EAN: xxx, MPN: yyy, özellikler: ...\n" +
                   "- Karşılaştırma sonucu ve nedenleri (ör. EAN eşleşti / PoE watt farkı var vb)\n" +
                   "- Kaynaklar: 1) https://..., 2) https://...\n" +
                   "\n" +
                   "Not: Sonuçta kesin ve denetlenebilir bir liste istiyorum; bütün iddialar için kaynak/URL göster. Cevabı Türkçe ver.\"\n";

           String SoruMetni2 = Metin1 + " "  + "\n " + Metin3 + " "  ;
           String SoruMetni = SoruMetnix +"\n"+ SoruMetni2;


           Thread.sleep(500);
//            kadiogluPage.GeminiText2.sendKeys(SoruMetni);

           Thread.sleep(500);
//            kadiogluPage.GeminiSend.click();

           WebElement inputArea = Driver.get().findElement(By.xpath("//div[contains(@class, 'ql-editor') and contains(@class, 'textarea')]"));
           try {
               BrowserUtilities.explicitlyWaitVisible(inputArea);
           }catch (Exception e){}
           inputArea.click();

           StringSelection selection = new StringSelection(SoruMetni);
           Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);

           Actions actions = new Actions(Driver.get());
           actions.keyDown(Keys.CONTROL).sendKeys("v").keyUp(Keys.CONTROL).perform();
           BrowserUtilities.staticWait(1);
           try {
               BrowserUtilities.explicitlyWaitVisible(kadiogluPage.GeminiSend);
           }catch (Exception ae){}
           try {
               BrowserUtilities.explicitlyWaitClickable(kadiogluPage.GeminiSend);
           }catch (Exception aef){}

           BrowserUtilities.staticWait(3);
           WebElement element = Driver.get().findElement(By.xpath("//button[.//mat-icon[@fonticon='send']]"));
           JavascriptExecutor js = (JavascriptExecutor) Driver.get();
           js.executeScript("arguments[0].click();", element);


           BrowserUtilities.staticWait(30);


           responceListSayac=kadiogluPage.GeminiResponse.size()-1;
           BrowserUtilities.explicitlyWaitVisible(kadiogluPage.GeminiResponse.get(responceListSayac));
           BrowserUtilities.scrollToElement(kadiogluPage.GeminiResponse.get(responceListSayac));

           String cevap2 =kadiogluPage.GeminiResponse.get(responceListSayac).getText();

//           System.out.println(SoruMetni);
           String cevap="";
           boolean geminiCheck=false;
//           try {cevap = GeminiClient.askGemini(SoruMetni, API_KEY3);
//           }catch (Exception a){
//               geminiCheck=true;
//               System.err.println("----------------------------------------------------------------" );
//               System.out.println(a);
//               System.err.println("Gemini HATA VERDİ"                   );
//               System.err.println("----------------------------------------------------------------" );
//           }
//
//           if(geminiCheck){
//               try {
//                   cevap = GeminiClient.askGemini(SoruMetni, API_KEY2);
//               }catch (Exception ae){
//                   geminiCheck=false;
//                   System.err.println("----------------------------------------------------------------" );
//                   System.out.println(ae);
//                   System.err.println("Gemini HATA VERDİ"                   );
//                   System.err.println("----------------------------------------------------------------" );
//               }
//           }
//           if(!geminiCheck){
//               cevap = GeminiClient.askGemini(SoruMetni, API_KEY);
//
//           }

           System.err.println("---------------------------------------------------");
           System.err.println("---------------------------------------------------");
//        String cevap = askGemini("EAN numarası ve görsellerine bakarak birerbir aynı iste 'Ayni' diye kısa cevap ver bska bir cevap verme");

           // Alt satıra geçiş kontrolü
           boolean writeExplanationForSame = false; // true yaparsan "Ayni" olsa bile açıklama varsa Gemini Acıklama'ya yazılır

// cevap değişkeni: modelin döndürdüğü tam metin (tek satır veya birden fazla satır)
//           System.out.println("Model yanıtı:\n" + cevap);


// Alt satıra geçiş kontrolü (ilk satır result, kalan açıklama)
           String[] satirlar = cevap2.split("\n", 2);
           String result = satirlar[0].trim();
           String aciklama = (satirlar.length > 1) ? satirlar[1].trim() : "";

// Normalize et (Türkçe/İng) -> yalnızca beklenen değerlere karşı kontrol
           String resultNorm = result.replaceAll("\\s+", " ").trim(); // fazla boşlukları temizle

// Durum kontrolü ve sonuçların kaydedilmesi
           if (resultNorm.equalsIgnoreCase("Ayni") || resultNorm.equalsIgnoreCase("Aynı")) {
               System.out.println("Result: Ayni");
               if (!aciklama.isEmpty()) {
                   System.out.println("Açıklama (opsiyonel): " + aciklama);
               } else {
                   System.out.println("Açıklama: Fark yok");
               }

               // Excel'e yazma
               trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Ayni");
               // "Ayni" için açıklamayı yazmak isteğe bağlı
               if (writeExplanationForSame && !aciklama.isEmpty()) {
                   trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, aciklama);
               }

           } else if (resultNorm.equalsIgnoreCase("Farkli") || resultNorm.equalsIgnoreCase("Farklı")) {
               System.out.println("Result: Farkli");
               System.out.println("Açıklama: " + aciklama);

               // Excel'e yazma
               trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Farkli");
               // Farkli ise açıklama varsa yaz
               if (!aciklama.isEmpty()) {
                   trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, aciklama);
               }

           } else if (resultNorm.equalsIgnoreCase("Yeterli veri bulunamadı") ||
                   resultNorm.equalsIgnoreCase("yeterli veri bulunamadi") ||
                   resultNorm.equalsIgnoreCase("Yeterli veri bulunamadı.")) {

               System.out.println("Result: Yeterli veri bulunamadı");
               System.out.println("Açıklama: " + aciklama);

               // Excel'e yazma
               trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Yeterli veri bulunamadı");
               if (!aciklama.isEmpty()) {
                   trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, aciklama);
               }

           } else {
               // Beklenmeyen durum: model farklı bir şey döndürdü
               System.out.println("Sonuç: Beklenmeyen durum -> '" + result + "'");
               if (!aciklama.isEmpty()) {
                   System.out.println("Açıklama: " + aciklama);
               }

               // Excel'e uyarı yaz
               trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Beklenmeyen durum");
               // Eğer model açıklama vermişse kaydet
               if (!aciklama.isEmpty()) {
                   trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, aciklama);
               } else {
                   trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, "Model beklenmeyen çıktı verdi: " +"/n"+ result);
               }
           }


           //---------------------------------------------------------------------------------
//           String[] satirlar = cevap.split("\n", 2);
//           String result = satirlar[0].trim();
//           String aciklama = (satirlar.length > 1) ? satirlar[1].trim() : "";
//
//           // Durum kontrolü ve sonuçların kaydedilmesi
//           if (result.equalsIgnoreCase("Ayni")) {
//               System.out.println("Result: " + result);
//               System.out.println("Açıklama: Fark yok");
//           } else if (result.equalsIgnoreCase("Farkli")) {
//               System.out.println("Result: " + result);
//               System.out.println("Açıklama: " + aciklama);
//           } else if (result.equalsIgnoreCase("Yeterli veri bulunamadı")) {
//               System.out.println("Result: " + result);
//               System.out.println("Açıklama: " + aciklama);
//           } else {
//               System.out.println("Sonuç: Beklenmeyen durum");
//           }
//
//           trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, result);
//
//           if (!(result.equalsIgnoreCase("Ayni"))) {
//               trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, aciklama);
//           }

            sayac++;
           System.err.println("-------------------------------------------------------------------------------");
           System.err.println("-------------------------------------------------------------------------------");
       }
    }


    // Örnek amaçlı, gerçek uygulamada bu fonksiyon farklı bir şekilde çalışabilir
//    public static String askGemini(String soruMetni) {
//        // Burada AI modelinden alınan cevabı simüle ediyoruz
//        return "Ayni\nÜrünler birebir aynı";
//    }


    private static String getDeepSeekKey() {
        // 1) environment variable
        String key = System.getenv("DEEPSEEK_API_KEY");
        if (key != null && !key.isBlank()) {
            // varlığını doğrulamak için maskeli bilgi döndürebilirsiniz (ama gerçek değeri LOG'a yazmayın)
            System.out.println("DEEPSEEK_API_KEY found in environment (length=" + key.length() + ")");
            return key.trim();
        }

        // 2) JVM system property (-DDEEPSEEK_API_KEY=...)
        key = System.getProperty("DEEPSEEK_API_KEY");
        if (key != null && !key.isBlank()) {
            System.out.println("DEEPSEEK_API_KEY found in system properties (length=" + key.length() + ")");
            return key.trim();
        }

        // 3) Opsiyonel fallback: dosyadan oku. Dosya yolu env var ile verilebilir: DEEPSEEK_KEY_FILE
        String keyFilePath = System.getenv("DEEPSEEK_KEY_FILE");
        if (keyFilePath == null || keyFilePath.isBlank()) {
            keyFilePath = Paths.get(System.getProperty("user.home"), ".deepseek", "key").toString();
        }
        Path p = Paths.get(keyFilePath);
        try {
            if (Files.exists(p)) {
                String fileKey = Files.readString(p).trim();
                if (!fileKey.isBlank()) {
                    System.out.println("DEEPSEEK_API_KEY found in key file (path=" + p.toString() + ", length=" + fileKey.length() + ")");
                    return fileKey;
                }
            }
        } catch (Exception e) {
            System.out.println("Warning: cannot read key file: " + p.toString() + " -> " + e.getMessage());
        }

        // Hiçbiri yok -> yardımcı, eyleme geçirilebilecek hata mesajı
        throw new IllegalStateException(
                "DEEPSEEK API key is not set. Set an environment variable DEEPSEEK_API_KEY or pass -DDEEPSEEK_API_KEY=... " +
                        "or set DEEPSEEK_KEY_FILE to a file containing the key. (Do NOT hard-code API keys into source.)"
        );

    }



}

