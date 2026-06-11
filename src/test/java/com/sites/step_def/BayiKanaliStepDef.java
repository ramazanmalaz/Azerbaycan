package com.sites.step_def;

import com.sites.pages.*;
import com.sites.step_def.ExcelTool.ExcelDuseyAra;
import com.sites.utilities.BrowserUtilities;
import com.sites.utilities.ConfigReader;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.sites.step_def.LastStepDef.sonDegistirilenDosyayiBul;


public class BayiKanaliStepDef {

    static ETaxesPage eTaxesPage = new ETaxesPage();
    BasePage basePage = new BasePage();
    BayiKanaliPage bayiKanaliPage = new BayiKanaliPage();
    static int counter;


    @When("log in to BayiKanali site")
    public void log_in_to_BayiKanali_site() throws InterruptedException {

        BrowserUtilities.waitUntilPageLoaded();
        String url = "BayiKanali";


        String cari = "Cari" + url;
        System.out.println(cari);
        BrowserUtilities.staticWait(1);
//        BrowserUtilities.explicitlyWaitVisible(OksitPage.userNameOksit);
        cari = ConfigReader.get(cari);
        bayiKanaliPage.CariBayiKanali.sendKeys(cari);

        String user = "User" + url;
        System.out.println(user);
        BrowserUtilities.staticWait(1);
//        BrowserUtilities.explicitlyWaitVisible(OksitPage.userNameOksit);
        String user1 = ConfigReader.get(user);
        bayiKanaliPage.UserNameBayiKanali.sendKeys(user1);

        String pass = "Pass" + url;
        System.out.println(pass);
        String pass1 = ConfigReader.get(pass);
        bayiKanaliPage.PassBayiKanali.sendKeys(pass1);

        bayiKanaliPage.GirisBayiKanali.click();

    }

    @Then("download all the lists one by one on the BayiKanali page")
    public void download_all_the_lists_one_by_one_on_the_bayi_kanali_page() throws InterruptedException {
        BrowserUtilities.waitUntilPageLoaded();
        bayiKanaliPage.AnaGrupSec.click();
        counter = bayiKanaliPage.GrupBasliklari.size();
        clickAllMenuItemsAndDownload(counter);

        System.out.println("method işlemi bitti");
    }

    public void clickAllMenuItemsAndDownload(int sayac) throws InterruptedException {
        for (int i = 1; i < sayac; i++) {
            System.out.println(i + ". defa method işlemine girdi");
            System.out.println("bayiKanaliPage.GrupBasliklari.size() : " + bayiKanaliPage.GrupBasliklari.size());

            BrowserUtilities.waitUntilPageLoaded();

            // Ana grup menüsünü tekrar aç


            if (i > 1) {

                BrowserUtilities.explicitlyWaitVisible(bayiKanaliPage.AnaGrupSec);

                // indirButton’a tıkla
                BrowserUtilities.scrollToElement(bayiKanaliPage.AnaGrupSec);

                bayiKanaliPage.AnaGrupSec.click();
            }

            WebElement secilen = bayiKanaliPage.GrupBasliklari.get(i);

            BrowserUtilities.explicitlyWaitVisibleHomepage(bayiKanaliPage.GrupBasliklari.get(i));

            BrowserUtilities.scrollAndClickButtonWithJS(bayiKanaliPage.GrupBasliklari.get(i));

            // Scroll işlemi - görünür yap


            // Öğeye tıkla
            bayiKanaliPage.GrupBasliklari.get(i).click();

            BrowserUtilities.waitUntilPageLoaded();

            // Sayfa yüklenmesini bekle
            BrowserUtilities.explicitlyWaitVisible(bayiKanaliPage.ExcelIndirButton);

            // indirButton’a tıkla
            BrowserUtilities.scrollToElement(bayiKanaliPage.ExcelIndirButton);

            bayiKanaliPage.ExcelIndirButton.click();

            // İndirme sonrası yeni işlem için bekle
            Thread.sleep(1000);
        }
    }

