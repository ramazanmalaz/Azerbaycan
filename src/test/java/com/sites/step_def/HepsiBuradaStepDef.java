package com.sites.step_def;

import com.sites.pages.*;
import com.sites.step_def.Trendyol.TrendyolStepDef;
import com.sites.utilities.BrowserUtilities;
import com.sites.utilities.ConfigReader;
import com.sites.utilities.Driver;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;


public class HepsiBuradaStepDef {

    static ETaxesPage eTaxesPage = new ETaxesPage();
    BasePage basePage = new BasePage();


    TrendyolStepDef trendyolStepDef=new TrendyolStepDef();
    HepsiBuradaPage  hepsiBuradaPage = new HepsiBuradaPage();

    DengePage dengePage = new DengePage();

    @When("log in to HepsiBurada site")
    public void log_in_to_Hepsiburada_site() {

        BrowserUtilities.waitUntilPageLoaded();
        String url = "HepsiBurada";

//        String user = "User" + url;
//        System.out.println(user);
//        BrowserUtilities.staticWait(1);
//        BrowserUtilities.explicitlyWaitVisible(OksitPage.userNameOksit);
//        String user1 = ConfigReader.get(user);
//        try {
//            BrowserUtilities.explicitlyWaitVisible(hepsiBuradaPage.userNameHepsiBurada);
//        }catch (Exception e){}
//        hepsiBuradaPage.userNameHepsiBurada.sendKeys(user1);
//
//        try{
//            BrowserUtilities.clickButtonWithJS(hepsiBuradaPage.HepsiBuradaMailGiris);
//        }catch (Exception e){}

//        BrowserUtilities.waitUntilPageLoaded();
//        try {
//            BrowserUtilities.explicitlyWaitVisible(hepsiBuradaPage.userPassHepsiBurada);
//        }catch (Exception e){}
//
//
//
//        try{
//            BrowserUtilities.clickButtonWithJS(hepsiBuradaPage.PopUpClose);
//
//        }catch (Exception e){
//            System.out.println("pup up kapatma denendi ama yapılamadı");
//        }
//
//
//
//
//        boolean girisSayfaCheck=false;
//
//        try{
//            BrowserUtilities.explicitlyWaitVisible(hepsiBuradaPage.userNameHepsiBurada2bar);
//            hepsiBuradaPage.userNameHepsiBurada2bar.sendKeys(user1);
//            girisSayfaCheck=true;
//        }catch (Exception e){
//            System.out.println("HepsiBurada ikinci kez mail adresi bilgisi giriş yapılamadı");
//        }
//
//        String pass = "Pass" + url;
//        System.out.println(pass);
//        String pass1 = ConfigReader.get(pass);
//        hepsiBuradaPage.userPassHepsiBurada.sendKeys(pass1);

        try {
            BrowserUtilities.clickButtonWithJS(hepsiBuradaPage.PopUpClose);
        } catch (Exception e) {
        }


//        try {
//            teknosaPage.KodSonrasiGirisTeknosa.click();
//        } catch (Exception e) {
//            System.out.println("No phone verification step.");
//        }
//        BrowserUtilities.staticWait(30);
//
//        int maxRetries = 6;
//        int retryCount = 0;
//        boolean clicked = false;
//
//        while (retryCount < maxRetries) {
//            try {
//                if (teknosaPage.KodSonrasiGirisTeknosa.isDisplayed()) {
//                    BrowserUtilities.staticWait(30);
//                    teknosaPage.KodSonrasiGirisTeknosa.click();
//                    clicked = true;
//                    break; // Tıklama başarılıysa döngüden çık
//                }
//            } catch (Exception e) {
//                System.out.println("Element not visible or not clickable yet. Attempt: " + (retryCount + 1));
//            }
//            retryCount++;
//         }
//
//        if (!clicked) {
//            System.out.println("No phone verification step or element never appeared.");
//        }


        //    Then download all lists one by one


        String phone = "Phone" + url;
        System.out.println(phone);
        String phone1 = ConfigReader.get(phone);

        hepsiBuradaPage.LoginPhoneButton.click();


        hepsiBuradaPage.PhoneBar.sendKeys(phone1);

        try {
            BrowserUtilities.explicitlyWaitClickable(hepsiBuradaPage.LoginButton2HepsiBurada);

        } catch (Exception e) {
        }
        hepsiBuradaPage.LoginButton2HepsiBurada.click();


        BrowserUtilities.staticWait(2);
        int deneme = 0;
        boolean gorundu = false;

        while (deneme < 7) {
            try {
                if(hepsiBuradaPage.SMSpanel.isDisplayed()){
                    BrowserUtilities.staticWait(20);
                    deneme++;
                };

            } catch (Exception e) {
                break; // element bulunduysa döngüden çık

            }
        }
    }





