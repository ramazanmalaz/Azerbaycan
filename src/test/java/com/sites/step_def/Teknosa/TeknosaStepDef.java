package com.sites.step_def.Teknosa;

import com.sites.pages.BasePage;
import com.sites.pages.DengePage;
import com.sites.pages.ETaxesPage;
import com.sites.pages.TeknosaPage;
import com.sites.step_def.Trendyol.TrendyolStepDef;
import com.sites.utilities.BrowserUtilities;
import com.sites.utilities.ConfigReader;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.Keys;

import java.io.*;
import java.nio.file.Path;
import java.nio.file.Paths;


public class TeknosaStepDef {

        static ETaxesPage eTaxesPage = new ETaxesPage();
        BasePage basePage = new BasePage();


        TrendyolStepDef trendyolStepDef=new TrendyolStepDef();
        TeknosaPage teknosaPage = new TeknosaPage();

        DengePage dengePage = new DengePage();

    @When("log in to Teknosa site")
    public void log_in_to_Teknosa_site() {

        BrowserUtilities.waitUntilPageLoaded();
        String url = "Teknosa";

        String user = "User" + url;
        System.out.println(user);
//        BrowserUtilities.staticWait(1);
//        BrowserUtilities.explicitlyWaitVisible(OksitPage.userNameOksit);
        String user1 = ConfigReader.get(user);
        try {
            BrowserUtilities.explicitlyWaitVisible(teknosaPage.userNameTeksona);
        }catch (Exception e){}
        teknosaPage.userNameTeksona.sendKeys(user1);

        try{
            BrowserUtilities.clickButtonWithJS(teknosaPage.PupClose);
        }catch (Exception e){}

        BrowserUtilities.staticWait(1);
        try {
            BrowserUtilities.explicitlyWaitVisible(teknosaPage.IlerleButtonTeknosa);
        }catch (Exception e){}
        teknosaPage.IlerleButtonTeknosa.click();
        //       BrowserUtilities.explicitlyWaitVisible( oksitPage.userPassW);
        String pass = "Pass" + url;
        System.out.println(pass);
        String pass1 = ConfigReader.get(pass);
        teknosaPage.userPassTeknosa.sendKeys(pass1);

        try{
            BrowserUtilities.clickButtonWithJS(teknosaPage.PupClose);
        }catch (Exception e){}

        try{
            BrowserUtilities.explicitlyWaitVisible(teknosaPage.LoginButtonTeknosa);
        }catch (Exception e){}

        teknosaPage.LoginButtonTeknosa.click();
        BrowserUtilities.staticWait(1);
//        try {
//            teknosaPage.KodSonrasiGirisTeknosa.click();
//        } catch (Exception e) {
//            System.out.println("No phone verification step.");
//        }
//        BrowserUtilities.staticWait(30);

        int maxRetries = 6;
        int retryCount = 0;
        boolean clicked = false;

        while (retryCount < maxRetries) {
            try {
                if (teknosaPage.KodSonrasiGirisTeknosa.isDisplayed()) {
                    BrowserUtilities.staticWait(30);
                    teknosaPage.KodSonrasiGirisTeknosa.click();
                    clicked = true;
                    break; // Tıklama başarılıysa döngüden çık
                }
            } catch (Exception e) {
                System.out.println("Element not visible or not clickable yet. Attempt: " + (retryCount + 1));
            }
            retryCount++;
         }

        if (!clicked) {
            System.out.println("No phone verification step or element never appeared.");
        }


        //    Then download all lists one by one


    }