    //    Then download all lists one by one
//        @Then( "download all lists one by one")
//        public void download_all_lists_one_by_one(){
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.KisiselBilgisayar.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();
//
//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.BilgisayarBilesenleri.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();
//
//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.Yazilim.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();
//
//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.BaskiCizimleri.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();
//
//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.KurumsalCozumler.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();
//
//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.NetworkCozumleri.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();
//
//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.GuvenlikCozumleri.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();
//
//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.GoruntuSesSistemleri.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();
//
//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.OTVTCozumleri.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();
//
//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.AksesuarKablo.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();
//
//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.EnerjiCozumleri.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();

//            BrowserUtilities.staticWait(1);
//            dengePage.TumKategoriler.click();
//            BrowserUtilities.staticWait(1);
//            dengePage.EnerjiCozumleri.click();
//            BrowserUtilities.waitUntilPageLoaded();
//            dengePage.ExcelIndir.click();


//
//        }


    @Then("Test Step1")
    public void test_step1() throws Exception {

//
//        // // BUTUN EXCELLERİ TEK EXCEL YAPIYOR. klasördeki tüm Excel dosyaları sırayla eklenecek
//
//        String desktopPath = System.getProperty("user.home") + File.separator + "Desktop";
//        String downloadPath = desktopPath + File.separator + "excelFile";
////        File klasor = new File(downloadPath);
//
//        System.out.println("Kontrol edilen klasör (downloadPath): " + downloadPath);
//        String folder = desktopPath + File.separator + "excelFile";
//        String output = folder + File.separator + "test2.xlsx";
//        ExcelBirlestirici.birlestirKlasorde(folder, output);
//
//        String input=output;
//
//        String output2 = folder + File.separator + "Sadelestirilmis.xlsx";
//
//
//        //TEKRAR EDEN STOK NUMARASI VARSA (İLK SUTUNA BAKARAK SİLİYOR)
//        ExcelDedupeByColumn.Options opt = new ExcelDedupeByColumn.Options();
////        opt.keyColumnIndex = 0;     // ilk sütun
////        opt.hasHeader = true;       // ilk satır başlık
////        opt.keepFirst = true;       // ilk görüleni tut
//
//        opt.keyColumnIndex = 0;      // İlk sütun
//        opt.hasHeader = true;        // İlk satır başlık ise true
//        opt.trimKey = true;
//        opt.caseInsensitive = false; // a/A fark etmesin istiyorsan true
//        opt.skipEmptyKeys = false;   // Anahtar boşsa atla istiyorsan true
//        opt.keepFirst = true;
//
//        ExcelDedupeByColumn.dedupe(input, output2, opt);
//
//        String inputPath  = output2;    // <-- senin girdi path
//        String outputPath = "C:\\Users\\Yns\\Desktop\\excelFile\\BayiKanali.xlsx";    // <-- kaydetmek istediğin ad
//        String branch     = "BayiKanali";                                        // <-- 1. sütunda yazılacak sabit
//
//        ExcelTransformColumnsFixed.Options opt2 =new ExcelTransformColumnsFixed.Options();
//        // Gerekirse kolon indekslerini burada değiştir (0-based!)
//        opt2.inputHasHeader = true;
//        opt2.miktarRounding = "round";
//
//        ExcelTransformColumnsFixed.transform(inputPath, outputPath, branch, opt2);
//        System.out.println("Bitti: " + outputPath);



//                                      TEST
        String desktopPath = System.getProperty("user.home") + File.separator + "Desktop";
        String downloadPath = desktopPath + File.separator + "excelFile"+File.separator + "Denge";

        String outPath = desktopPath + File.separator + "excelFile";
        String outPath2=outPath;
        String baseName = "BayiKanali";
        String ext = ".xlsx";

        String timestamp = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());
        String newFileNameBayiKanali = baseName + "_" + timestamp + ext;
        outPath = outPath + File.separator + newFileNameBayiKanali;
//        ExcelProcessor processor = new ExcelProcessor(downloadPath);
//
//        int firstDataRow = 1; // 0 başlık satırı, 1 = 2.satır (Excel’de satırlar 0’dan başlar)
//        int lastRow = processor.sheet.getLastRowNum();


        ExcelMergerSimple excelMergeSimple=new ExcelMergerSimple();
        excelMergeSimple.mergeSimple(Path.of(downloadPath), Path.of(outPath));

        Thread.sleep(500);
        dosyalariSil(downloadPath, "xlsx");

        dosyalariSil(downloadPath,".xls");

        String GuncelBayiKanali= sonDegistirilenDosyayiBul(outPath2, "BayiKanali_");

        System.out.println("GuncelBayiKanali : "+ GuncelBayiKanali);
        String ReferansBayiKanali= sonDegistirilenDosyayiBul(outPath2, "BayiKanaliReferans");
        System.out.println("ReferansBayiKanali : "+ ReferansBayiKanali);

