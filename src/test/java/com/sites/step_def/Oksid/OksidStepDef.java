package com.sites.step_def.Oksid;
import com.sites.pages.BasePage;
import com.sites.pages.ETaxesPage;
import com.sites.pages.OksitPage;
import com.sites.step_def.*;
import com.sites.step_def.ExcelTool.DovizExcelConverter;
import com.sites.step_def.ExcelTool.ExcelExporter;
import com.sites.step_def.Xml_Helpers.XmlDownloader;
import com.sites.step_def.Xml_Helpers.XmlDownloader3;
import com.sites.step_def.Xml_Helpers.XmlFileHelper;
import com.sites.utilities.BrowserUtilities;
import com.sites.utilities.ConfigReader;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;


public class OksidStepDef {

    static ETaxesPage eTaxesPage = new ETaxesPage();
    BasePage basePage = new BasePage();
    OksitPage oksitPage = new OksitPage();

    @Given("navigate to {string} website")
    public void navigate_to_website(String url) throws InterruptedException {
        eTaxesPage.openHomePage(url);
        BrowserUtilities.staticWait(1);
    }

    @When("log in to {string} site1")
    public void log_in_to_site1(String url) throws InterruptedException {


        BrowserUtilities.staticWait(20);
        try {
            BrowserUtilities.staticWait(5);
            BrowserUtilities.clickButtonWithJS(oksitPage.TuruBitir);
            oksitPage.TuruBitir.click();

        } catch (Exception e) {
            System.out.println(e);
            System.out.println("Turu bitir yazısı görünür değil");
        }
        BrowserUtilities.staticWait(5);
        //BrowserUtilities.explicitlyWaitVisible(OksitPage.BayiGirisi);


        try {
            BrowserUtilities.staticWait(20);
            oksitPage.BayiGirisi.click();

        } catch (Exception e) {
            System.out.println(e);
            BrowserUtilities.staticWait(5);
            System.out.println("BayiGirisi de görünür değil");


            String user = "User" + url;

            System.out.println(user);


            BrowserUtilities.staticWait(10);
//        BrowserUtilities.explicitlyWaitVisible(OksitPage.userNameOksit);
            String user1 = ConfigReader.get(user);
            oksitPage.userNameOksit.sendKeys(user1);


            //       BrowserUtilities.explicitlyWaitVisible( oksitPage.userPassW);

            String pass = "Pass" + url;

            System.out.println(pass);


            String pass1 = ConfigReader.get(pass);
            oksitPage.userPassOksit.sendKeys(pass1);

//        BrowserUtilities.explicitlyWaitVisible( oksitPage.DogrulamaKodu);
//        String kod= oksitPage.DogrulamaKodu.getText();
//        System.out.println("kod : " +kod);
//
//
//        Driver.get().get("http://ip-api.com/json");
//        WebElement body = Driver.get().findElement(By.tagName("body"));
//        String bodyText = body.getText();
//
//        System.out.println("IP Konum Cevabı:\n" + bodyText);

            // Türkiye kontrolü
//        assertTrue(bodyText.contains("\"country\":\"Turkey\""), "Dikkat! IP Türkiye değil!");
        }

    }


    @Then("Oksit data save xml")
    public void Oksit_data_save_xml() throws IOException {

        String xmlUrl = "https://www.oksid.com.tr/services/bayixmlgenel.php?key=d948853d-9dd4-dd91-0616-310e545570f5&p=ideasoft&d=1";
        String branchName = "Oksit"; // Buradan değiştirilebilir
//        String outputDir = "C:\\Users\\Yns\\Desktop\\excelFile"; // Çıktı klasörü (Windows örnek)
        Path desktop = DesktopPathResolver.getDesktopDirectory();
        Path outputDirPath = desktop.resolve("excelFile");
        Files.createDirectories(outputDirPath);



// Eğer String istiyorsan:
        String outputDir = outputDirPath.toString();


        try {
            XmlDownloader downloader = new XmlDownloader();
            String xmlContent = downloader.downloadXml(xmlUrl);

            ProductInfoParser parser = new ProductInfoParser();
            List<ProductInfo> products = parser.parse(xmlContent);

            ExcelExporter exporter = new ExcelExporter();
            String outPutName=exporter.export(products, outputDir, branchName);

            System.out.println("");
            System.out.println("Excel export tamamlandı: " + branchName);
            System.out.println("Exporter döndürdü (adı/yol): " + outPutName);

            System.out.println("Oksit bayi xml inden veri indirilip excel'e dönüştürme işlemi tamamlandı.");
            System.out.println("--------------------------------------------------------------------------------");
            System.out.println("--------------------------------------------------------------------------------");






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
            String output3=outputDirPath2.toString();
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


     outputDir = outputDirPath.toString();

    }





    @And("save all data from the XML to Excel for Oksid")
    public void save_all_data_from_the_XML_to_Excel_for_Oksid() throws Exception {

        String XMLurl= ConfigReader.get("OksiteXmlFull");
        Path desktop = DesktopPathResolver.getDesktopDirectory();

        Path outputDir = desktop.resolve("excelFileFull");

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date());
        String outputName = "OksidFull" + timestamp + ".xlsx";
        Files.createDirectories(outputDir);

        XmlDownloader3 downloader = new XmlDownloader3();
        String body = downloader.downloadXml2(XMLurl);
        Path tmp = XmlFileHelper.writeStringToTempFile(body);
        Path usable = XmlFileHelper.ensureStaxParsable(tmp); // eğer sizde böyle yardımcılar varsa kullanın, yoksa tmp'yi verin

        Path outXlsx = OksidXmlFullDownloander.export(usable, outputDir, outputName);
        System.out.println("Wrote: " + outXlsx.toAbsolutePath());
    }
}