   @Then("Add the product to the site from the Excel list")
    public void add_the_product_to_the_site_from_Excel_list() throws InterruptedException, IOException {

        BrowserUtilities.waitUntilPageLoaded();
        try{
            BrowserUtilities.explicitlyWaitVisible(teknosaPage.KatalogMenuTeknosa);
        }catch (Exception e){}
       teknosaPage.KatalogMenuTeknosa.click();
       BrowserUtilities.waitUntilPageLoaded();
       try{
           BrowserUtilities.explicitlyWaitVisible(teknosaPage.KatalogYonetimiTeknosa);
       }catch (Exception e){}
        BrowserUtilities.staticWait(1);
        teknosaPage.KatalogYonetimiTeknosa.click();
        BrowserUtilities.waitUntilPageLoaded();
        BrowserUtilities.staticWait(1);
       try{
           BrowserUtilities.explicitlyWaitVisible(teknosaPage.PlatformKatalogu);
       }catch (Exception e){}
       teknosaPage.PlatformKatalogu.click();
        BrowserUtilities.waitUntilPageLoaded();
        BrowserUtilities.staticWait(1);

        String userHome = System.getProperty("user.home");
       // Downloads klasörüne yol oluştur
       Path downloadPath = Paths.get(userHome, "Downloads", "test.xlsx");
       String path = downloadPath.toString();
       String baslik = "Barkod";
       int sayac=131;
       int satirSayisi=sayac+2;
       try {
           satirSayisi = trendyolStepDef.sayilariSay(path, baslik);
           System.out.println("\"" + baslik + "\" başlığı altındaki dolu satır sayısı: " + satirSayisi);
       } catch (IOException e) {
           System.err.println("Dosya okuma hatası: " + e.getMessage());
       }
       int sayac2=0;
       trendyolStepDef.addWordIfNotExists(path, 1, "Information");
       while(sayac<satirSayisi) {
           if(sayac2>0){
               BrowserUtilities.staticWait(1);
               teknosaPage.BarkodNoSearchBar.clear();
           }

           String barkod = trendyolStepDef.readBarkodByRow(path, sayac);
           sayac2++;
           String barkodBar = teknosaPage.BarkodNoSearchBar.getAttribute("value");
           if (barkodBar != null && !barkodBar.isEmpty()) {
               teknosaPage.BarkodNoSearchBar.clear();
           }


           teknosaPage.BarkodNoSearchBar.sendKeys(barkod);
           teknosaPage.BarkodNoSearchBar.sendKeys(Keys.ENTER);

           System.err.println("------------------------------------------------------------------------------");
           System.out.println(barkod+ " barkod numarali " + sayac+ ". satirdaki ürün için işlem yapılıyor");
           System.err.println("------------------------------------------------------------------------------");
           BrowserUtilities.waitUntilPageLoaded();
           BrowserUtilities.staticWait(1);
           int i=1;
           boolean check=false;
           while(i<4) {
               try {
                   if (teknosaPage.SonucBulunamadi.isDisplayed()) {
                       if (i == 3) {
                            check=true;
                           System.err.println(barkod + " barkod numaralı " + sayac + ". satirindaki ürün sistemde bulunamadi");
                           trendyolStepDef.writeByHeader(path, "Information", sayac, "No Product/Ürün bulunamadı");
                           sayac=sayac+1;
                           BrowserUtilities.staticWait(1);
                            i++;
                       }
                       i++;
                   }
               } catch (Exception e) {
                   break;
               }
           }
           if(i==4||check){
               continue;
           }
//           try{
//               System.out.println( "teknosaPage.UrunListeDataAlanlari.get(4).isDisplayed() : " + teknosaPage.UrunListeDataAlanlari.get(3).isDisplayed());
//               System.out.println("teknosaPage.UrunListeDataAlanlari.get(4)  : "+ teknosaPage.UrunListeDataAlanlari.get(3).getText());
//               System.out.println("sayisalMi(teknosaPage.UrunListeDataAlanlari.get(4).getText()) : "+ sayisalMi(teknosaPage.UrunListeDataAlanlari.get(3).getText()));
//               System.out.println("----------------------------------------------------------------");
//               System.out.println("sayisalMi(teknosaPage.UrunListeDataAlanlari.get(0).getText()) : "+ sayisalMi(teknosaPage.UrunListeDataAlanlari.get(0).getText()));
//               System.out.println("sayisalMi(teknosaPage.UrunListeDataAlanlari.get(0).getText():  "+ teknosaPage.UrunListeDataAlanlari.get(0).getText());
//           }catch (Exception e){
//               System.out.println("teknosaPage.UrunListeDataAlanlari.get(4) elementi görülemedi");
//           }



           try{
               BrowserUtilities.explicitlyWaitVisible(teknosaPage.TabloBody);
           }catch (Exception e){
           }

//           System.out.println("!teknosaPage.TabloBody.getText() : "+ teknosaPage.TabloBody.getText());

//            System.out.println("teknosaPage.TabloBody.getText().equals(\"Teklif\") : "+ teknosaPage.TabloBody.getText().equals("Teklif"));
           try {
               if ((!(teknosaPage.TabloBody.getText().contains("Teklif")))) {
                   trendyolStepDef.addWordIfNotExists(path, 1, "EAN");
                   String UrunEAN= teknosaPage.UrunListeDataAlanlari.get(0).getText();
                   String EAN = sayisalKisimAl(UrunEAN);
//                   System.err.println("-------------------------------------------------------------");
//                   System.out.println(EAN);
//                   System.err.println("-------------------------------------------------------------");
                   trendyolStepDef.writeByHeader(path, "EAN", sayac, EAN);

                   System.out.println(barkod + " barkod numaralı " + sayac + ". satirindaki ürün sisteme daha önce kaydedilmiş." );
                   trendyolStepDef.writeByHeader(path, "Information", sayac, "the product has been added before");
                   sayac = sayac + 1;
                   continue;
               }
           } catch (Exception e) {
//               System.out.println("urun daha once kayıt edilmemiş");
           }
//           try {
//               BrowserUtilities.explicitlyWaitVisible(teknosaPage.TeklifEkle);
//           } catch (Exception e) {
//               System.out.println("TeklifEkle butonu görülmedi ");
//           }
           try {
               teknosaPage.TeklifEkle.click();
           } catch (Exception e) {
               System.out.println("TeklifEkle  butonuna tıklanamadı");
               System.out.println("ürün bilgileri sisteme kaydedilemedi. hata oluştu. bir sonraki ürün geciliyor ");
               trendyolStepDef.writeByHeader(path, "Information", sayac, "ürün bilgileri sisteme kaydedilemedi. hata oluştu, ürün kaydedilemedi");
               sayac=sayac+1;
               continue;
           }
           String stockAmount = trendyolStepDef.readByHeader(path, "Stock Amount", sayac);

           System.out.println("stockAmount : " + stockAmount);
           BrowserUtilities.waitUntilPageLoaded();
           BrowserUtilities.explicitlyWaitVisible(teknosaPage.StokMiktari);
           teknosaPage.StokMiktari.sendKeys(stockAmount);
           String UrunAdi = teknosaPage.UrunAdi.get(0).getText();
           System.err.println("-------------------------------------------------------------");
           System.err.println("Urun teknosadaki adi : "+UrunAdi);
           System.out.println("Urun exceldeki adi : " +  trendyolStepDef.readByHeader(path, "Manufacturer Code", sayac));
           System.err.println("-------------------------------------------------------------");
           trendyolStepDef.writeByHeader(path, "Information", sayac, UrunAdi);

           trendyolStepDef.addWordIfNotExists(path, 1, "EAN");
           String UrunEAN = teknosaPage.UrunuBody.get(2).getText();
           String EAN = sayisalKisimAl(UrunEAN);
//           System.out.println("-------------------------------------------------------------");
//           System.out.println(UrunEAN);
//           System.out.println(EAN);
//           System.out.println("-------------------------------------------------------------");
           trendyolStepDef.writeByHeader(path, "EAN", sayac, EAN);
           String UrunSKU = teknosaPage.UrunuBody.get(3).getText();
           String SKU = sayisalKisimAl(UrunSKU);
           trendyolStepDef.addWordIfNotExists(path, 1, "SKU");
//           System.out.println("-------------------------------------------------------------");
//           System.out.println(UrunSKU);
//           System.out.println(SKU);
//           System.out.println("-------------------------------------------------------------");
           trendyolStepDef.writeByHeader(path, "SKU", sayac, SKU);

           String nextToManCode = trendyolStepDef.readAdjacentByHeader(path, "Buying Price", sayac);

           //Ondalık ayırıcıyı nokta yap, 2 ondalık basamağa yuvarla
           nextToManCode = trendyolStepDef.formatDoubleString(nextToManCode);
           System.out.println("Satis fiyati = " + nextToManCode);

//           teknosaPage.UrunuSatisFiyati.sendKeys(nextToManCode);


//           try {
//
//               new Actions(Driver.get())
//                       .click(teknosaPage.UrunuSatisFiyati)
//                       .pause(Duration.ofMillis(200))
//                       .sendKeys(nextToManCode)
//                       .sendKeys(Keys.TAB)
//                       .perform();
//               System.out.println("1. yol başarı ile çalıştı");
//           }catch (Exception e){
//               System.out.println("1. yol hata verdi");
               basePage.enterValueWithJs( nextToManCode, teknosaPage.UrunuSatisFiyati);
//           }
           System.out.println("teknosaPage.TeklifOlustur.isDisplayed()" + teknosaPage.TeklifOlustur.isDisplayed());

           try{
           BrowserUtilities.clickButtonWithJS(teknosaPage.TeklifOlustur);
//           teknosaPage.TeklifOlustur.click();
            }catch (Exception e) {
//    trendyolStepDef.writeByHeader(path, "Information",sayac, "the product has been added before");
               System.out.println("TeklifOLustur  butonuna tıklanamadı");
               System.out.println("ürün bilgileri sisteme kaydedilemedi. hata oluştu. bir sonraki ürün geciliyor ");
               trendyolStepDef.writeByHeader(path, "Information", sayac, "ürün bilgileri sisteme kaydedilemedi. hata oluştu, ürün kaydedilemedi");
               sayac=sayac+1;
               BrowserUtilities.back();
               BrowserUtilities.refresh();
               BrowserUtilities.waitUntilPageLoaded();
           }
    sayac=sayac+1;
       }
    }