        String sourceFile = GuncelBayiKanali;

        System.out.println("sourceFile :" +sourceFile);
        String refFileBayiKanali = ReferansBayiKanali;
        System.out.println("refFileBayiKanali : "+ refFileBayiKanali);


        String sourceKeyColBayiKanali = "Stok Kodu";
        String refKeyColBayiKanali = "Bayi Kodu";

        // Kaynak -> Referans kolon eşleşmeleri
        Map<String, String> columnMapBayiKanali = new HashMap<>();
        columnMapBayiKanali.put("Stok Adı", "Label");
        columnMapBayiKanali.put("Fiyat", "Buying Price");
        columnMapBayiKanali.put("Miktar", "Stock Amount");
        columnMapBayiKanali.put("Kur Kodu", "Currency");

        //Buying Price	Currency	Stock Amount

        // Referans kolon tipleri
        // Referans kolon tipleri
        Map<String, ExcelDuseyAra.ColumnType> columnTypesBayiKanli = new HashMap<>();
        columnTypesBayiKanli.put("Buying Price", ExcelDuseyAra.ColumnType.DOUBLE);
        columnTypesBayiKanli.put("Stock Amount", ExcelDuseyAra.ColumnType.INT);
// 🔴 ÖNEMLİ: Excel'deki gerçek başlığı kullan
//        columnTypesTrendyol.put("Ürün Stok Adedi", ExcelDuseyAra.ColumnType.INT);



        Set<String> zeroFillBayiKanali = new HashSet<>();
        zeroFillBayiKanali.add("Buying Price");
// Eğer fiyatlar da 0 olsun istersen:
        zeroFillBayiKanali.add("Stock Amount");
//        zeroFillTrendyol.add("Piyasa Satış Fiyatı (KDV Dahil)");

        ExcelDuseyAra.mergeExcel(sourceFile, refFileBayiKanali, sourceKeyColBayiKanali, refKeyColBayiKanali, columnMapBayiKanali, columnTypesBayiKanli,  zeroFillBayiKanali);


//        Path refPath = Paths.get(refFileTrendyol);
//        String fileName = refPath.getFileName().toString();
//        String baseName = fileName.replaceFirst("[.][^.]+$", ""); // uzantısız
//        String ext = fileName.substring(fileName.lastIndexOf('.'));
//
//        String timestamp = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());
//        newFileNameTrendyol = baseName + "_" + timestamp + ext;
//
//        newFileNameTrendyol = outputDirPath2 + File.separator+"Trendyol"+File.separator + newFileNameTrendyol;
//        System.err.println("--------------------------------------------------------------------");
//        System.err.println("Sistemin Üretiiği En Son Trendyol Stock Guncelleme exceli : " +"\n"+newFileNameTrendyol);



    }

    public static void dosyalariSil(String pathYolu, String uzanti) {
        // Klasörü temsil eden bir File nesnesi oluştur
        File klasor = new File(pathYolu);

        // Klasör var mı ve gerçekten klasör mü diye kontrol et
        if (!klasor.exists() || !klasor.isDirectory()) {
            System.out.println("Belirtilen klasör bulunamadı: " + pathYolu);
            return;
        }

        // Uzantıyı güvenli hale getir (. yoksa başına ekle)
        if (!uzanti.startsWith(".")) {
            uzanti = "." + uzanti;
        }

        // Klasördeki tüm dosyaları listele
        File[] dosyalar = klasor.listFiles();

        if (dosyalar == null) {
            System.out.println("Klasör okunamadı veya boş: " + pathYolu);
            return;
        }

        int silinenSayisi = 0;

        // Her dosyayı tek tek kontrol et
        for (File dosya : dosyalar) {
            // Eğer bu bir dosyaysa (klasör değilse) ve uzantısı eşleşiyorsa
            if (dosya.isFile() && dosya.getName().toLowerCase().endsWith(uzanti.toLowerCase())) {
                // Dosyayı silmeye çalış
                if (dosya.delete()) {
//                    System.out.println("Silindi: " + dosya.getName());
                    silinenSayisi++;
                } else {
                    System.out.println("Silinemedi: " + dosya.getName());
                }
            }
        }

        System.out.println("Toplam silinen dosya sayısı: " + silinenSayisi);
    }

    }


