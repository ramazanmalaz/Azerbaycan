package com.sites.step_def;
import com.sites.pages.BasePage;
import com.sites.pages.DengePage;
import com.sites.pages.ETaxesPage;
import com.sites.pages.OksitPage;
import com.sites.utilities.BrowserUtilities;
import com.sites.utilities.ConfigReader;

import com.sites.utilities.Driver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class DengeStepDef {

        static ETaxesPage eTaxesPage = new ETaxesPage();
        BasePage basePage = new BasePage();
        OksitPage oksitPage= new OksitPage();

        DengePage dengePage = new DengePage();
    @Given("navigate to {string} website1")
    public void navigate_to_website1(String url) throws InterruptedException {
        eTaxesPage.openHomePage(url);
        BrowserUtilities.staticWait(1);



    }

    @When( "log in to Denge site")
    public void log_in_to_Denge() throws InterruptedException {

        BrowserUtilities.waitUntilPageLoaded();
        String url="Denge";

        String user="User"+url;
        System.out.println(user);
        BrowserUtilities.staticWait(10);
//        BrowserUtilities.explicitlyWaitVisible(OksitPage.userNameOksit);
        String user1= ConfigReader.get(user);
        dengePage.UserNameDenge.sendKeys(user1);

 //       BrowserUtilities.explicitlyWaitVisible( oksitPage.userPassW);
        String pass="Pass"+url;
        System.out.println(pass);
        String pass1= ConfigReader.get(pass);
        dengePage.PassWordDenge.sendKeys(pass1);

        dengePage.GirisDenge.click();
        BrowserUtilities.staticWait(30);

    }

        //    Then download all lists one by one
        @Then( "download all lists one by one")
        public void download_all_lists_one_by_one() throws Exception {




            BrowserUtilities.waitUntilPageLoaded();


            int maxElement=dengePage.KategoritTitleList.size();

            System.out.println("int MAX element : " +maxElement);

            clickAllMenuItemsAndDownload(maxElement);



            String desktopPath = System.getProperty("user.home") + File.separator + "Desktop";
            String downloadPath = desktopPath + File.separator + "excelFile"+File.separator + "Denge";

            String outPath = desktopPath + File.separator + "excelFile";
            String baseName = "Denge";
            String ext = ".xlsx";

            String timestamp = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());
            String newFileNameBayiKanali = baseName + "_" + timestamp + ext;
            outPath = outPath + File.separator + newFileNameBayiKanali;
//        ExcelProcessor processor = new ExcelProcessor(downloadPath);
//
//        int firstDataRow = 1; // 0 başlık satırı, 1 = 2.satır (Excel’de satırlar 0’dan başlar)
//        int lastRow = processor.sheet.getLastRowNum();

            DengeHtmlExcelMerger merger = new DengeHtmlExcelMerger();
            merger.mergeDengeHtmlExcels(Path.of(downloadPath), Path.of(outPath));
//            ExcelMergerRobust merger = new ExcelMergerRobust();
//            merger.temizleVeKaydet((downloadPath), (outPath));

            Thread.sleep(500);
//            BayiKanaliStepDef.dosyalariSil(downloadPath, "xlsx");
//
//            BayiKanaliStepDef.dosyalariSil(downloadPath,".xls");


//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.EnerjiCozumleri.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();





        }

    public void clickAllMenuItemsAndDownload(int sayac) throws InterruptedException {
        for (int i = 1; i < sayac; i++) {

            System.out.println(i + ". defa method işlemine girdi");
            System.out.println("denge.GrupBasliklari.size() : " + dengePage.KategoritTitleList.size());


             if(i>1){

                 BrowserUtilities.scrollToElement(dengePage.AnaSayfaMenu);
                 dengePage.AnaSayfaMenu.click();
             }


            BrowserUtilities.waitUntilPageLoaded();
            BrowserUtilities.explicitlyWaitVisibleHomepage(dengePage.KategoritTitleList.get(i));

//            BrowserUtilities.scrollAndClickButtonWithJS(dengePage.KategoritTitleList.get(i));

            // Scroll işlemi - görünür yap


            // Öğeye tıkla
           dengePage.KategoritTitleList.get(i).click();

            BrowserUtilities.waitUntilPageLoaded();

            // Sayfa yüklenmesini bekle
            BrowserUtilities.explicitlyWaitVisible(dengePage.ExcelIndir);

            // indirButton’a tıkla
            BrowserUtilities.scrollToElement(dengePage.ExcelIndir);

            dengePage.ExcelIndir.click();
            Thread.sleep(1000);

        }
    }
}