    //Add the product from the Excel list to the HepsiBurada site
    @Then("Add the product from the Excel list to the HepsiBurada site")
    public void add_the_product_from_Excel_list_to_the_HepsiBurada_site() throws InterruptedException, IOException {


        basePage.openHomePage("HepsiBurada2");

        String SoruMetniKadioglu =
                "\"Rol: Bir şirketin satınalma sorumlusu gibi davran. Sana iki ürün verilecek (soldaki ürün = kaynağı: bilgisayarim.com.tr, sağdaki ürün = kaynağı: Hepsiburada). Amacın: bu iki satırdaki ürünlerin GERÇEKTEN aynı ürün olup olmadığını kesin ve net şekilde belirlemek. Cevap formatı ve adımlar aşağıdaki gibidir.\n" +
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

        String SoruMetniOksid =
                "\"Rol: Bir şirketin satınalma sorumlusu gibi davran. Sana iki ürün verilecek (soldaki ürün = kaynağı: Oksid bileşime ait olan ve tr ip'si ile girilen oksid.com.tr, sağdaki ürün = kaynağı: Hepsiburada). Amacın: bu iki satırdaki ürünlerin GERÇEKTEN aynı ürün olup olmadığını kesin ve net şekilde belirlemek. Cevap formatı ve adımlar aşağıdaki gibidir.\n" +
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
//
        BrowserUtilities.waitUntilPageLoaded();

//
        String userHome = System.getProperty("user.home");
        // Downloads klasörüne yol oluştur
        Path downloadPath = Paths.get(userHome, "Downloads", "EnDusukFiyatlarListesi.xlsx");
        String path = downloadPath.toString();
        String baslik = "Stock Code";
        System.out.println("path : " + path);
        trendyolStepDef.addWordIfNotExists(path, 1, "Information");
        trendyolStepDef.addWordIfNotExists(path, 1, "Gemini Cevaplar");
        trendyolStepDef.addWordIfNotExists(path, 1, "Gemini Acıklama");
        trendyolStepDef.addWordIfNotExists(path, 1, "Hepsiburada Sistemdeki Urun Adı");
        trendyolStepDef.addWordIfNotExists(path, 1, "HepsiBurada En Düşük Satış Fiyatı");
        trendyolStepDef.addWordIfNotExists(path, 1, "EAN");
        trendyolStepDef.addWordIfNotExists(path, 1, "Hepsiburada SKU");
        trendyolStepDef.addWordIfNotExists(path, 1, "KDV");
        String StartbaslikCheck="Gemini Cevaplar";
        int strt1=1;
        int strt2=1;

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
        int sayac = Math.max(strt1, strt2)+1;
        int satirSayisi = sayac + 2;
        try {
            satirSayisi = trendyolStepDef.sayilariSay(path, baslik);
            System.out.println("\"" + baslik + "\" başlığı altındaki dolu satır sayısı: " + satirSayisi);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }
        int sayac2 = 0;

        final String API_KEY = ConfigReader.get("GeminiApi4");
        final String API_KEY2 = ConfigReader.get("GeminiApi2");
        final String API_KEY3 = ConfigReader.get("GeminiApiUnicornTest");;
        while (sayac < satirSayisi) {
            BrowserUtilities.waitUntilPageLoaded();
            if (sayac2 > 0) {
                BrowserUtilities.staticWait(1);
                hepsiBuradaPage.UrunSearchBar.clear();
            }

            String barkod = trendyolStepDef.readByHeader(path, "Stock Code", sayac);

            sayac2++;


            String currentValue = hepsiBuradaPage.UrunSearchBar.getAttribute("value");

            // 2. İçeriği kontrol ediyoruz
            if (currentValue != null && !currentValue.trim().isEmpty()) {
                System.out.println("Mevcut veri bulundu: " + currentValue + " -> Temizleniyor...");
                hepsiBuradaPage.UrunSearchBar.clear();

                // Alternatif olarak Ctrl+A + Delete yapabilirsin:
                // hepsiBuradaPage.UrunSearchBar.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
            } else {
                System.out.println("Arama kutusu zaten boş.");
            }

            // 3. Yeni barkod gönder
            hepsiBuradaPage.UrunSearchBar.sendKeys(barkod);
//           System.out.println("Yeni barkod girildi: " + barkod);
            System.err.println("------------------------------------------------------------------------------");
            System.out.println(barkod + " barkod numarali " + sayac + ". satirdaki ürün için işlem yapılıyor");
            System.err.println("------------------------------------------------------------------------------");
            BrowserUtilities.waitUntilPageLoaded();
            BrowserUtilities.staticWait(1);



            try {
                if (hepsiBuradaPage.UrunBulunamadi2.isDisplayed()) {

                    System.err.println(barkod + " barkod numaralı " + sayac + ". satirindaki ürün sistemde bulunamadi");
                    trendyolStepDef.writeByHeader(path, "Information", sayac, "No Product/Ürün bulunamadı");
                    sayac = sayac + 1;
                    BrowserUtilities.staticWait(1);
                    BrowserUtilities.refresh();
                    BrowserUtilities.waitUntilPageLoaded();
                    BrowserUtilities.scrollAndClickButtonWithJS(hepsiBuradaPage.UrunSearchTemizle);
                    continue;
                }
            } catch (Exception e) {

            }
            try {
                if (hepsiBuradaPage.UrunBulunamadi.isDisplayed()) {
                    System.err.println(barkod + " barkod numaralı " + sayac + ". satirindaki ürün sistemde bulunamadi");
                    trendyolStepDef.writeByHeader(path, "Information", sayac, "No Product/Ürün bulunamadı");
                    System.err.println("urun bulunamadi");
                    sayac = sayac + 1;
                    BrowserUtilities.staticWait(1);

                    BrowserUtilities.refresh();
                    BrowserUtilities.waitUntilPageLoaded();
                    BrowserUtilities.scrollAndClickButtonWithJS(hepsiBuradaPage.UrunSearchTemizle);
                    continue;
                }
            } catch (Exception e) {

            }
            String UrunAdi="";
            BrowserUtilities.staticWait(1);

            try{
                BrowserUtilities.explicitlyWaitVisible(hepsiBuradaPage.UrunBilgileri.get(0));
            }catch (Exception e){
                try{
                    BrowserUtilities.scrollAndClickButtonWithJS(hepsiBuradaPage.UrunSearchTemizle);
                    try{
                        hepsiBuradaPage.UrunSearchTemizle.click();
                    }
                    catch (Exception z){

                    }

                }catch (Exception a){}

                BrowserUtilities.refresh();
                try{
                    if(hepsiBuradaPage.UrunSearchBar.isDisplayed()){
                        hepsiBuradaPage.UrunSearchBar.sendKeys(barkod);
//           System.out.println("Yeni barkod girildi: " + barkod);
                        System.err.println("------------------------------------------------------------------------------");
                        System.out.println(barkod + " barkod numarali " + sayac + ". satirdaki ürün için işlem yapılıyor");
                        System.err.println("------------------------------------------------------------------------------");
                        BrowserUtilities.waitUntilPageLoaded();
                        BrowserUtilities.staticWait(1);
                    }
                }
                catch (Exception a){

                    try{
                        UrunAdi = hepsiBuradaPage.UrunBilgileri.get(0).getText();
                    }catch (Exception w){
                        sayac=sayac+1;
                        basePage.openHomePage("HepsiBurada2");
                        continue;
                    }
                }
            }

            UrunAdi = hepsiBuradaPage.UrunBilgileri.get(0).getText();
            String HepsiBuradaEan = removeSubstring((hepsiBuradaPage.UrunBilgileri.get(2).getText()), "EAN");
            String HepsiBuradaSKU = removeSubstring((hepsiBuradaPage.UrunBilgileri.get(1).getText()), "Hepsiburada SKU");
            String HepsiBuradaKDV = removeSubstring((hepsiBuradaPage.UrunBilgileri.get(3).getText()), "KDV");


            trendyolStepDef.writeByHeader(path, "EAN", sayac, HepsiBuradaEan);

            trendyolStepDef.writeByHeader(path, "Hepsiburada SKU", sayac, HepsiBuradaSKU);

            trendyolStepDef.writeByHeader(path, "KDV", sayac, HepsiBuradaKDV);

            trendyolStepDef.writeByHeader(path, "Hepsiburada Sistemdeki Urun Adı", sayac, UrunAdi);

            String UrunKaynagi = trendyolStepDef.readByHeader(path, "Source File", sayac);

            boolean checkSourceKadi = UrunKaynagi.contains("Kadioglu");

            System.out.println("Urun kaynagi Kadioglu mu : " + checkSourceKadi);

            String ExcelUrunLabel = trendyolStepDef.readByHeader(path, "Label", sayac);

            String SoruMetni = "";
            String SoruMetni2 = ExcelUrunLabel + "  ||  " + UrunAdi;
            ;
            if (checkSourceKadi) {
                SoruMetni = SoruMetniKadioglu + "\n" + SoruMetni2;
            }

            boolean checkSourceOKsid = UrunKaynagi.contains("Oksit");

            System.out.println("Urun kaynagi Oksid mi : " + checkSourceOKsid);

            if (checkSourceOKsid) {
                SoruMetni = SoruMetniOksid + "\n" + SoruMetni2;
            }


            if (SoruMetni2 == null) {
                System.out.println("urun için geminiye soru metni hazırlanamadi");

                //continue;
            }

//       System.out.println(SoruMetni);

            String cevap="";
            boolean geminiCheck=false;
            try {cevap = GeminiClient.askGemini(SoruMetni, API_KEY2);
            }catch (Exception a){
                geminiCheck=true;
                System.err.println("----------------------------------------------------------------" );
                System.err.println("Gemini HATA VERDİ"                   );
                System.err.println("----------------------------------------------------------------" );
            }

            if(geminiCheck){

                cevap = GeminiClient.askGemini(SoruMetni, API_KEY3);
            }

            System.out.println("Model yanıtı:\n" + cevap);

            System.err.println("---------------------------------------------------");
            System.err.println("---------------------------------------------------");
//        String cevap = askGemini("EAN numarası ve görsellerine bakarak birerbir aynı iste 'Ayni' diye kısa cevap ver bska bir cevap verme");

            // Alt satıra geçiş kontrolü
            boolean writeExplanationForSame = false; // true yaparsan "Ayni" olsa bile açıklama varsa Gemini Acıklama'ya yazılır

// cevap değişkeni: modelin döndürdüğü tam metin (tek satır veya birden fazla satır)
//           System.out.println("Model yanıtı:\n" + cevap);


// Alt satıra geçiş kontrolü (ilk satır result, kalan açıklama)
            String[] satirlar = cevap.split("\n", 2);
            String result = satirlar[0].trim();
            String aciklama = (satirlar.length > 1) ? satirlar[1].trim() : "";

// Normalize et (Türkçe/İng) -> yalnızca beklenen değerlere karşı kontrol
            String resultNorm = result.replaceAll("\\s+", " ").trim(); // fazla boşlukları temizle

// Durum kontrolü ve sonuçların kaydedilmesi
            if (resultNorm.contains("Ayni") || resultNorm.contains("Aynı") || resultNorm.contains("aynı") || resultNorm.contains("ayni")) {
                System.err.println("Result: Ayni");
                if (!aciklama.isEmpty()) {
                    System.err.println("Açıklama (opsiyonel): " + "Fark yok");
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
                System.err.println("Result: Farkli");
//           System.out.println("Açıklama: " + aciklama);
                // Excel'e yazma
                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Farkli");
                // Farkli ise açıklama varsa yaz
                if (!aciklama.isEmpty()) {
                    trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, aciklama);
                }
            } else if (resultNorm.equalsIgnoreCase("Yeterli veri bulunamadı") ||
                    resultNorm.equalsIgnoreCase("yeterli veri bulunamadi") ||
                    resultNorm.equalsIgnoreCase("Yeterli veri bulunamadı.")) {

                System.err.println("Result: Yeterli veri bulunamadı");
                System.err.println("Açıklama: " + aciklama);

                // Excel'e yazma
                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Yeterli veri bulunamadı");
                if (!aciklama.isEmpty()) {
                    trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, aciklama);
                }
            } else {
                // Beklenmeyen durum: model farklı bir şey döndürdü
                System.err.println("Sonuç: Beklenmeyen durum -> '" + result + "'");
                if (!aciklama.isEmpty()) {
                    System.err.println("Açıklama: " + aciklama);
                }

                // Excel'e uyarı yaz
                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Beklenmeyen durum");
                // Eğer model açıklama vermişse kaydet
                if (!aciklama.isEmpty()) {
                    trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, aciklama);
                } else {
                    trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, "Model beklenmeyen çıktı verdi: " + "/n" + result);
                }
            }

            String UrunEsitlikSonucu = trendyolStepDef.readByHeader(path, "Gemini Cevaplar", sayac);
            if (UrunEsitlikSonucu.contains("Ayni")) {

                try{
                    BrowserUtilities.explicitlyWaitVisible(hepsiBuradaPage.UrunSatisaAc);
                }catch ( Exception e){

                }

                if( hepsiBuradaPage.UrunSatisaAc.isEnabled()) {
                    hepsiBuradaPage.UrunSatisaAc.click();
                }

                BrowserUtilities.staticWait(1);
                try {
                    if (hepsiBuradaPage.getAlertMessageElement().isDisplayed()) {

                        BrowserUtilities.staticWait(1);
                        trendyolStepDef.writeByHeader(path, "Information", sayac, "Urun Daha Once Kaydedilmiş");
                        sayac = sayac + 1;
                        continue;

                    } else {
                        System.out.println("Urun  daha once kaydedilmemiş");
                    }
                } catch (Exception e) {
                    System.out.println("Urun  daha once kaydedilmemiş");
                }

                if(!(BrowserUtilities.getURL().contains("products/add"))){
                    trendyolStepDef.writeByHeader(path, "Information", sayac, "Urun bilgileri Giriş Sayfası Acılamadı");
                    basePage.openHomePage("HepsiBurada2");
                    BrowserUtilities.staticWait(1);
                    BrowserUtilities.refresh();
                    sayac = sayac + 1;
                    continue;
                }



                String SatisFiyati = trendyolStepDef.readByHeader(path, "Buying Price", sayac);

                DecimalFormat df = new DecimalFormat("#,##0.00", new DecimalFormatSymbols(new Locale("tr", "TR")));
                df.setGroupingUsed(false); // 12.000,00 → 12000,00 yapmak için
                String formattedPrice = df.format(Double.parseDouble(SatisFiyati));
//            double price= Double.parseDouble(formattedPrice);

//                   JavascriptExecutor js = (JavascriptExecutor) Driver.get();
//
//                   String script =
//                           "var el = arguments[0];" +
//                                   "var val = arguments[1];" +
//                                   "el.focus();" +
//                                   // visible value
//                                   "el.value = val;" +
//                                   // bazı bileşenler data-* attribute tutuyor, bunu da set edelim
//                                   "el.setAttribute('data-value', val + ' TL');" +
//                                   // Vue/v-model için input event'i tetikleyelim
//                                   "el.dispatchEvent(new Event('input', {bubbles: true}));" +
//                                   "el.dispatchEvent(new Event('change', {bubbles: true}));" +
//                                   "el.blur();";

//                   js.executeScript(script, hepsiBuradaPage.UrunFiyatiBar, formattedPrice);


                addPrice(hepsiBuradaPage.UrunFiyatiBar, formattedPrice);

                try {

                    BrowserUtilities.staticWait(1);
                    if (hepsiBuradaPage.FiyatUyari.isDisplayed()) {
                        hepsiBuradaPage.UrunFiyatiBar.click();          // İlk olarak input'a odaklan
                        hepsiBuradaPage.UrunFiyatiBar.sendKeys(Keys.CONTROL + "a"); // Tüm metni seç
                        hepsiBuradaPage.UrunFiyatiBar.sendKeys(Keys.DELETE);

                        addPrice(hepsiBuradaPage.UrunFiyatiBar, formattedPrice);


                    }
                } catch (Exception e) {
                    System.out.println("Minimum tutar uyarısı görünmüyor, işlem yapılmadı.");
                    // Hata fırlatma yok, sadece log
                }

                try {

                    BrowserUtilities.staticWait(1);
                    if (hepsiBuradaPage.FiyatUyari.isDisplayed()) {
                        hepsiBuradaPage.UrunFiyatiBar.click();          // İlk olarak input'a odaklan
                        hepsiBuradaPage.UrunFiyatiBar.sendKeys(Keys.CONTROL + "a"); // Tüm metni seç
                        hepsiBuradaPage.UrunFiyatiBar.sendKeys(Keys.DELETE);

                        hepsiBuradaPage.UrunFiyatiBar.sendKeys(formattedPrice);


                    }
                } catch (Exception e) {
                    System.out.println("Minimum tutar uyarısı görünmüyor, işlem yapılmadı.");
                    // Hata fırlatma yok, sadece log
                }

                BrowserUtilities.staticWait(2)                   ;
                try {


                    if (hepsiBuradaPage.FiyatUyari.isDisplayed()) {
                        trendyolStepDef.writeByHeader(path, "Information", sayac, "Urun Fiyatı Sistem Aralığına Uugun Değil");
                        sayac = sayac + 1;
                        basePage.openHomePage("HepsiBurada2");
                        BrowserUtilities.staticWait(1);
                        BrowserUtilities.refresh();
                        BrowserUtilities.waitUntilPageLoaded();

                        continue;
                    }}catch(Exception a){
                }


                String StokAdedi = trendyolStepDef.readByHeader(path, "Stock Amount", sayac);

                BrowserUtilities.scrollToElement(hepsiBuradaPage.UrunStokBar);
                try {
                    BrowserUtilities.explicitlyWaitVisible(hepsiBuradaPage.UrunStokBar);
                } catch (Exception e) {

                }

                hepsiBuradaPage.UrunStokBar.sendKeys("1");



                try{
                    BrowserUtilities.explicitlyWaitClickable( hepsiBuradaPage.TeslimGunOff);
                }catch (Exception a){
                    System.out.println("Teslim gumu butonuna tıklanabilir değil");
                }
                try {
                    hepsiBuradaPage.TeslimGunOff.click();
                }catch (Exception e){
                    trendyolStepDef.writeByHeader(path, "Information", sayac, "Urun bilgileri girilemedi, sisteme kayedilelemdi");
                    sayac = sayac + 1;
                    basePage.openHomePage("HepsiBurada2");
                    BrowserUtilities.staticWait(1);
                    BrowserUtilities.refresh();
                    BrowserUtilities.waitUntilPageLoaded();
                    continue;
                }

                hepsiBuradaPage.TeslimGunBar.sendKeys("2");

                System.out.println("Urun Satis Bilgileri :  " + hepsiBuradaPage.UrunSatisBilgileri.get(1).getText());
                String enDusukSatisFiyati = hepsiBuradaPage.UrunSatisBilgileri.get(1).getText();
                trendyolStepDef.writeByHeader(path, "HepsiBurada En Düşük Satış Fiyatı", sayac, enDusukSatisFiyati);


                System.out.println("Urun komisyon oranı : " + hepsiBuradaPage.UrunHepsiBuradaBilgileri.get(2).getText());

                String Komisyon = hepsiBuradaPage.UrunHepsiBuradaBilgileri.get(2).getText();
                trendyolStepDef.addWordIfNotExists(path, 1, "Komisyon Oranı");
                trendyolStepDef.writeByHeader(path, "Komisyon Oranı", sayac, Komisyon);

                BrowserUtilities.scrollAndClickButtonWithJS(hepsiBuradaPage.GonderimAdresi);

                Actions actions = new Actions(Driver.get());
                actions.moveToElement(hepsiBuradaPage.GonderimAdresi).click().perform();
                hepsiBuradaPage.GonderimAdresi.click();

                try {
                    BrowserUtilities.explicitlyWaitVisible(hepsiBuradaPage.GonderimAdresiSelect);
                } catch (Exception e) {
                    System.out.println("hepsiBuradaPage.GonderimAdresiSelect görülmedi");
                }

                hepsiBuradaPage.GonderimAdresiSelect.click();

                actions.moveToElement(hepsiBuradaPage.IadeAdresi).click().perform();
//       try{
//           BrowserUtilities.explicitlyWaitVisible(hepsiBuradaPage.IadeAdresi);
//       }catch (Exception e){
//
//       }
//           hepsiBuradaPage.IadeAdresi.click();

                try {
                    BrowserUtilities.explicitlyWaitVisible(hepsiBuradaPage.IadeAdresiSelect);
                } catch (Exception e) {
                    System.out.println("hepsiBuradaPage.IadeAdresiSelect görülmedi");
                }
                hepsiBuradaPage.IadeAdresiSelect.click();


                try {
                    System.out.println("hepsiBuradaPage.UrunSatisaAcSon.isDisplayed() görünür mü : " + hepsiBuradaPage.UrunSatisaAcSon.isDisplayed());
                    hepsiBuradaPage.UrunSatisaAcSon.click();
                    trendyolStepDef.writeByHeader(path, "Information", sayac, "Urun Kaydedildi");
                } catch (Exception e) {
                    trendyolStepDef.writeByHeader(path, "Information", sayac, "Urun Kaydedilemedi");


                }
                sayac = sayac + 1;
                BrowserUtilities.refresh();
            } else {
                sayac = sayac + 1;
                BrowserUtilities.refresh();
            }
        }
    }
    public static String removeSubstring(String original, String toRemove) {

        if (original == null || toRemove == null) {
            return original;  // Hatalı giriş yok sayılır, orijinal metin döner
        }

        if (!original.contains(toRemove)) {
            // Kelime metinde yoksa, değiştirmeden döndür
            return original;
        }

        // Kelimeyi çıkar
        return original.replace(toRemove, "");

    }

    public static void addPrice(WebElement webElement, String price){
        JavascriptExecutor js = (JavascriptExecutor) Driver.get();

        String script =
                "var el = arguments[0];" +
                        "var val = arguments[1];" +
                        "el.focus();" +
                        // visible value
                        "el.value = val;" +
                        // bazı bileşenler data-* attribute tutuyor, bunu da set edelim
                        "el.setAttribute('data-value', val + ' TL');" +
                        // Vue/v-model için input event'i tetikleyelim
                        "el.dispatchEvent(new Event('input', {bubbles: true}));" +
                        "el.dispatchEvent(new Event('change', {bubbles: true}));" +
                        "el.blur();";

        js.executeScript(script, webElement, price);
    }
}