    @Then("Add the product to the site with the product name from the Excel list")
    public void add_the_product_to_the_site_with_the_product_name_from_Excel_list() throws InterruptedException, IOException {
        BrowserUtilities.waitUntilPageLoaded();
        try{
            BrowserUtilities.explicitlyWaitVisible(teknosaPage.KatalogMenuTeknosa);
        }catch (Exception e){}
        teknosaPage.KatalogMenuTeknosa.click();
        BrowserUtilities.waitUntilPageLoaded();
        try{
            BrowserUtilities.explicitlyWaitVisible(teknosaPage.KatalogYonetimiTeknosa);
        }catch (Exception e){}
        BrowserUtilities.staticWait(1);
        teknosaPage.KatalogYonetimiTeknosa.click();
        BrowserUtilities.waitUntilPageLoaded();
        BrowserUtilities.staticWait(1);
        try{
            BrowserUtilities.explicitlyWaitVisible(teknosaPage.PlatformKatalogu);
        }catch (Exception e){}
        teknosaPage.PlatformKatalogu.click();
        BrowserUtilities.waitUntilPageLoaded();
        BrowserUtilities.staticWait(1);



    }


    public static String sayisalKisimAl(String input) {
        StringBuilder sayilar = new StringBuilder();

        // String'in her bir karakterini kontrol et
        for (char ch : input.toCharArray()) {
            // Eğer karakter bir rakam ise, StringBuilder'a ekle
            if (Character.isDigit(ch)) {
                sayilar.append(ch);
            }
        }

        return sayilar.toString(); // Sayıları içeren String'i döndür
    }
    public static boolean sayisalMi(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        // Sayısal karakterleri, nokta ve virgülü koruyarak diğer her şeyi temizle
        String temizInput = input.replaceAll("[^\\d.,-]", "");

        // Eğer hem nokta hem virgül varsa, hangisinin ondalık hangisinin binlik olduğunu çözmek gerekebilir
        temizInput = temizInput.replaceAll("\\.", ""); // binlik ayırıcıları sil
        temizInput = temizInput.replace(",", ".");     // ondalık ayırıcıyı normalize et

        // Şimdi elimizde "9201.15" gibi bir değer var
        try {
            Double.parseDouble(temizInput); // parse edebiliyorsak sayıdır
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

}





