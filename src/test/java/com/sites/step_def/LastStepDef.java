package com.sites.step_def;

import com.sites.pages.BasePage;
import com.sites.pages.KadiogluPage;
import com.sites.step_def.ExcelTool.*;
import com.sites.step_def.Index.XmlToExcelExporterIndexBarkod;
import com.sites.step_def.Index.XmlToExcelExporterIndexFiyat;
import com.sites.step_def.Index.XmlToExcelExporterIndexKatalog;
import com.sites.step_def.Index.XmlToExcelExporterIndexStock;
import com.sites.step_def.N11.N11PriceStockUpdater;
import com.sites.step_def.TeknookXml.*;
import com.sites.step_def.Teknosa.MiraklOfferUpdaterSingle;
import com.sites.step_def.Trendyol.*;
import com.sites.utilities.BrowserUtilities;
import com.sites.utilities.ConfigReader;
import com.sites.utilities.Driver;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Stream;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


import static com.sites.step_def.ExcelTool.ExcelMatcher.matchAndReplace;
import static com.sites.step_def.Index.ExcelThreePhaseMerger.method;

public class LastStepDef {

    //        ExcelEslesme excelEslesme = new ExcelEslesme();

    BasePage basePage = new BasePage();
    ExcelToolkit etk=new ExcelToolkit();


    DuseyAraOverwrite duseyAraOverwrite = new DuseyAraOverwrite();
    DuseyAraOverwritenDeleteNonMatch duseyAraOverwritenDeleteNonMatch = new DuseyAraOverwritenDeleteNonMatch();

    ExcelMatcher matchAndReplace = new ExcelMatcher();


    @And("cleanup delete old and redundant files")
    public void cleanup_delete_old_and_redundant_files() {

        try {

            Path desktop = DesktopPathResolver.getDesktopDirectory();
            Path sourceDir = desktop.resolve("LastExcelFile"); // örnek kaynak klasör
            Path targetDir = desktop.resolve("PreviousDataFile");     // hedef klasör
            Path last=desktop.resolve("LatestStockList");
            String lastFile=last.toString();

            LastStepDef.remoteFile(sourceDir.toString(), targetDir.toString());

            Thread.sleep(500);
            LastStepDef.klasordekiTumDosyalariSil(sourceDir.toString());

            Path previousPath = desktop.resolve("PreviousDataFile");
            String previousFile = previousPath.toString();


            //eski method yenilendi
//               DesktopPathResolver.moveFolderContents(sourceDir, targetDir);

            DosyaTemizleyici ds =   new DosyaTemizleyici();
            DosyaIsimleTemizleyici dit = new DosyaIsimleTemizleyici();
//                ds.dosyasil(test.toString(),".xlsx",20);
//
//                Path test=desktop.resolve("TestKlasörü");
//                Path test2=desktop.resolve("TestKlasörü2");
//                dit.dosyaSilPrefixVeUzantiIle(test2.toString(),"test1","xlsx", 30);

//                dit.dosyaSilPrefixVeUzantiIle(sourceDir.toString(),"test1","xlsx", 30);
//
//                dit.dosyaSilPrefixVeUzantiIle(targetDir.toString(),"test1","xlsx", 30);

            // Index dosyaları için
            dit.dosyaSilPrefixVeUzantiIle(previousFile, "Index_", "xlsx", 30);

            // Kadioglu dosyaları için
            dit.dosyaSilPrefixVeUzantiIle(previousFile, "Kadioglu_", "xlsx", 30);

            // Oksit dosyaları için
            dit.dosyaSilPrefixVeUzantiIle(previousFile, "Oksit_", "xlsx", 30);

            // Trendyol için (Referans excelleri ve Fiyat Rekabeti dosyası)
            dit.dosyaSilPrefixVeUzantiIle(lastFile+ File.separator+"Trendyol", "Trendyol_Referans_","xlsx", 30);

            // Teknosa için (Hem tarihli referanslar hem de tekil referans dosyası)
            dit.dosyaSilPrefixVeUzantiIle(lastFile + File.separator + "Teknosa" ,"Teknosa_Referans_", "xlsx", 30);

            // N11 için (Hem tarihli referanslar hem de tekil referans dosyası)
            dit.dosyaSilPrefixVeUzantiIle(lastFile + File.separator + "N11" , "N11_Referans_", "xlsx", 30);

            // Idefix için (Referans excelleri ve NonMatch metin belgeleri)
            dit.dosyaSilPrefixVeUzantiIle(lastFile + File.separator + "Idefix", "Idefix_Referans_", "xlsx", 30);
            dit.dosyaSilPrefixVeUzantiIle(lastFile + File.separator + "Idefix", "NonMatch_", "txt", 30);

            // HepsiBurada için (Fiyat ve Stok güncelleme dosyaları ayrı ayrı)
            dit.dosyaSilPrefixVeUzantiIle(lastFile + File.separator + "HepsiBurada", "HB-FiyatGuncellemeReferans_", "xlsx", 30);
            dit.dosyaSilPrefixVeUzantiIle(lastFile + File.separator + "HepsiBurada", "HB-StokGuncellemeReferans_", "xlsx", 30);

            // PttAvm için (Tarih bazlı referans dosyaları)
            dit.dosyaSilPrefixVeUzantiIle(lastFile + File.separator + "PttAvm", "PttAvm_Referans_", "xlsx", 30);

//                ds.dosyasil(sourceDir.toString(),".xlsx",20);
//
//                ds.dosyasil(targetDir.toString(),".xlsx",20);
//
//                ds.dosyasil(lastFile+ File.separator+"HepsiBurada",".xlsx", 20);
//
//                ds.dosyasil(lastFile+ File.separator+"N11",".xlsx", 20);
//
//                ds.dosyasil(lastFile+ File.separator+"Idefix",".xlsx", 20);
//
//                ds.dosyasil(lastFile+ File.separator+"PttAvm",".xlsx", 20);
//
//                ds.dosyasil(lastFile+ File.separator+"Teknosa",".xlsx", 20);
//
//                ds.dosyasil(lastFile+ File.separator+"Trendyol",".xlsx", 20);
//
//                ds.dosyasil(lastFile+ File.separator+"excelFileFull",".xlsx", 20);
//
////                ds.dosyasil(lastFile+ File.separator+"LastExcelFile",".xlsx", 20);
//
//                ds.dosyasil(lastFile+ File.separator+"excelFile",".xlsx", 20);

        } catch (Exception e) {
            System.out.println(e);
        }

    }

    @Then("Compare two excel spreadsheets and replace matching values.")
    public void compare_two_excel_spreadsheets_and_replace_matching_values() throws Exception {


        matchAndReplace("C:\\Users\\Yns\\Downloads\\EnDusukFiyatlar.xlsx", "Stock Code", "Buying Price",
                "C:\\Users\\Yns\\Downloads\\test.xlsx", "Barkod", "Guncel");

//        if (args.length == 6) {
//            matchAndReplace(args[0], args[1], args[2], args[3], args[4], args[5]);
//        } else {
//            System.out.println("Kullanım: java ExcelMatcher <path1> <eslesmeSutun> <changeReferans> <path2> <aranaSutun> <degistirilecekSutun>");
//        }
    }


    String TumStokExcel;

    @Given("Compare prices of Excel in the folder")
    public void compare_prices_of_excel_in_the_folder() throws Exception {


        Path desktop = DesktopPathResolver.getDesktopDirectory();
        Path outputDirPath2 = desktop.resolve("LastExcelFile");
        String inputFolderStr = outputDirPath2.toString();


        etk.checkExcelContent(outputDirPath2.toString(), "Kadioglu");
        // İstediğiniz klasör yolunu girin
        // Örnek *platform bağımsız* kullanım: Path.of("/home/kullanici/Downloads/excels")

        // 2) Eşik değeri (T)
        int threshold = 3;

        // 3) Çıkış klasörü: Masaüstü/LatestStockList (yoksa oluşturulur). Tüm işletim sistemleri için çözüm içerir.
        Path baseOutDir = ensureLatestStockListOnDesktop();
        Path outEnDusuk = baseOutDir.resolve("EnDusukFiyatlar.xlsx");
        Path outBiten = baseOutDir.resolve("StokBitenler.xlsx");

        // --- ÇALIŞTIR ---
        Path inputDir = Paths.get(inputFolderStr);
        ExcelComparator excelComparator = new ExcelComparator();
        excelComparator.process(inputDir, threshold, outEnDusuk, outBiten);

        BrowserUtilities.staticWait(2);
//            Path desktop = resolveDesktop();

        Path target = desktop.resolve("LatestStockList");
        Path input = target.resolve("EnDusukFiyatlar.xlsx");
        String excelPath = input.toString();

        String outputXmlPath = target.resolve("EnDusukFiyatlar.xml").toString();

        ExcelToXmlConverter.ExcelToXmlConverter(excelPath, outputXmlPath);
//        System.out.println("Tamamlandı.\nEnDusukFiyatlar → " + outEnDusuk + "\nStokBitenler → " + outBiten);

        Path output2 = target.resolve("SatisFiyatlar.xlsx");
        String outPut3 = outputXmlPath.toString();

//        try {
//            processBuyingPriceColumn(outputXmlPath, outPut3, "Buying Price");
//        } catch (Exception e) {
//
//            e.printStackTrace();
//        }

        String ana = outEnDusuk.toString();
        String kaynak = outBiten.toString();

        // NOT: Çalıştırmadan önce 'ana_dosya.xlsx' ve 'eklenecek_dosya.xlsx' dosyalarının var olduğundan emin olun!

        System.out.println("--- 3 Boş Satır ile Birleştirme ---");
        TumStokExcel = excelBirlestirme(ana, kaynak, 0,"Stock Amount",3);
//
//        System.out.println("\n--- 0 Boş Satır ile Birleştirme ---");
//        // Çıktı dosyası adı bu sefer '_BIRLESMIS.xlsx' olarak belirlenir.
//        excelBirleştirme(ana, kaynak, 0);
//


        // EnDusuk fiyat xslx  kdv dahil bayi alış fiyatlarının eklenmesi

//        String excelFile=outEnDusuk .toString();
//        try {
//            // LÜTFEN KENDİ DOSYA YOLUNUZU BURAYA YAZIN
//            processAndSaveSafely(excelFile);
//        } catch (IOException e) {
//            // main metodunda hata yazdırılır.
//            e.printStackTrace();
//        }
    }

    String newFileNameTrendyol;
    String newFileNamePtt;
    String newFileNameIdefix;
    String newFileNameN11;

    @Then("Create store Excels according to current status")
    public void createStoreExcelsAccordingToCurrentStatus() throws Exception {

        // ------------------------------------------------------------------------------------------------------------
        // ------------------------------------------------------------------------------------------------------------
        // TRENDYOL EXCELİ GUNCEL VERİLERLE ESLESTİRME
        // ------------------------------------------------------------------------------------------------------------
        // ------------------------------------------------------------------------------------------------------------
        String sourceFile = TumStokExcel;
//        System.out.println("Source File : " + sourceFile);

        Path desktop = DesktopPathResolver.getDesktopDirectory();
        String outputDirPath2 = desktop.resolve("LatestStockList").toString();

        sourceFile = outputDirPath2 + File.separator+"EnDusukFiyatlar_TamListe.xlsx";
        System.out.println("İşlem yapılacak ana kaynak dosyası : " + sourceFile);
        String refFileTrendyol = outputDirPath2 +File.separator+ "Trendyol"+File.separator+"Trendyol_Referans.xlsx";
//        System.out.println("Trednyol Referans Excelinin Path : "+ refFile);


        String sourceKeyCol = "Stock Code";
        String refKeyCol = "Barkod";

        // Kaynak -> Referans kolon eşleşmeleri
        Map<String, String> columnMapTrendyol = new HashMap<>();
        columnMapTrendyol.put("Buying Price", "Trendyol'da Satılacak Fiyat (KDV Dahil)");
        columnMapTrendyol.put("Buying Price COPY", "Piyasa Satış Fiyatı (KDV Dahil)");
        columnMapTrendyol.put("Stock Amount", "Ürün Stok Adedi");

        // Referans kolon tipleri
        // Referans kolon tipleri
        Map<String, ExcelDuseyAra.ColumnType> columnTypesTrendyol = new HashMap<>();
        columnTypesTrendyol.put("Trendyol'da Satılacak Fiyat (KDV Dahil)", ExcelDuseyAra.ColumnType.DOUBLE);
        columnTypesTrendyol.put("Piyasa Satış Fiyatı (KDV Dahil)", ExcelDuseyAra.ColumnType.DOUBLE);
// 🔴 ÖNEMLİ: Excel'deki gerçek başlığı kullan
        columnTypesTrendyol.put("Ürün Stok Adedi", ExcelDuseyAra.ColumnType.INT);



        Set<String> zeroFillTrendyol = new HashSet<>();
        zeroFillTrendyol.add("Ürün Stok Adedi");
// Eğer fiyatlar da 0 olsun istersen:
        zeroFillTrendyol.add("Trendyol'da Satılacak Fiyat (KDV Dahil)");
        zeroFillTrendyol.add("Piyasa Satış Fiyatı (KDV Dahil)");

        ExcelDuseyAra.mergeExcel(sourceFile, refFileTrendyol, sourceKeyCol, refKeyCol, columnMapTrendyol, columnTypesTrendyol,  zeroFillTrendyol);


        Path refPath = Paths.get(refFileTrendyol);
        String fileName = refPath.getFileName().toString();
        String baseName = fileName.replaceFirst("[.][^.]+$", ""); // uzantısız
        String ext = fileName.substring(fileName.lastIndexOf('.'));

        String timestamp = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());
        newFileNameTrendyol = baseName + "_" + timestamp + ext;

        newFileNameTrendyol = outputDirPath2 + File.separator+"Trendyol"+File.separator + newFileNameTrendyol;
        System.err.println("--------------------------------------------------------------------");
//        System.err.println("Sistemin Üretiiği En Son Trendyol Stock Guncelleme exceli : " +"\n"+newFileNameTrendyol);


        // ------------------------------------------------------------------------------------------------------------
        // ------------------------------------------------------------------------------------------------------------
        // TEKNOSA EXCELİ GUNCEL VERİLERLE ESLESTİRME
        // ------------------------------------------------------------------------------------------------------------
        // ------------------------------------------------------------------------------------------------------------


        String refFileTeknosa = outputDirPath2 +File.separator+ "Teknosa"+File.separator+"Teknosa_Referans.xlsx";
//        System.out.println("refFile : "+ refFileTeknosa);

        String refKeyColTeknosa = "EAN";

        // Kaynak -> Referans kolon eşleşmeleri
        Map<String, String> columnMapTeknosa = new HashMap<>();
        columnMapTeknosa.put("Buying Price", "price");

        columnMapTeknosa.put("Stock Amount", "quantity");

        // Referans kolon tipleri
        Map<String, ExcelDuseyAra.ColumnType> columnTypesTeknosa = new HashMap<>();
        columnTypesTeknosa.put("price", ExcelDuseyAra.ColumnType.DOUBLE);
        columnTypesTeknosa.put("quantity", ExcelDuseyAra.ColumnType.INT);

        Set<String> zeroFillTeknosa = new HashSet<>();
        zeroFillTeknosa.add("quantity");

        ExcelDuseyAra.mergeExcel(sourceFile, refFileTeknosa, sourceKeyCol, refKeyColTeknosa, columnMapTeknosa, columnTypesTeknosa, zeroFillTeknosa);

//        String ext = refPath.toString().substring(refPath.toString().lastIndexOf('.'));
//        String timestamp = new SimpleDateFormat("HHmmddMMyy", new Locale("tr", "TR")).format(new Date());
//        String newFileName = baseName + "_" + timestamp + ext;
//        Path newPath = refPath.getParent().resolve(newFileName);


        System.err.println("--------------------------------------------------------------------------------");
//        ---------------------------------------------------------------------------------------------------
//                   PttAvm EXCELİ GUNCEL VERİLERLE ESLESTİRME
//          ------------------------------------------------------------------------------------------------------------
        // ------------------------------------------------------------------------------------------------------------

//        System
        sourceFile = outputDirPath2 +File.separator+"EnDusukFiyatlar_TamListe.xlsx";
//        System.out.println("İşlem yapılacak ana kaynak dosyası : " + sourceFile);
        String refFilePtt = outputDirPath2 + File.separator+"PttAvm"+File.separator+"PttAvm_Referans.xlsx";
//        System.out.println("Trednyol Referans Excelinin Path : "+ refFile);


        String sourceKeyColPtt = "Stock Code";
        String refKeyColPtt = "Barkod";

        // Kaynak -> Referans kolon eşleşmeleri
        Map<String, String> columnMapPtt = new HashMap<>();
        columnMapPtt.put("Buying Price", "KDV Dahil Satış Fiyatı");

        columnMapPtt.put("Stock Amount", "Stok");

        // Referans kolon tipleri
        Map<String, ExcelDuseyAra.ColumnType> columnTypesPtt = new HashMap<>();
        columnTypesPtt.put("KDV Dahil Satış Fiyatı", ExcelDuseyAra.ColumnType.DOUBLE);
        columnTypesPtt.put("Stok", ExcelDuseyAra.ColumnType.INT);
        Set<String> zeroFillPtt = new HashSet<>();
        zeroFillPtt.add("Stok");

        ExcelDuseyAra.mergeExcel(sourceFile, refFilePtt, sourceKeyColPtt, refKeyColPtt, columnMapPtt, columnTypesPtt, zeroFillPtt);


        Path refPathPtt = Paths.get(refFilePtt);
        String fileNamePtt = refPathPtt.getFileName().toString();
        String baseNamePtt = fileNamePtt.replaceFirst("[.][^.]+$", ""); // uzantısız
        String extPtt = fileNamePtt.substring(fileName.lastIndexOf('.'));

        String timestampPtt = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());
        newFileNamePtt = baseNamePtt + "_" + timestamp + extPtt;

        newFileNamePtt = outputDirPath2 +File.separator+ "PttAVM"+File.separator + newFileNamePtt;
        System.err.println("--------------------------------------------------------------------");


//                              HepsiBurada EXCELİ GUNCEL VERİLERLE ESLESTİRME
//          ------------------------------------------------------------------------------------------------------------
//          ------------------------------------------------------------------------------------------------------------

//        System
        sourceFile = outputDirPath2+File.separator + "EnDusukFiyatlar_TamListe.xlsx";
//        System.out.println("İşlem yapılacak ana kaynak dosyası : " + sourceFile);
        String refFileHBStock = outputDirPath2+File.separator + "HepsiBurada"+File.separator+"HB-StokGuncellemeReferans.xlsx";
//        System.out.println("Trednyol Referans Excelinin Path : "+ refFile);

        String sourceKeyColHBstock = "Stock Code";
        String refKeyColHBstock = "Barkod";

        // Kaynak -> Referans kolon eşleşmeleri
        Map<String, String> columnMapHBstock = new HashMap<>();
//        columnMapPtt.put("Buying Price", "KDV Dahil Satış Fiyatı");

        columnMapHBstock.put("Stock Amount", "Stok");

        // Referans kolon tipleri
        Map<String, ExcelDuseyAra.ColumnType> columnTypesHBstock = new HashMap<>();
//        columnTypesPtt.put("KDV Dahil Satış Fiyatı", ExcelDuseyAra.ColumnType.DOUBLE);
        columnTypesHBstock.put("Stok", ExcelDuseyAra.ColumnType.INT);
        Set<String> zeroFillHbStok = new HashSet<>();
        zeroFillHbStok.add("Stok");


        ExcelDuseyAra.mergeExcel(sourceFile, refFileHBStock, sourceKeyColHBstock, refKeyColHBstock, columnMapHBstock, columnTypesHBstock, zeroFillHbStok);

        //--------------------------------------------HB FİYAT---------------------------

//        sourceFile = outputDirPath2 +File.separator+ "EnDusukFiyatlar_TamListe.xlsx";
////        System.out.println("İşlem yapılacak ana kaynak dosyası : " + sourceFile);
//        String refFileHBFiyat = outputDirPath2+File.separator + "HepsiBurada"+File.separator+"HB-FiyatGuncellemeReferans.xlsx";
////        System.out.println("Trednyol Referans Excelinin Path : "+ refFile);
//
//
//        String sourceKeyColHBfiyat = "Stock Code";
//        String refKeyColHBfiyat = "Barkod";
//
//        // Kaynak -> Referans kolon eşleşmeleri
//        Map<String, String> columnMapHBfiyat = new HashMap<>();
//        columnMapHBfiyat.put("Buying Price", "Fiyat");
//
////        columnMapHBfiyat.put("Stock Amount", "Stok");
//
//        // Referans kolon tipleri
//        Map<String, ExcelDuseyAra.ColumnType> columnTypesHBfiyat = new HashMap<>();
////        columnTypesPtt.put("KDV Dahil Satış Fiyatı", ExcelDuseyAra.ColumnType.DOUBLE);
//        columnTypesHBfiyat.put("Fiyat", ExcelDuseyAra.ColumnType.DOUBLE);
//
//        Set<String> zeroFillHbFiyat = new HashSet<>();
////        zeroFillHbFiyat.add("price");
//
//        ExcelDuseyAra.mergeExcel(sourceFile, refFileHBFiyat, sourceKeyColHBfiyat, refKeyColHBfiyat, columnMapHBfiyat, columnTypesHBfiyat, zeroFillHbFiyat);
//

        //--------------------------------------------HB FİYAT GÜNCELLEME---------------------------

        sourceFile = outputDirPath2 + File.separator + "EnDusukFiyatlar_TamListe.xlsx";
        String refFileHBFiyat = outputDirPath2 + File.separator + "HepsiBurada" + File.separator + "HB-FiyatGuncellemeReferans.xlsx";

        String sourceKeyColHBfiyat = "Stock Code";
        String refKeyColHBfiyat = "Barkod";

// Kaynak -> Referans kolon eşleşmeleri
        Map<String, String> columnMapHBfiyat = new HashMap<>();
        columnMapHBfiyat.put("Buying Price", "Fiyat");

// Referans kolon tipleri
        Map<String, ExcelDuseyAra.ColumnType> columnTypesHBfiyat = new HashMap<>();
// // DÜZELTME: Trendyol örneğindeki gibi net tanımlama yapıldı
        columnTypesHBfiyat.put("Fiyat", ExcelDuseyAra.ColumnType.DOUBLE);

// // DÜZELTME: Trendyol örneğindeki gibi ZeroFill seti dolduruldu
        Set<String> zeroFillHbFiyat = new HashSet<>();
        zeroFillHbFiyat.add("Fiyat");

// Excel Birleştirme İşlemi
        ExcelDuseyAra.mergeExcel(sourceFile, refFileHBFiyat, sourceKeyColHBfiyat, refKeyColHBfiyat, columnMapHBfiyat, columnTypesHBfiyat, zeroFillHbFiyat);

// // DÜZELTME: AŞAĞIDAKİ KISIM SENİN KODUNDA TAMAMEN EKSİKTİ (Trendyol Örneğine göre eklendi)
        Path refPathHBFiyat = Paths.get(refFileHBFiyat);
        String fileNameHBFiyat = refPathHBFiyat.getFileName().toString();
        String baseNameHBFiyat = fileNameHBFiyat.replaceFirst("[.][^.]+$", ""); // uzantısız
        String extHBFiyat = fileNameHBFiyat.substring(fileNameHBFiyat.lastIndexOf('.'));

// Zaman damgası oluşturma
        String timestampHBFiyat = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());
        String newFileNameHBFiyat = baseNameHBFiyat + "_" + timestampHBFiyat + extHBFiyat;

// Çıktı yolunu belirleme
        newFileNameHBFiyat = outputDirPath2 + File.separator + "HepsiBurada" + File.separator + newFileNameHBFiyat;

        System.err.println("--------------------------------------------------------------------");
        System.out.println("Sistemin Ürettiği En Son HB Fiyat Guncelleme exceli : " + newFileNameHBFiyat);
        // ------------------------------------------------------------------------------------------------------------
        // ------------------------------------------------------------------------------------------------------------
        // IDEFİX EXCELİ GUNCEL VERİLERLE ESLESTİRME
        // ------------------------------------------------------------------------------------------------------------
        // ------------------------------------------------------------------------------------------------------------
        sourceFile = TumStokExcel;
//        System.out.println("Source File : " + sourceFile);

        desktop = DesktopPathResolver.getDesktopDirectory();
//        outputDirPath2 = desktop.resolve("LatestStockList").toString();
//
//        sourceFile = outputDirPath2+File.separator + "EnDusukFiyatlar_TamListe.xlsx";
//        System.out.println("İşlem yapılacak ana kaynak dosyası : " + sourceFile);
//        String refFileIdefix = outputDirPath2+File.separator + "Idefix"+File.separator+"Idefix_Referans.xlsx";
////        System.out.println("Trednyol Referans Excelinin Path : "+ refFile);
//
//
//        String sourceKeyColIdefix = "Stock Code";
//        String refKeyColIdefix = "Barkod";
//
//        // Kaynak -> Referans kolon eşleşmeleri
//        Map<String, String> columnMapIdefix = new HashMap<>();
//        columnMapIdefix.put("Buying Price", "İdefix Satış Fiyatı");
//        columnMapIdefix.put("Buying Price COPY", "Piyasa Satış Fiyatı");
//        columnMapIdefix.put("Stock Amount", "Ürün Stok Adedi");
//
//        // Referans kolon tipleri
//        Map<String, ExcelDuseyAraDeleteNonMatch.ColumnType> columnTypesIdefix = new HashMap<>();
//        columnTypesIdefix.put("İdefix Satış Fiyatı", ExcelDuseyAraDeleteNonMatch.ColumnType.DOUBLE);
//        columnTypesIdefix.put("Ürün Stok Adedi", ExcelDuseyAraDeleteNonMatch.ColumnType.INT);
//        columnTypesIdefix.put("Piyasa Satış Fiyatı", ExcelDuseyAraDeleteNonMatch.ColumnType.DOUBLE);
//
//        ExcelDuseyAraDeleteNonMatch.mergeExcel(sourceFile, refFileIdefix, sourceKeyColIdefix, refKeyColIdefix, columnMapIdefix, columnTypesIdefix);
//
//
//        Path refPathIdefix = Paths.get(refFileIdefix);
//        String fileNameIdefix = refPathIdefix.getFileName().toString();
//        String baseNameIdefix = fileNameIdefix.replaceFirst("[.][^.]+$", ""); // uzantısız
//        String extIdefix = fileNameIdefix.substring(fileNameIdefix.lastIndexOf('.'));
//
//        String timestampIdefix = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());
//        newFileNameIdefix = baseNameIdefix + "_" + timestampIdefix + extIdefix;
//
//        newFileNameIdefix = outputDirPath2 + File.separator+"Idefix"+File.separator + newFileNameIdefix;
//        System.err.println("--------------------------------------------------------------------");
////        System.err.println("Sistemin Üretiiği En Son Trendyol Stock Guncelleme exceli : " +"\n"+newFileNameTrendyol);


        desktop = DesktopPathResolver.getDesktopDirectory();
        outputDirPath2 = desktop.resolve("LatestStockList").toString();

        sourceFile = outputDirPath2 + File.separator + "EnDusukFiyatlar_TamListe.xlsx";
        System.out.println("İşlem yapılacak ana kaynak dosyası : " + sourceFile);
        String refFileIdefix = outputDirPath2 + File.separator + "Idefix" + File.separator + "Idefix_Referans.xlsx";

        String sourceKeyColIdefix = "Stock Code";
        String refKeyColIdefix = "Barkod";

        // Kaynak -> Referans kolon eşleşmeleri
        Map<String, String> columnMapIdefix = new HashMap<>();
        columnMapIdefix.put("Buying Price", "İdefix Satış Fiyatı");
        columnMapIdefix.put("Buying Price COPY", "Piyasa Satış Fiyatı");
        columnMapIdefix.put("Stock Amount", "Ürün Stok Adedi");

        // Referans kolon tipleri
        // // DÜZELTME: Örnek koda göre ExcelDuseyAra sınıfı üzerinden tip eşlemesi yapıldı
        Map<String, ExcelDuseyAra.ColumnType> columnTypesIdefix = new HashMap<>();
        columnTypesIdefix.put("İdefix Satış Fiyatı", ExcelDuseyAra.ColumnType.DOUBLE);
        columnTypesIdefix.put("Ürün Stok Adedi", ExcelDuseyAra.ColumnType.INT);
        columnTypesIdefix.put("Piyasa Satış Fiyatı", ExcelDuseyAra.ColumnType.DOUBLE);

        // // DÜZELTME: Örnek koddaki gibi ZeroFill seti oluşturuldu (Eksikti)
        Set<String> zeroFillIdefix = new HashSet<>();
        zeroFillIdefix.add("Ürün Stok Adedi");
        zeroFillIdefix.add("İdefix Satış Fiyatı");
        zeroFillIdefix.add("Piyasa Satış Fiyatı");

        // // DÜZELTME: Eksik olan zeroFillIdefix parametresi metoda eklendi
        // // NOT: Sınıf ismi örnek koddaki gibi ExcelDuseyAra yapıldı
        ExcelDuseyAra.mergeExcel(sourceFile, refFileIdefix, sourceKeyColIdefix, refKeyColIdefix, columnMapIdefix, columnTypesIdefix, zeroFillIdefix);

        Path refPathIdefix = Paths.get(refFileIdefix);
        String fileNameIdefix = refPathIdefix.getFileName().toString();
        String baseNameIdefix = fileNameIdefix.replaceFirst("[.][^.]+$", ""); // uzantısız
        String extIdefix = fileNameIdefix.substring(fileNameIdefix.lastIndexOf('.'));

        // // DÜZELTME: Zaman damgası formatı örnek kodla birebir eşitlendi
        String timestampIdefix = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());
        newFileNameIdefix = baseNameIdefix + "_" + timestampIdefix + extIdefix;

        newFileNameIdefix = outputDirPath2 + File.separator + "Idefix" + File.separator + newFileNameIdefix;
        System.err.println("--------------------------------------------------------------------");
        System.out.println("Sistemin Ürettiği En Son Idefix Stock Guncelleme exceli : " + newFileNameIdefix);

        // ------------------------------------------------------------------------------------------------------------
        // ------------------------------------------------------------------------------------------------------------
        // N11 EXCELİ GUNCEL VERİLERLE ESLESTİRME
        // ------------------------------------------------------------------------------------------------------------
        // ------------------------------------------------------------------------------------------------------------
        sourceFile = TumStokExcel;
//        System.out.println("Source File : " + sourceFile);

        desktop = DesktopPathResolver.getDesktopDirectory();
        outputDirPath2 = desktop.resolve("LatestStockList").toString();

        sourceFile = outputDirPath2 + File.separator + "EnDusukFiyatlar_TamListe.xlsx";
        System.out.println("İşlem yapılacak ana kaynak dosyası : " + sourceFile);
        String refFileN11 = outputDirPath2 +File.separator+ "N11"+File.separator+"N11_Referans.xlsx";
//        System.out.println("Trednyol Referans Excelinin Path : "+ refFile);


        String sourceKeyColN11 = "Stock Code";
        String refKeyColN11 = "Stok Kodu";

        // Kaynak -> Referans kolon eşleşmeleri
        Map<String, String> columnMapN11 = new HashMap<>();
        columnMapN11.put("Buying Price", "Piyasa Satış Fiyatı (KDV Dahil)");
        columnMapN11.put("Buying Price COPY", "N11 Satış Fiyatı (KDV Dahil)");
        columnMapN11.put("Stock Amount", "Stok");

        // Referans kolon tipleri
        Map<String, ExcelDuseyAraDeleteNonMatch.ColumnType> columnTypesN11 = new HashMap<>();
        columnTypesN11.put("Piyasa Satış Fiyatı (KDV Dahil)", ExcelDuseyAraDeleteNonMatch.ColumnType.DOUBLE);
        columnTypesN11.put("N11 Satış Fiyatı (KDV Dahil)", ExcelDuseyAraDeleteNonMatch.ColumnType.INT);
        columnTypesN11.put("Stok", ExcelDuseyAraDeleteNonMatch.ColumnType.DOUBLE);

        ExcelDuseyAraDeleteNonMatch.mergeExcel(sourceFile, refFileN11, sourceKeyColN11, refKeyColN11, columnMapN11, columnTypesN11);

        Path refPathN11 = Paths.get(refFileN11);
        String fileNameN11 = refPathN11.getFileName().toString();
        String baseNameN11 = fileNameN11.replaceFirst("[.][^.]+$", ""); // uzantısız
        String extN11 = fileNameN11.substring(fileNameN11.lastIndexOf('.'));

        String timestampN11 = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());
        newFileNameN11 = baseNameN11 + "_" + timestampN11 + extN11;

        newFileNameN11 = outputDirPath2 + File.separator+"N11"+File.separator + newFileNameN11;
        System.err.println("--------------------------------------------------------------------");
//      System.err.println("Sistemin Üretiiği En Son Trendyol Stock Guncelleme exceli : " +"\n"+newFileNameTrendyol);

    }

    @Given("Matching price competition with reference excel")
    public void matching_price_competition_with_reference_excel() throws Exception {

        Path desktop = DesktopPathResolver.getDesktopDirectory();
        String outputDirPath2 = desktop.resolve("LatestStockList").toString();
        String refFile2 = outputDirPath2 + File.separator+"Trendyol";
//        String Fiyat = outputDirPath2+"\\Trendyol\\Trendyol_Fiyat_Rekabeti.xlsx";

        BrowserUtilities.staticWait(1);
        Thread.sleep(500);
        String update = sonDegistirilenDosyayiBul(refFile2, ".xlsx");

//        String update = "C:\\Users\\Yns\\Desktop\\LatestStockList\\Trendyol\\Trendyol_Referans_1645290925.xlsx";
        String reference = outputDirPath2 +File.separator+ "Trendyol"+File.separator+"Trendyol_Fiyat_Rekabeti.xlsx";
        String updateKey = "Barkod";
        String refKey = "Buybox kazanan barkod";

        Map<String, String> mappings = new LinkedHashMap<>();
//        mappings.put("Buybox kazanan teklif", "Piyasa Satış Fiyatı (KDV Dahil)");
        mappings.put("Buybox kazanan teklif", "Trendyol'da Satılacak Fiyat (KDV Dahil)");

        Map<String, CellType> targetTypes = new HashMap<>();
//        targetTypes.put("Piyasa Satış Fiyatı (KDV Dahil)", CellType.NUMERIC);
        targetTypes.put("Trendyol'da Satılacak Fiyat (KDV Dahil)", CellType.NUMERIC);

        duseyAraOverwrite.updateInPlace(update, reference, updateKey, refKey, mappings, targetTypes, DuseyAraOverwrite.MatchMode.EXACT);


        //        ----------------------------------------------------------------------------


//        Thread.sleep(500);
//        String update2 = sonDegistirilenDosyayiBul(refFile2, ".xlsx");
//
//        String reference2 = outputDirPath2 +File.separator+ "Trendyol"+File.separator+"Trendyol_Fiyat_Rekabeti.xlsx";
//        String updateKey2 = "Barkod";
//        String refKey2 = "Buybox kazanan barkod";
//
//
//        Map<String, String> mappings2 = new LinkedHashMap<>();
//
//        mappings.put("Buybox kazanan teklif", "Piyasa Satış Fiyatı (KDV Dahil)");
//
//        Map<String, CellType> targetTypes2 = new HashMap<>();
//
//        targetTypes.put("Piyasa Satış Fiyatı (KDV Dahil))", CellType.NUMERIC);
//
//        duseyAraOverwrite.updateInPlace(update2, reference2, updateKey2, refKey2, mappings2, targetTypes2, DuseyAraOverwrite.MatchMode.EXACT);
//
//
//        //     -----------------------------------------------------------------------------------
//
        //                Teknosa Fiyat Rekabet


//        String refFileTeknosa = outputDirPath2 +File.separator+ "Teknosa";
////        String Fiyat = outputDirPath2+"\\Trendyol\\Trendyol_Fiyat_Rekabeti.xlsx";
//
//        BrowserUtilities.staticWait(1);
//        Thread.sleep(500);
//        String updateTekonosa = sonDegistirilenDosyayiBul(refFileTeknosa);
//
////        String update = "C:\\Users\\Yns\\Desktop\\LatestStockList\\Trendyol\\Trendyol_Referans_1645290925.xlsx";
//        String referenceTeknosa = outputDirPath2 +File.separator+ "Teknosa"+File.separator+"Teknosa_Fiyat_Rekabeti.xlsx";
//        String updateKeyTeknosa = "EAN";
//        String refKeyTeknosa = "EAN";
//
//        Map<String, String> mappingTeknosa = new LinkedHashMap<>();
////        mappings.put("Buybox kazanan teklif", "Piyasa Satış Fiyatı (KDV Dahil)");
//        mappingTeknosa.put("price", "price");
//
//        Map<String, CellType> targetTypesTeknosa = new HashMap<>();
////        targetTypes.put("Piyasa Satış Fiyatı (KDV Dahil)", CellType.NUMERIC);
//        targetTypes.put("price", CellType.NUMERIC);
//
//        duseyAraOverwrite.updateInPlace(updateTekonosa, referenceTeknosa, updateKeyTeknosa, refKeyTeknosa, mappingTeknosa, targetTypesTeknosa, DuseyAraOverwrite.MatchMode.EXACT);

    }


    @And("Price and stock updates with Trendyol API")
    public void priceAndStockUpdatesWithTrendyolAPI() throws Exception {

        System.err.println("Trendyol Stock Guncelleme");
        Thread.sleep(500);
        Path desktop = DesktopPathResolver.getDesktopDirectory();
        String outputDirPath2 = desktop.resolve("LatestStockList").toString();
        String refFile2 = outputDirPath2 + File.separator+"Trendyol";

        String update = sonDegistirilenDosyayiBul(refFile2);

        System.out.println("update : " + update);

//        TrendyolStockPriceUpdater.uploadExcelAndSend(update);
//        TrendyolIntegrationUtils.uploadExcelAndSend(update);

        List<String> batchIds = TrendyolStockPriceUpdater.uploadExcelAndSend(update);
        System.out.println("Tamamlandı. Batch count: " + batchIds.size());
        batchIds.forEach(System.out::println);

//        TrendyolZeroStockSender trendyolZeroStockSender=new TrendyolZeroStockSender();
//
//        String update2 = sonDegistirilenDosyayiBul(refFile2, ".txt");
//
//        trendyolZeroStockSender.sendZeroStockFromTxt(update2);

        System.err.println("-------------------------------------------------------------------------------");
    }


    @And("Price and stock updates with Teknosa API")
    public void priceAndStockUpdatesWithTeknosaAPI() throws Exception {

        System.err.println("Teknosa Stock guncellem");
        Thread.sleep(500);
        Path desktop = DesktopPathResolver.getDesktopDirectory();
        String outputDirPath2 = desktop.resolve("LatestStockList").toString();
        String refFile2 = outputDirPath2 +File.separator+ "Teknosa";

        String update = sonDegistirilenDosyayiBul(refFile2);

        try {
            // Config çek (önce mevcut ConfigReader.get(...) varsa onu dener)
//            Properties cfg = loadConfigWithFallback();

            String apiKey = ConfigReader.get("TeknosaApiKey");
            String baseUrl = ConfigReader.get("TeknosaMiraklBaseUrl");
            String shopId = ConfigReader.get("TeknosaShopId");
            String excelFile = update;
            String importMode = ("PARTIAL_UPDATE");

            if (apiKey == null || baseUrl == null || shopId == null) {
                System.err.println("HATA: config içinde TeknosApiKey / TeknosMiraklBaseUrl / TeknosaShopId eksik. config.properties veya ConfigReader.get(...) kullanın.");
                return;
            }

            MiraklOfferUpdaterSingle app = new MiraklOfferUpdaterSingle(apiKey, baseUrl, shopId, excelFile, importMode);
            app.run();
        } catch (Exception e) {
            System.err.println("Beklenmeyen hata:");
            e.printStackTrace();
        }
    }

    @And("Price and stock updates with N11 API")
    public void priceAndStockUpdatesWithN11API() throws Exception {

        System.err.println("N11 Stock güncelleme");
        Thread.sleep(500);
        Path desktop = DesktopPathResolver.getDesktopDirectory();
        String outputDirPath2 = desktop.resolve("LatestStockList").toString();
        String refFile2 = outputDirPath2 +File.separator+ "N11";

        String update = sonDegistirilenDosyayiBul(refFile2, "xlsx");

        N11PriceStockUpdater.runBatchUpdateFromExcel(update);
    }

    /**
     * Masaüstü/LatestStockList klasörünü oluşturup geri döndürür.
     */
    static Path ensureLatestStockListOnDesktop() throws IOException {
        Path desktop = resolveDesktop();
        Path target = desktop.resolve("LatestStockList");
        Files.createDirectories(target);
        return target;
    }

    /**
     * Platforma duyarlı Masaüstü çözümlemesi.
     * Windows: USERPROFILE/Desktop veya OneDrive/Desktop
     * macOS  : ~/Desktop
     * Linux  : XDG_DESKTOP_DIR ( ~/.config/user-dirs.dirs ) veya ~/Desktop; yoksa ~
     */
    static Path resolveDesktop() throws IOException {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        Path home = Paths.get(System.getProperty("user.home"));
        Map<String, String> env = System.getenv();

        if (os.contains("win")) {
            List<Path> candidates = new ArrayList<>();
            String userProfile = env.get("USERPROFILE");
            if (userProfile != null) candidates.add(Paths.get(userProfile, "Desktop"));
            String oneDrive = env.get("OneDrive");
            if (oneDrive != null) candidates.add(Paths.get(oneDrive, "Desktop"));
            String oneDriveConsumer = env.get("OneDriveConsumer");
            if (oneDriveConsumer != null) candidates.add(Paths.get(oneDriveConsumer, "Desktop"));
            candidates.add(home.resolve("Desktop"));
            for (Path p : candidates) if (Files.exists(p)) return p;
            return home; // son çare
        }
        if (os.contains("mac")) {
            Path desktop = home.resolve("Desktop");
            return Files.exists(desktop) ? desktop : home;
        }
        // Linux / Unix
        Path xdg = parseXdgDesktopDir(home);
        if (xdg != null && Files.exists(xdg)) return xdg;
        Path desktop = home.resolve("Desktop");
        return Files.exists(desktop) ? desktop : home;
    }

    /**
     * Linux için ~/.config/user-dirs.dirs dosyasından XDG_DESKTOP_DIR değerini okur.
     */
    private static Path parseXdgDesktopDir(Path home) {
        try {
            Path cfg = home.resolve(".config").resolve("user-dirs.dirs");
            if (!Files.exists(cfg)) return null;
            for (String line : Files.readAllLines(cfg, StandardCharsets.UTF_8)) {
                String t = line.trim();
                if (!t.startsWith("XDG_DESKTOP_DIR")) continue;
                int eq = t.indexOf('=');
                if (eq < 0) continue;
                String val = t.substring(eq + 1).trim();
                if (val.startsWith("\"") && val.endsWith("\"")) {
                    val = val.substring(1, val.length() - 1);
                }
                val = val.replace("$HOME", home.toString());
                return Paths.get(val);
            }
        } catch (Exception ignored) {
        }
        return null;
    }


    public static void processBuyingPriceColumn(String inputFilePath, String outputFilePath, String targetHeader) throws IOException {
        try (FileInputStream fis = new FileInputStream(inputFilePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            int targetCol = -1;
            for (Cell cell : headerRow) {
                if (cell.getStringCellValue().equalsIgnoreCase(targetHeader)) {
                    targetCol = cell.getColumnIndex();
                    break;
                }
            }

            if (targetCol == -1) {
                throw new IllegalArgumentException("Başlık bulunamadı: " + targetHeader);
            }

            Iterator<Row> rowIterator = sheet.rowIterator();
            rowIterator.next(); // Başlık satırını atla

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                Cell cell = row.getCell(targetCol);

                if (cell == null) continue;

                String cellValue = getCellStringValue(cell);
                if (cellValue == null || cellValue.isEmpty()) continue;

                try {
                    double val = Double.parseDouble(cellValue);
                    double calculated = (val + 80) / 0.4;
                    double rounded = customRound(calculated);
                    cell.setCellValue(String.format("%.2f", rounded));
                } catch (NumberFormatException e) {
                    System.out.println("Geçersiz sayı: " + cellValue + " satır: " + row.getRowNum());
                }
            }

            try (FileOutputStream fos = new FileOutputStream(outputFilePath)) {
                workbook.write(fos);
            }

            System.out.println("İşlem tamamlandı. Sonuç " + outputFilePath + " dosyasına kaydedildi.");
        }
    }

    private static String getCellStringValue(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return Double.toString(cell.getNumericCellValue());
            case FORMULA:
                try {
                    return Double.toString(cell.getNumericCellValue());
                } catch (Exception e) {
                    return cell.getStringCellValue();
                }
            case BOOLEAN:
                return Boolean.toString(cell.getBooleanCellValue());
            default:
                return null;
        }
    }

    private static double customRound(double value) {
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(3, RoundingMode.HALF_UP);

        BigDecimal decimalPart = bd.remainder(BigDecimal.ONE);
        int thirdDigit = decimalPart.movePointRight(3).intValue() % 10;

        if (thirdDigit >= 5) {
            bd = bd.setScale(2, RoundingMode.CEILING);
        } else {
            bd = bd.setScale(2, RoundingMode.FLOOR);
        }

        return bd.doubleValue();
    }

    public void processAndSaveSafely(String filePath) throws IOException {
        Path originalPath = Paths.get(filePath);
        // Güvenli kaydetme için geçici dosya yolu (Her zaman başarılı/başarısız durumda temizlenmelidir)
        Path tempPath = Paths.get(filePath + ".tmp");

        // Formül Sabitleri
        // Orijinal Formül: result = (sayi + 80) / 0.4
        // Ters Hesaplama + Marj Formülü: yeni_fiyat = ((result * 0.4) - 80) * 1.2
        final double MULTIPLIER_A = 0.4;
        final double SUBTRACT_B = 80.0;
        final double FINAL_MULTIPLIER = 1.2; // %20 Marj (Kâr Katsayısı)

        System.out.println("Dosya işleniyor: " + filePath);

        try {
            // Try-with-resources ile kaynak yönetimi (Java 7+)
            try (FileInputStream fis = new FileInputStream(originalPath.toFile());
                 Workbook workbook = new XSSFWorkbook(fis)) {

                Sheet sheet = workbook.getSheetAt(0);
                Row headerRow = sheet.getRow(0);

                if (headerRow == null) {
                    System.err.println("Dosyada başlık satırı (0. satır) bulunamadı.");
                    return;
                }

                int buyingPriceColIndex = -1;

                // 1. "Buying Price" Sütununu Bulma (Case-Insensitive ve Trimmed)
                for (Cell cell : headerRow) {
                    if (cell != null && "Buying Price".equalsIgnoreCase(cell.getStringCellValue().trim())) {
                        buyingPriceColIndex = cell.getColumnIndex();
                        break;
                    }
                }

                if (buyingPriceColIndex == -1) {
                    System.err.println("'Buying Price' başlıklı sütun bulunamadı. İşlem durduruldu.");
                    return;
                }

                // Yeni sütun pozisyonu: Dolu tüm sütunlardan sonraki ilk boş sütun.
                // getLastCellNum() son dolu hücrenin indexi + 1'i verir.
                int newColumnIndex = headerRow.getLastCellNum();

                // Yeni sütun başlığı
                String newColumnHeader = "Alış Fiyatı";

                // 2. Yeni Sütuna Başlık Ekleme (Sütun Kaydırma artık yapılmıyor)
                Cell newHeaderCell = headerRow.createCell(newColumnIndex);
                newHeaderCell.setCellValue(newColumnHeader);

                // Yeni hücrelere atanacak formatı bir kere oluştur
                CellStyle newPriceStyle = workbook.createCellStyle();
                DataFormat format = workbook.createDataFormat();
                newPriceStyle.setDataFormat(format.getFormat("0.00")); // Para birimi formatı

                int processedRowCount = 0;

                // 3. Satırları Döngüye Alma ve Hesaplama
                Iterator<Row> rowIterator = sheet.iterator();
                if (rowIterator.hasNext()) rowIterator.next(); // Başlık satırını atla

                while (rowIterator.hasNext()) {
                    Row row = rowIterator.next();

                    Cell buyingPriceCell = row.getCell(buyingPriceColIndex);

                    if (buyingPriceCell != null) {
                        double buyingPrice = 0.0;

                        // Hücre içeriğini temizleme ve sayıya çevirme
                        if (buyingPriceCell.getCellType() == CellType.NUMERIC) {
                            buyingPrice = buyingPriceCell.getNumericCellValue();
                        } else if (buyingPriceCell.getCellType() == CellType.STRING) {
                            try {
                                // Virgül yerine nokta kullanarak ondalık sayıyı doğru parse etme
                                String valueStr = buyingPriceCell.getStringCellValue().replace(',', '.');
                                buyingPrice = Double.parseDouble(valueStr);
                            } catch (NumberFormatException e) {
                                // Hata durumunda uyarı verip bu satırı atla
                                System.err.printf("Uyarı: Satır %d, 'Buying Price' (%s) sayısal değere çevrilemedi. Atlandı.\n",
                                        row.getRowNum() + 1, buyingPriceCell.getStringCellValue());
                                continue;
                            }
                        } else {
                            continue; // Diğer hücre tiplerini atla
                        }

                        // Formül Uygulama: newPrice = ((buyingPrice * 0.4) - 80) * 1.2
                        double newPrice = ((buyingPrice * MULTIPLIER_A) - SUBTRACT_B) * FINAL_MULTIPLIER;

                        // Yeni Fiyat hücresini oluştur, değeri ve stili yaz
                        Cell newPriceCell = row.createCell(newColumnIndex);
                        newPriceCell.setCellValue(newPrice);
                        newPriceCell.setCellStyle(newPriceStyle);
                        processedRowCount++;
                    }
                }

                System.out.printf("Toplam %d satır işlendi ve hesaplama yapıldı.\n", processedRowCount);

                // 4. Sonucu Güvenli Bir Şekilde Geçici Dosyaya Yazma
                try (FileOutputStream fos = new FileOutputStream(tempPath.toFile())) {
                    workbook.write(fos);
                }

            } // Kaynaklar (Workbook, FIS) otomatik olarak kapanır.

            // 5. Geçici Dosya ile Orijinal Dosyayı Değiştirme (Atomik Taşıma)
            // Atomik taşıma, işlem başarılı olduğunda tempPath'i orijinal dosya olarak değiştirir.
            Files.move(tempPath, originalPath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            System.out.println("Dosya güvenli bir şekilde işlendi ve güncellendi: " + filePath);

        } catch (IOException e) {
            System.err.println("Dosya işlenirken kritik bir hata oluştu: " + e.getMessage());
            throw e; // Hata yükseltilir
        } finally {
            // KRİTİK TEMİZLİK: İşlem herhangi bir adımda başarısız olsa bile (taşınma hariç),
            // kalan geçici dosyayı silmeyi dener.
            if (Files.exists(tempPath)) {
                try {
                    Files.delete(tempPath);
                    System.out.println("Kalan geçici dosya temizlendi: " + tempPath);
                } catch (IOException cleanupEx) {
                    System.err.println("UYARI: Geçici dosya temizlenemedi. Manuel kontrol gerekebilir: " + tempPath);
                }
            }
        }
    }


    public static String excelBirlestirme(
            String AnaExcel,
            String EklenecekExcel,
            int AradaBırakılacakBoşSatir,
            String filtreBaslik,
            double esikDeger) {

        // Çıktı dosyası yolu, ana dosya yolundan türetilir.
        String ciktiDosyaYolu = AnaExcel.replace(".xlsx", "_TamListe.xlsx");

        // --- 1. Ana Dosyayı XSSFWorkbook ile Yükle ve Başlıkları Çıkar ---
        // Başlıkları hızlı ve güvenilir bir şekilde almak için standart XSSFWorkbook kullanılır.
        List<String> anaBasliklar = new ArrayList<>();
        int anaSatirSayisi = 0;

        try (FileInputStream anaGiris = new FileInputStream(AnaExcel);
             Workbook anaCalismaKitabiGecici = new XSSFWorkbook(anaGiris)) {

            Sheet anaSayfaGecici = anaCalismaKitabiGecici.getSheetAt(0);

            // Başlık satırını al
            Row baslikSatiri = anaSayfaGecici.getRow(0);

            if (baslikSatiri == null) {
                System.err.println("Hata: Ana dosyada başlık satırı bulunamadı.");
                return ciktiDosyaYolu;
            }

            // Kolon başlıklarını kaydet
            for (Cell hucre : baslikSatiri) {
                anaBasliklar.add(hucre.getStringCellValue());
            }

            // Toplam veri satırı sayısını al (Başlık dahil)
            anaSatirSayisi = anaSayfaGecici.getPhysicalNumberOfRows();

        } catch (IOException e) {
            System.err.println("❌ Ana dosya okunurken hata oluştu: " + e.getMessage());
            return ciktiDosyaYolu;
        }


        // --- 2. Kaynak Dosyayı Yükle ve Başlık Eşleşmesini Oluştur ---
        Map<Integer, Integer> kaynakAnaIndexEslemesi = new HashMap<>();
        try (FileInputStream kaynakGiris = new FileInputStream(EklenecekExcel);
             Workbook kaynakCalismaKitabiGecici = new XSSFWorkbook(kaynakGiris)) {

            Sheet kaynakSayfaGecici = kaynakCalismaKitabiGecici.getSheetAt(0);
            Row kaynakBaslikSatiri = kaynakSayfaGecici.getRow(0);

            if (kaynakBaslikSatiri == null) {
                System.out.println("Uyarı: Kaynak dosyada başlık satırı bulunamadı. Ekleme yapılmayacak.");
                return ciktiDosyaYolu;
            }

            // Kaynak kolonları ana kolonlarla eşleştir
            for (Cell kaynakHucre : kaynakBaslikSatiri) {
                String kaynakBaslikAdi = kaynakHucre.getStringCellValue();
                int kaynakKolonIndex = kaynakHucre.getColumnIndex();
                int anaKolonIndex = anaBasliklar.indexOf(kaynakBaslikAdi);

                // Eşleşen kolonları map'e kaydet
                if (anaKolonIndex != -1) {
                    kaynakAnaIndexEslemesi.put(kaynakKolonIndex, anaKolonIndex);
                }
            }

        } catch (IOException e) {
            System.err.println("❌ Kaynak dosya okunurken hata oluştu: " + e.getMessage());
            return ciktiDosyaYolu;
        }


        // --- 3. Ana Dosyayı SXSSFWorkbook ile Streaming Modunda Kopyala ve Ekleme Yap ---

        // 100 satırlık pencere boyutu (Bellekte tutulacak maksimum satır).
        // Bu değeri düşürerek/yükselterek performans/bellek dengesini ayarlayabilirsiniz.
        SXSSFWorkbook sxssfCalismaKitabi = new SXSSFWorkbook(100);

        try (FileInputStream anaGiris = new FileInputStream(AnaExcel)) {
            // Ana dosya XSSFWorkbook ile açılır
            XSSFWorkbook anaCalismaKitabiOku = new XSSFWorkbook(anaGiris);
            Sheet anaSayfaOku = anaCalismaKitabiOku.getSheetAt(0);
            Sheet sxssfSayfa = sxssfCalismaKitabi.createSheet(anaSayfaOku.getSheetName());

            // Mevcut satır indeksi: Ana dosyanın bittiği yer.
            int mevcutSatirIndex = 0;

            // A. Ana Dosya Verisini SXSSF'e Kopyala
            // Tüm ana veri kopyalanır (başlık dahil)
            for (int i = 0; i < anaSatirSayisi; i++) {
                Row kaynakSatir = anaSayfaOku.getRow(i);
                if (kaynakSatir == null) continue;

                Row hedefSatir = sxssfSayfa.createRow(mevcutSatirIndex++);
                // Satırın tüm hücrelerini kopyala
                kopyalaSatir(kaynakSatir, hedefSatir);
            }

            // B. Ayraç Satırlarını Ekle
            if (AradaBırakılacakBoşSatir > 0) {
                for (int i = 0; i < AradaBırakılacakBoşSatir; i++) {
                    // Sadece boş satır oluşturulur.
                    sxssfSayfa.createRow(mevcutSatirIndex++);
                }
            }

            // C. Kaynak Veriyi Ekle
            // C. Kaynak Veriyi Ekle
            try (FileInputStream kaynakVeriGiris = new FileInputStream(EklenecekExcel)) {
                XSSFWorkbook kaynakCalismaKitabiOku = new XSSFWorkbook(kaynakVeriGiris);
                Sheet kaynakSayfaOku = kaynakCalismaKitabiOku.getSheetAt(0);

                // --- 1. Filtrelenecek sütun indeksini bul ---
                Row kaynakBaslikSatiri = kaynakSayfaOku.getRow(0);
                int filtreKolonIndex = -1;
                for (Cell hucre : kaynakBaslikSatiri) {
                    if (hucre.getStringCellValue().equalsIgnoreCase(filtreBaslik)) {
                        filtreKolonIndex = hucre.getColumnIndex();
                        break;
                    }
                }

                if (filtreKolonIndex == -1) {
                    System.out.println("⚠️ Uyarı: '" + filtreBaslik + "' başlığı bulunamadı, filtre uygulanmayacak.");
                } else {
                    System.out.println("🔍 Filtre uygulanacak sütun: '" + filtreBaslik + "' (index: " + filtreKolonIndex + ")");
                }

                // --- 2. Başlık satırını atla, verileri sırayla ekle ---
                for (int i = 1; i <= kaynakSayfaOku.getLastRowNum(); i++) {
                    Row kaynakSatir = kaynakSayfaOku.getRow(i);
                    if (kaynakSatir == null) continue;

                    // Eğer filtreKolonIndex geçerliyse hücreyi kontrol et
                    if (filtreKolonIndex != -1) {
                        Cell filtreHucre = kaynakSatir.getCell(filtreKolonIndex);
                        if (filtreHucre != null && filtreHucre.getCellType() == CellType.NUMERIC) {
                            double mevcutDeger = filtreHucre.getNumericCellValue();
                            if (mevcutDeger < esikDeger) {
                                // Değer eşik altındaysa sıfırla
                                filtreHucre.setCellValue(0);
                            }
                        }
                    }

                    // Yeni satırı oluştur
                    Row yeniHedefSatir = sxssfSayfa.createRow(mevcutSatirIndex++);

                    // Kaynak satırdaki hücreleri eşleşme map'ine göre hedef satıra kopyala
                    for (Cell kaynakHucre : kaynakSatir) {
                        int kaynakKolonIndex = kaynakHucre.getColumnIndex();

                        if (kaynakAnaIndexEslemesi.containsKey(kaynakKolonIndex)) {
                            int anaKolonIndex = kaynakAnaIndexEslemesi.get(kaynakKolonIndex);
                            Cell yeniHucre = yeniHedefSatir.createCell(anaKolonIndex);
                            hucreDegeriniKopyala(kaynakHucre, yeniHucre);
                        }
                    }
                }
            } // kaynakCalismaKitabiOku burada kapanır.
            // kaynakCalismaKitabiOku burada kapanır.


            // --- 4. Finalize ve Çıktı Dosyasına Yaz ---
            try (FileOutputStream ciktiAkisi = new FileOutputStream(ciktiDosyaYolu)) {
                sxssfCalismaKitabi.write(ciktiAkisi);
                System.out.println("✅ Veri başarıyla birleştirildi ve şuraya kaydedildi: " + ciktiDosyaYolu);
            }

        } catch (IOException e) {
            System.err.println("❌ Birleştirme veya yazma sırasında kritik hata oluştu: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // --- 5. TEMP Dosyalarını Temizle (GEREKLİ ADIM) ---
            // SXSSFWorkbook'ın oluşturduğu geçici dosyaları manuel olarak temizle.
            // Bu, sistemde gereksiz çöp (temp) dosya kalmamasını sağlar.
            sxssfCalismaKitabi.dispose();


        }
        return ciktiDosyaYolu;
    }

    // --- YARDIMCI METOTLAR ---

    /**
     * Bir kaynaktaki tüm hücreleri hedefe kopyalar. Ana veriyi SXSSF'e aktarırken kullanılır.
     */
    private static void kopyalaSatir(Row kaynakSatir, Row hedefSatir) {
        for (Cell kaynakHucre : kaynakSatir) {
            Cell hedefHucre = hedefSatir.createCell(kaynakHucre.getColumnIndex());
            hucreDegeriniKopyala(kaynakHucre, hedefHucre);
        }
    }

    /**
     * Hücre değerlerini ve tiplerini doğru bir şekilde kopyalamak için yardımcı metot.
     */
    private static void hucreDegeriniKopyala(Cell kaynakHucre, Cell yeniHucre) {
        // ... (Önceki yanıtta detaylı açıklanan switch/case yapısı buraya gelir)
        switch (kaynakHucre.getCellType()) {
            case STRING:
                yeniHucre.setCellValue(kaynakHucre.getStringCellValue());
                break;
            case NUMERIC:
                yeniHucre.setCellValue(kaynakHucre.getNumericCellValue());
                break;
            case BOOLEAN:
                yeniHucre.setCellValue(kaynakHucre.getBooleanCellValue());
                break;
            case FORMULA:
                yeniHucre.setCellFormula(kaynakHucre.getCellFormula());
                break;
            default:
                break;
        }
    }

    public static String sonDegistirilenDosyayiBul(String klasorYolu) {
        Path dir = Paths.get(klasorYolu);

        if (!Files.isDirectory(dir)) {
            System.err.println("Hata: Belirtilen yol bir klasör değil veya okunamıyor: " + klasorYolu);
            return null;
        }

        try {
            // Files.getLastModifiedTime kullanarak FileTime nesnelerini karşılaştırıyoruz.
            // Bu, .toFile() kullanmaktan daha modern bir yaklaşımdır.
            Optional<Path> sonDosya = Files.list(dir)
                    .filter(p -> !Files.isDirectory(p))
                    .max(Comparator.comparing(p -> {
                        try {
                            return Files.getLastModifiedTime(p);
                        } catch (IOException e) {
                            // Zaman bilgisi okunamayan dosyaları karşılaştırmada en eskiye atar.
                            return FileTime.fromMillis(0);
                        }
                    }));

            return sonDosya.map(Path::toString).orElse(null);

        } catch (IOException e) {
            System.err.println("Klasör okunurken bir hata oluştu: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public static String sonDegistirilenDosyayiBul(String klasorYolu, String arananKelime) {
        Path dir = Paths.get(klasorYolu);

        if (!Files.isDirectory(dir)) {
            System.err.println("Hata: Belirtilen yol bir klasör değil veya okunamıyor: " + klasorYolu);
            return null;
        }

        try {
            Optional<Path> sonDosya = Files.list(dir)
                    .filter(p -> !Files.isDirectory(p)) // sadece dosyaları al
                    .filter(p -> p.getFileName().toString().toLowerCase().contains(arananKelime.toLowerCase()))// aranan kelimeyi içerenler
                    .max(Comparator.comparing(p -> {
                        try {
                            return Files.getLastModifiedTime(p);
                        } catch (IOException e) {
                            return FileTime.fromMillis(0);
                        }
                    }));

            return sonDosya.map(Path::toString).orElse(null);

        } catch (IOException e) {
            System.err.println("Klasör okunurken bir hata oluştu: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }


    public enum ColumnType {
        STRING, INT, DOUBLE
    }

    /**
     * Java 11 uyumlu.
     * Orijinal dosyanın üzerine güvenli şekilde yazar: önce aynı klasörde bir temp dosya oluşturur,
     * başarılıysa temp -> original şeklinde taşır (atomic taşıma tercih edilir, desteklenmezse fallback).
     * <p>
     * NOT: Excel dosyası (originalPath) Excel uygulaması tarafından açık ise yazma/taşıma hatası alırsınız.
     */
    public static void fillEmptyCellsInternal(String excelPath,
                                              String controlColumnName,
                                              String targetColumnName,
                                              Object fillValue,
                                              ColumnType dataType) throws IOException {
        Path originalPath = Paths.get(excelPath);
        if (!Files.exists(originalPath)) {
            throw new FileNotFoundException("Belirtilen Excel dosyası bulunamadı: " + excelPath);
        }

        // temp dosya adı: aynı klasörde base_tmp_TIMESTAMP.ext
        String baseName = originalPath.getFileName().toString().replaceFirst("[.][^.]+$", "");
        String ext = excelPath.substring(excelPath.lastIndexOf('.'));
        String timestamp = new SimpleDateFormat("HHmmddMMyy", new Locale("tr", "TR")).format(new Date());
        Path tempPath = originalPath.resolveSibling(baseName + "_tmp_" + timestamp + ext);

        // Workbook'u okuyup düzenleyip temp dosyaya yaz
        try (InputStream fis = Files.newInputStream(originalPath, StandardOpenOption.READ);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalStateException("Başlık satırı bulunamadı.");
            }

            // Başlık satırından sütun indexlerini bul
            int controlColumnIndex = -1;
            int targetColumnIndex = -1;
            for (Cell cell : headerRow) {
                if (cell.getCellType() == CellType.STRING) {
                    String s = cell.getStringCellValue();
                    if (s.equalsIgnoreCase(controlColumnName)) {
                        controlColumnIndex = cell.getColumnIndex();
                    }
                    if (s.equalsIgnoreCase(targetColumnName)) {
                        targetColumnIndex = cell.getColumnIndex();
                    }
                }
            }
            if (controlColumnIndex == -1 || targetColumnIndex == -1) {
                throw new IllegalArgumentException("Belirtilen sütun başlıkları bulunamadı.");
            }

            // Son dolu satırı kontrol sütununa göre bul
            int lastRowIndex = -1;
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                Cell c = row.getCell(controlColumnIndex);
                if (c == null) continue;
                CellType ct = c.getCellType();
                if (ct == CellType.BLANK) continue;
                if (ct == CellType.STRING && c.getStringCellValue().trim().isEmpty()) continue;
                // diğer tipler dolu sayılır
                lastRowIndex = i;
            }
            if (lastRowIndex == -1) {
                System.out.println("Kontrol sütununda dolu hücre bulunamadı. Değişiklik yapılmadı.");
                return;
            }

            // Stil oluştur (iki stil yeterli)
            DataFormat dataFormat = workbook.createDataFormat();

            CellStyle styleDouble = workbook.createCellStyle();
            short fmtDouble = dataFormat.getFormat("#,##0.00"); // POI için önerilen pattern
            styleDouble.setDataFormat(fmtDouble);

            CellStyle styleInt = workbook.createCellStyle();
            short fmtInt = dataFormat.getFormat("0");
            styleInt.setDataFormat(fmtInt);

            // Satır satır doldur
            for (int i = 1; i <= lastRowIndex; i++) {
                Row row = sheet.getRow(i);
                if (row == null) row = sheet.createRow(i);

                Cell targetCell = row.getCell(targetColumnIndex);
                boolean isEmpty;
                if (targetCell == null) {
                    isEmpty = true;
                } else {
                    CellType t = targetCell.getCellType();
                    if (t == CellType.BLANK) isEmpty = true;
                    else if (t == CellType.STRING && targetCell.getStringCellValue().trim().isEmpty()) isEmpty = true;
                    else isEmpty = false;
                }

                if (!isEmpty) continue;

                if (targetCell == null) {
                    // numeric olarak başlatıyoruz; sonrasında uygun setCellValue çağrılacak
                    targetCell = row.createCell(targetColumnIndex, CellType.NUMERIC);
                }

                switch (dataType) {
                    case INT:
                        int intValue;
                        if (fillValue instanceof Integer) {
                            intValue = (Integer) fillValue;
                        } else {
                            intValue = Integer.parseInt(String.valueOf(fillValue));
                        }
                        targetCell.setCellValue(intValue);
                        targetCell.setCellStyle(styleInt);
                        break;

                    case DOUBLE:
                        if (fillValue == null || String.valueOf(fillValue).trim().isEmpty()) {
                            targetCell.setBlank();
                        } else {
                            String raw = String.valueOf(fillValue).trim();
                            // "1.234,56" veya "1234,56" gibi stringleri normalize et
                            if (raw.indexOf('.') >= 0 && raw.indexOf(',') >= 0) {
                                raw = raw.replace(".", "").replace(",", ".");
                            } else {
                                raw = raw.replace(",", ".");
                            }

                            BigDecimal bd;
                            try {
                                bd = new BigDecimal(raw);
                            } catch (NumberFormatException ex) {
                                // parse edilemiyorsa güvenli fallback: string yaz
                                targetCell.setCellValue(raw);
                                break;
                            }
                            bd = bd.setScale(2, RoundingMode.HALF_UP);
                            double dv = bd.doubleValue();
                            targetCell.setCellValue(dv); // numeric olarak yaz
                            targetCell.setCellStyle(styleDouble);
                        }
                        break;

                    case STRING:
                        targetCell.setCellValue(fillValue == null ? "" : String.valueOf(fillValue));
                        break;

                    default:
                        throw new IllegalArgumentException("Desteklenmeyen veri tipi: " + dataType);
                }
            }

            // Değişiklikleri temp dosyaya yaz
            try (OutputStream os = Files.newOutputStream(tempPath, StandardOpenOption.CREATE_NEW)) {
                workbook.write(os);
                os.flush();
            }
        } catch (IOException ioe) {
            // temp dosyası varsa sil
            try {
                Files.deleteIfExists(tempPath);
            } catch (Exception ignored) {
            }
            throw ioe;
        }

        // Temp -> Original taşı (atomic tercihli, fallback ile)
        try {
            try {
                Files.move(tempPath, originalPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException amnse) {
                Files.move(tempPath, originalPath, StandardCopyOption.REPLACE_EXISTING);
            }
            System.out.println("✅ Orijinal dosya güvenli şekilde güncellendi: " + originalPath.toAbsolutePath());
        } catch (IOException moveEx) {
            try {
                Files.deleteIfExists(tempPath);
            } catch (Exception ignored) {
            }
            throw new IOException("Geçici dosya orijinalin yerine taşınamadı. Orijinal dosya değişmedi. Hata: " + moveEx.getMessage(), moveEx);
        }
    }



    @Given("Check products in Excel with Gemini")
    public void checkProductsInExcelWithGemini() throws Exception {
        TrendyolStepDef trendyolStepDef = new TrendyolStepDef();
        String userHome = System.getProperty("user.home");
        // Downloads klasörüne yol oluştur
        Path downloadPath = Paths.get(userHome, "Downloads", "2310-mlzdigital_ÜrünGüncelle_N11_23102025_154302.xlsx");
        String path = downloadPath.toString();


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


        String StartbaslikCheck = "Gemini Cevaplar";
        int strt1 = 0;
        int strt2 = 0;

        try {
            strt1 = trendyolStepDef.satirSayisiSonDoluyaKadar(path, StartbaslikCheck);
            System.out.println(StartbaslikCheck + "\" başlığı altındaki dolu satır sayısı: " + strt1);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }
        StartbaslikCheck = "Information";
        try {
            strt2 = trendyolStepDef.satirSayisiSonDoluyaKadar(path, StartbaslikCheck);
            System.out.println(StartbaslikCheck + "\" başlığı altındaki dolu satır sayısı: " + strt1);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }

        //ürün baslangıc
        sayac = Math.max(strt1, strt2) + 1;
        satirSayisi = sayac + 2;
        try {
            satirSayisi = trendyolStepDef.sayilariSay(path, baslik);
            System.out.println("\"" + baslik + "\" başlığı altındaki dolu satır sayısı: " + satirSayisi);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }
        int sayac2 = 0;

        final String API_KEY = ConfigReader.get("GeminiYnss4");
        final String API_KEY2 = ConfigReader.get("GeminiUnicorn3");
        final String API_KEY3 = ConfigReader.get("GeminiYnss3");
        ;

        System.out.println("sayac : " + sayac);
        System.out.println("satirSayisi : " + satirSayisi);
        satirSayisi=sayac+100;
        while (sayac < satirSayisi + 1) {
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
            System.out.println("işlem yapılan satır : " + sayac);
            String Metin1 = trendyolStepDef.readByHeader(path, "xml AD", sayac);
//           System.out.println(trendyolStepDef.readByHeader(path, "Kadı", sayac));

//           String Metin2 = trendyolStepDef.readAdjacentByHeader(path, "Kadı", sayac);
//           System.out.println(trendyolStepDef.readAdjacentByHeader(path, "Kadı", sayac));

            String Metin3 = trendyolStepDef.readByHeader(path, "Ürün Adı", sayac);
//           System.out.println(trendyolStepDef.readByHeader(path, "Ürün Adı", sayac));

//           String Metin4 = trendyolStepDef.readAdjacentByHeader(path, "Ürün Adı", sayac);
//           System.out.println(trendyolStepDef.readAdjacentByHeader(path, "Ürün Adı", sayac));


            //(veya https://www.oksid.com.tr ya da https://www.oksid.com.tr/ buraya Oksid bileşime ait olan ve tr ip'si ile girilen oksid.com.tr)
            String SoruMetnix =
                    "\"Rol: Bir şirketin satınalma sorumlusu gibi davran. Sana iki ürün verilecek (soldaki ürün = kaynağı: bilgisayarim.com.tr  soldaki ürün = kaynağı: https://www.bilgisayarim.com.tr/default.aspx " + "\n" +
                            "                    , " +
                            "\n" + " sağdaki ürün = kaynağı: n11 avm, https://www.n11.com/. Amacın: bu iki satırdaki ürünlerin GERÇEKTEN aynı ürün olup olmadığını kesin ve net şekilde belirlemek. Cevap formatı ve adımlar aşağıdaki gibidir.\n" +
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

            String SoruMetni2 = Metin1 + " " + "\n " + Metin3 + " ";
            String SoruMetni = SoruMetnix + "\n" + SoruMetni2;

//           System.out.println(SoruMetni);
            String cevap = "";
            boolean geminiCheck = false;
            try {
                cevap = GeminiClient.askGemini(SoruMetni, API_KEY3);
            } catch (Exception a) {
                geminiCheck = true;
                System.err.println("----------------------------------------------------------------");
                System.out.println(a);
                System.err.println("Gemini HATA VERDİ");
                System.err.println("----------------------------------------------------------------");
            }

            if (geminiCheck) {
                try {
                    cevap = GeminiClient.askGemini(SoruMetni, API_KEY2);
                } catch (Exception ae) {
                    geminiCheck = false;
                    System.err.println("----------------------------------------------------------------");
                    System.out.println(ae);
                    System.err.println("Gemini HATA VERDİ");
                    System.err.println("----------------------------------------------------------------");
                }
            }
            if (!geminiCheck) {
                cevap = GeminiClient.askGemini(SoruMetni, API_KEY);

            }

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
                    trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, "Model beklenmeyen çıktı verdi: " + "/n" + result);
                }
            }
            sayac++;
            System.err.println("-------------------------------------------------------------------------------");
            System.err.println("-------------------------------------------------------------------------------");
        }
    }
    @Then("Check products ean in Excel with Gemini2")
    public void checkProductseaninexcelwithGemini2() throws Exception {


        basePage.navigateUrl(ConfigReader.get("GeminiUrl"));

        KadiogluPage kadiogluPage=new KadiogluPage();
//        BrowserUtilities.explicitlyWaitVisible(kadiogluPage.GeminiText);


        TrendyolStepDef trendyolStepDef = new TrendyolStepDef();
        String userHome = System.getProperty("user.home");
        // Downloads klasörüne yol olu"ştur
        Path downloadPath = Paths.get(userHome, "Downloads", "MergedDenge.xlsx");
        String path = downloadPath.toString();


        String baslik = "Stok Adı";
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


        String StartbaslikCheck = "Gemini Cevaplar";
        int strt1 = 0;
        int strt2 = 0;

        try {
            strt1 = trendyolStepDef.satirSayisiSonDoluyaKadar(path, StartbaslikCheck);
            System.out.println(StartbaslikCheck + "\" başlığı altındaki dolu satır sayısı: " + strt1);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }
        StartbaslikCheck = "Information";
        try {
            strt2 = trendyolStepDef.satirSayisiSonDoluyaKadar(path, StartbaslikCheck);
            System.out.println(StartbaslikCheck + "\" başlığı altındaki dolu satır sayısı: " + strt1);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }

        //ürün baslangıc
        sayac = Math.max(strt1, strt2) + 1;
        satirSayisi = sayac + 2;
        try {
            satirSayisi = trendyolStepDef.sayilariSay(path, baslik);
            System.out.println("\"" + baslik + "\" başlığı altındaki dolu satır sayısı: " + satirSayisi);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }
        int sayac2 = 0;

        final String API_KEY = ConfigReader.get("GeminiYnsC01");
        final String API_KEY2 = ConfigReader.get("GeminiTeknook2");
        final String API_KEY3 = ConfigReader.get("GeminiIs16");
        ;

        System.out.println("sayac : " + sayac);
        System.out.println("satirSayisi : " + satirSayisi);

        int responceListSayac=0;
        while (sayac < satirSayisi + 1) {



            System.err.println("-------------------------------------------------------------------------------");
            System.err.println("-------------------------------------------------------------------------------");
            System.out.println("işlem yapılan satır : " + sayac);
            String Metin1 = trendyolStepDef.readByHeader(path, "Stok Adı", sayac);
//           System.out.println(trendyolStepDef.readByHeader(path, "Kadı", sayac));

//           String Metin2 = trendyolStepDef.readAdjacentByHeader(path, "Kadı", sayac);
//           System.out.println(trendyolStepDef.readAdjacentByHeader(path, "Kadı", sayac));

//            String Metin3 = trendyolStepDef.readByHeader(path, "Stok Adı 2", sayac);
//           System.out.println(trendyolStepDef.readByHeader(path, "Ürün Adı", sayac));

//            String Metin4 = trendyolStepDef.readByHeader(path, "Marka", sayac);
//           System.out.println(trendyolStepDef.readAdjacentByHeader(path, "Ürün Adı", sayac));


            //(veya https://www.oksid.com.tr ya da https://www.oksid.com.tr/ buraya Oksid bileşime ait olan ve tr ip'si ile girilen oksid.com.tr)
            String SoruMetnix =
                    "Senin görevin verilen ürün bilgisine göre, internetteki güvenilir kaynaklarda (örn. barcodelookup.com, ean-search.org, upcitemdb.com, icecat.biz, trendyol.com, hepsiburada.com) bu ürünün **doğrulanmış ve teyit edilmiş EAN barkod numarasını** bulmaktır.\n" +
                            "\n" +
                            "**EAN**, Avrupa Makale Numarasıdır. Bazı kaynaklarda **GTIN**, **UPC**, **Barcode**, **Product Code**, **Ürün Kodu** veya **Barkod** olarak da geçebilir.  \n" +
                            "Eğer EAN olarak bulunmazsa bu eşdeğer alanlarda arama yap.\n" +
                            "\n" +
                            "Bulduğun barkodu tersine internette aratarak kontrol et:\n" +
                            "- Ürün adı, marka ve açıklama birebir eşleşiyorsa **doğrulanmış** say.  \n" +
                            "- Eşleşme yoksa veya emin değilsen, sonucu geçersiz say.\n" +
                            "\n" +
                            "Sadece aşağıdaki üç durumdan birini yaz:\n" +
                            "1`Referans bilgileri : --- [EAN numarası]`  \n" +
                            "2`Kesin sonuç bulunamadı`  \n" +
                            "3`İnternette yeterli veri yok`\n" +
                            "\n" +
                            "Yukarıdaki ifadelerin dışına çıkma.  \n" +
                            "Sonucu **tek satırda** ver. Satır sonu, açıklama veya başka karakter ekleme.";
            String SoruMetni2 = "Stok Adı: "+  Metin1;
            String SoruMetni = SoruMetnix + "\n" + SoruMetni2;


            System.out.println(SoruMetni);
            String cevap = "";


//            boolean geminiCheck = false;
//            try {
//                cevap = GeminiClient.askGemini(SoruMetni, API_KEY3);
//            } catch (Exception a) {
//                geminiCheck = true;
//                System.err.println("----------------------------------------------------------------");
//                System.out.println(a);
//                System.err.println("Gemini HATA VERDİ");
//                System.err.println("----------------------------------------------------------------");
//            }
//
//            if (geminiCheck) {
//                try {
//                    cevap = GeminiClient.askGemini(SoruMetni, API_KEY2);
//                } catch (Exception ae) {
//                    geminiCheck = false;
//                    System.err.println("----------------------------------------------------------------");
//                    System.out.println(ae);
//                    System.err.println("Gemini HATA VERDİ");
//                    System.err.println("----------------------------------------------------------------");
//                }
//            }
//            if (!geminiCheck) {
//                cevap = GeminiClient.askGemini(SoruMetni, API_KEY);
//
//            }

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

//            kadiogluPage.GeminiSend.click();
            BrowserUtilities.staticWait(30);

            responceListSayac=kadiogluPage.GeminiResponse.size()-1;
            BrowserUtilities.explicitlyWaitVisible(kadiogluPage.GeminiResponse.get(responceListSayac));
            BrowserUtilities.scrollToElement(kadiogluPage.GeminiResponse.get(responceListSayac));

            String cevap2 =kadiogluPage.GeminiResponse.get(responceListSayac).getText();

            responceListSayac++;
//            System.out.println(cevap2);

//            System.err.println("---------------------------------------------------");
//            System.err.println("---------------------------------------------------");
//        String cevap = askGemini("EAN numarası ve görsellerine bakarak birerbir aynı iste 'Ayni' diye kısa cevap ver bska bir cevap verme");

            // Alt satıra geçiş kontrolü
            boolean writeExplanationForSame = false; // true yaparsan "Ayni" olsa bile açıklama varsa Gemini Acıklama'ya yazılır

// cevap değişkeni: modelin döndürdüğü tam metin (tek satır veya birden fazla satır)
//           System.out.println("Model yanıtı:\n" + cevap);


            System.err.println("---------------------------------------------------");
            System.err.println("---------------------------------------------------");

// 3️⃣ Cevabı satırlara böl
// İlk satır: ana sonuç (örnek: "referans bilgileri :")


            System.out.println("Gelen Cevap: " + cevap2);

// 1️⃣ Cevabı satırlara böl (en fazla 2 satır alır)
            String[] satirlar = cevap2.split("\n", 2);

// 2️⃣ İlk satır ana sonuç, ikinci satır varsa açıklama
            String result = satirlar[0].trim();
            String aciklama = (satirlar.length > 1) ? satirlar[1].trim() : "";

// 3️⃣ Fazla boşlukları temizle
            String resultNorm = result.replaceAll("\\s+", " ").trim();

// 4️⃣ Durum 1: "Referans bilgileri" ile başlıyorsa EAN bulunmuştur
            if (resultNorm.toLowerCase().startsWith("referans bilgileri")) {


                System.err.println( "---------------------------------------------------------");
                System.err.println("✅ Durum: EAN bulundu");
                System.err.println( "---------------------------------------------------------");
                // EAN numarasını "result" içinden yakala
                // örn. "Referans bilgileri : --- 0817882023900" -> "0817882023900"
                String ean = "";
                Pattern pattern = Pattern.compile("(\\d{8,15})"); // 8–15 arası rakam
                Matcher matcher = pattern.matcher(resultNorm);
                if (matcher.find()) {
                    ean = matcher.group(1);
                }

                System.out.println("Bulunan EAN: " + ean);

                // Excel'e yaz
                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "EAN bulundu");
                trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, ean);

            }

// 5️⃣ Durum 2: "Kesin sonuç bulunamadı"
            else if (resultNorm.equalsIgnoreCase("kesin sonuç bulunamadı")) {

                System.out.println("❌ Durum: Kesin sonuç bulunamadı");
                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Kesin sonuç bulunamadı");
                trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, "");

            }

// 6️⃣ Durum 3: "İnternette yeterli veri yok"
            else if (resultNorm.equalsIgnoreCase("internette yeterli veri yok")) {

                System.out.println("❌ Durum: İnternette yeterli veri yok");
                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "İnternette yeterli veri yok");
                trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, "");

            }

// 7️⃣ Diğer her şey = beklenmeyen durum
            else {
                System.out.println("⚠️ Beklenmeyen durum: " + resultNorm);
                if (!aciklama.isEmpty()) {
                    System.out.println("Ek açıklama: " + aciklama);
                }

                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Beklenmeyen durum");
                trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, resultNorm);
            }
            sayac++;
        }

    }
    public static int klasordekiTumDosyalariSil(String klasorYolu) {
        int silinen = 0;

        if (klasorYolu == null || klasorYolu.isBlank()) {
            System.out.println("Klasör yolu boş olamaz.");
            return 0;
        }

        Path dir = Paths.get(klasorYolu);

        // 1) Kaynak klasör var mı?
        if (!Files.exists(dir) || !Files.isDirectory(dir)) {
            System.out.println("Klasör yok veya geçerli değil: " + dir);
            return 0;
        }

        // 2) Klasör boş mu?
        try (Stream<Path> s = Files.list(dir)) {
            if (s.findAny().isEmpty()) {
                System.out.println("Klasör boş: " + dir);
                return 0;
            }
        } catch (IOException e) {
            System.out.println("Klasör listelenemedi: " + e.getMessage());
            return 0;
        }

        // 3) Tüm dosyaları sil
        try (Stream<Path> files = Files.list(dir)) {
            for (Path p : (Iterable<Path>) files::iterator) {
                if (Files.isRegularFile(p)) {
                    try {
                        Files.deleteIfExists(p);
                        silinen++;
                    } catch (IOException ex) {
                        System.out.println("Silinemedi: " + p.getFileName() + " | Hata: " + ex.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Silme sırasında IO hatası: " + e.getMessage());
        }

        System.out.println("Silme tamamlandı. Silinen dosya sayısı: " + silinen);
        return silinen;
    }
    @Then("Check products ean in Excel with Gemini")
    public void checkProductseaninexcelwithGemini() throws Exception {


        basePage.navigateUrl(ConfigReader.get("GeminiUrl"));

        KadiogluPage kadiogluPage=new KadiogluPage();
//        BrowserUtilities.explicitlyWaitVisible(kadiogluPage.GeminiText);


        TrendyolStepDef trendyolStepDef = new TrendyolStepDef();
        String userHome = System.getProperty("user.home");
        // Downloads klasörüne yol olu"ştur
        Path downloadPath = Paths.get(userHome, "Downloads", "BayiKanali.xlsx");
        String path = downloadPath.toString();


        String baslik = "Stok Adı";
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


        String StartbaslikCheck = "Gemini Cevaplar";
        int strt1 = 0;
        int strt2 = 0;

        int sorguadetsayac=0;
        try {
            strt1 = trendyolStepDef.satirSayisiSonDoluyaKadar(path, StartbaslikCheck);
            System.out.println(StartbaslikCheck + "\" başlığı altındaki dolu satır sayısı: " + strt1);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }
        StartbaslikCheck = "Information";
        try {
            strt2 = trendyolStepDef.satirSayisiSonDoluyaKadar(path, StartbaslikCheck);
            System.out.println(StartbaslikCheck + "\" başlığı altındaki dolu satır sayısı: " + strt1);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }

        //ürün baslangıc
        sayac = Math.max(strt1, strt2) + 1;
        satirSayisi = sayac + 2;
        try {
            satirSayisi = trendyolStepDef.sayilariSay(path, baslik);
            System.out.println("\"" + baslik + "\" başlığı altındaki dolu satır sayısı: " + satirSayisi);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }
        int sayac2 = 0;

        final String API_KEY = ConfigReader.get("GeminiYnsC01");
        final String API_KEY2 = ConfigReader.get("GeminiTeknook2");
        final String API_KEY3 = ConfigReader.get("GeminiIs16");
        ;

        System.out.println("sayac : " + sayac);
        System.out.println("satirSayisi : " + satirSayisi);

        int responceListSayac=0;
        while (sayac < satirSayisi + 1) {

            sorguadetsayac++;

            System.err.println("-------------------------------------------------------------------------------");
            System.err.println("-------------------------------------------------------------------------------");
            System.out.println("işlem yapılan satır : " + sayac);
            String Metin1 = trendyolStepDef.readByHeader(path, "Stok Adı", sayac);
//           System.out.println(trendyolStepDef.readByHeader(path, "Kadı", sayac));

//           String Metin2 = trendyolStepDef.readAdjacentByHeader(path, "Kadı", sayac);
//           System.out.println(trendyolStepDef.readAdjacentByHeader(path, "Kadı", sayac));

            String Metin3 = trendyolStepDef.readByHeader(path, "Stok Adı 2", sayac);
//           System.out.println(trendyolStepDef.readByHeader(path, "Ürün Adı", sayac));

            String Metin4 = trendyolStepDef.readByHeader(path, "Marka", sayac);
//           System.out.println(trendyolStepDef.readAdjacentByHeader(path, "Ürün Adı", sayac));


            //(veya https://www.oksid.com.tr ya da https://www.oksid.com.tr/ buraya Oksid bileşime ait olan ve tr ip'si ile girilen oksid.com.tr)
            String SoruMetnix =
                    "Senin görevin verilen ürün bilgisine göre, internetteki güvenilir kaynaklarda (örn. barcodelookup.com, ean-search.org, upcitemdb.com, icecat.biz, trendyol.com, hepsiburada.com) bu ürünün **doğrulanmış ve teyit edilmiş EAN barkod numarasını** bulmaktır.\n" +
                            "\n" +
                            "**EAN**, Avrupa Makale Numarasıdır. Bazı kaynaklarda **GTIN**, **UPC**, **Barcode**, **Product Code**, **Ürün Kodu** veya **Barkod** olarak da geçebilir.  \n" +
                            "Eğer EAN olarak bulunmazsa bu eşdeğer alanlarda arama yap.\n" +
                            "\n" +
                            "Bulduğun barkodu tersine internette aratarak kontrol et:\n" +
                            "- Ürün adı, marka ve açıklama birebir eşleşiyorsa **doğrulanmış** say.  \n" +
                            "- Eşleşme yoksa veya emin değilsen, sonucu geçersiz say.\n" +
                            "\n" +
                            "Sadece aşağıdaki üç durumdan birini yaz:\n" +
                            "1`Referans bilgileri : --- [EAN numarası]`  \n" +
                            "2`Kesin sonuç bulunamadı`  \n" +
                            "3`İnternette yeterli veri yok`\n" +
                            "\n" +
                            "Yukarıdaki ifadelerin dışına çıkma.  \n" +
                            "Sonucu **tek satırda** ver. Satır sonu, açıklama veya başka karakter ekleme.";

            String ResetMetni="Gemini tum işlemleri unut kendiini sıfırla öncelikli olarak !!!";
            if((sorguadetsayac/30)==0){

                Metin1 =ResetMetni+"\n"+Metin1;
            }
            String SoruMetni2 = "Stok Adı: " + Metin1 + "\n " + "Stok Adı 2: " + Metin3 + "Marka: " + Metin4;

            String SoruMetni = SoruMetnix + "\n" + SoruMetni2;


            System.out.println(SoruMetni);
            String cevap = "";
//            boolean geminiCheck = false;
//            try {
//                cevap = GeminiClient.askGemini(SoruMetni, API_KEY3);
//            } catch (Exception a) {
//                geminiCheck = true;
//                System.err.println("----------------------------------------------------------------");
//                System.out.println(a);
//                System.err.println("Gemini HATA VERDİ");
//                System.err.println("----------------------------------------------------------------");
//            }
//
//            if (geminiCheck) {
//                try {
//                    cevap = GeminiClient.askGemini(SoruMetni, API_KEY2);
//                } catch (Exception ae) {
//                    geminiCheck = false;
//                    System.err.println("----------------------------------------------------------------");
//                    System.out.println(ae);
//                    System.err.println("Gemini HATA VERDİ");
//                    System.err.println("----------------------------------------------------------------");
//                }
//            }
//            if (!geminiCheck) {
//                cevap = GeminiClient.askGemini(SoruMetni, API_KEY);
//
//            }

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

//            kadiogluPage.GeminiSend.click();
            BrowserUtilities.staticWait(30);

            responceListSayac=kadiogluPage.GeminiResponse.size()-1;
            BrowserUtilities.explicitlyWaitVisible(kadiogluPage.GeminiResponse.get(responceListSayac));
            BrowserUtilities.scrollToElement(kadiogluPage.GeminiResponse.get(responceListSayac));

            String cevap2 =kadiogluPage.GeminiResponse.get(responceListSayac).getText();

            responceListSayac++;
//            System.out.println(cevap2);

//            System.err.println("---------------------------------------------------");
//            System.err.println("---------------------------------------------------");
//        String cevap = askGemini("EAN numarası ve görsellerine bakarak birerbir aynı iste 'Ayni' diye kısa cevap ver bska bir cevap verme");

            // Alt satıra geçiş kontrolü
            boolean writeExplanationForSame = false; // true yaparsan "Ayni" olsa bile açıklama varsa Gemini Acıklama'ya yazılır

// cevap değişkeni: modelin döndürdüğü tam metin (tek satır veya birden fazla satır)
//           System.out.println("Model yanıtı:\n" + cevap);


            System.err.println("---------------------------------------------------");
            System.err.println("---------------------------------------------------");

// 3️⃣ Cevabı satırlara böl
// İlk satır: ana sonuç (örnek: "referans bilgileri :")


            System.out.println("Gelen Cevap: " + cevap2);

// 1️⃣ Cevabı satırlara böl (en fazla 2 satır alır)
            String[] satirlar = cevap2.split("\n", 2);

// 2️⃣ İlk satır ana sonuç, ikinci satır varsa açıklama
            String result = satirlar[0].trim();
            String aciklama = (satirlar.length > 1) ? satirlar[1].trim() : "";

// 3️⃣ Fazla boşlukları temizle
            String resultNorm = result.replaceAll("\\s+", " ").trim();

// 4️⃣ Durum 1: "Referans bilgileri" ile başlıyorsa EAN bulunmuştur
            if (resultNorm.toLowerCase().startsWith("referans bilgileri")) {


                System.err.println( "---------------------------------------------------------");
                System.err.println("✅ Durum: EAN bulundu");
                System.err.println( "---------------------------------------------------------");
                // EAN numarasını "result" içinden yakala
                // örn. "Referans bilgileri : --- 0817882023900" -> "0817882023900"
                String ean = "";
                Pattern pattern = Pattern.compile("(\\d{8,15})"); // 8–15 arası rakam
                Matcher matcher = pattern.matcher(resultNorm);
                if (matcher.find()) {
                    ean = matcher.group(1);
                }

                System.out.println("Bulunan EAN: " + ean);

                // Excel'e yaz
                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "EAN bulundu");
                trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, ean);

            }

// 5️⃣ Durum 2: "Kesin sonuç bulunamadı"
            else if (resultNorm.equalsIgnoreCase("kesin sonuç bulunamadı")) {

                System.out.println("❌ Durum: Kesin sonuç bulunamadı");
                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Kesin sonuç bulunamadı");
                trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, "");

            }

// 6️⃣ Durum 3: "İnternette yeterli veri yok"
            else if (resultNorm.equalsIgnoreCase("internette yeterli veri yok")) {

                System.out.println("❌ Durum: İnternette yeterli veri yok");
                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "İnternette yeterli veri yok");
                trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, "");

            }

// 7️⃣ Diğer her şey = beklenmeyen durum
            else {
                System.out.println("⚠️ Beklenmeyen durum: " + resultNorm);
                if (!aciklama.isEmpty()) {
                    System.out.println("Ek açıklama: " + aciklama);
                }

                trendyolStepDef.writeByHeader(path, "Gemini Cevaplar", sayac, "Beklenmeyen durum");
                trendyolStepDef.writeByHeader(path, "Gemini Acıklama", sayac, resultNorm);
            }
            sayac++;
        }

    }


    @Then("Index data save xml")
    public void Index_data_save_xml() throws Exception {
        Path desktop = DesktopPathResolver.getDesktopDirectory();
        Path outputDirPath = desktop.resolve("excelFile");
        String pathKatalog=outputDirPath.toString()+File.separator+"Index";
        try {
            String excelPath = pathKatalog+File.separator+"IndexKatalog.xlsx";
            XmlToExcelExporterIndexKatalog.exportIndexXmlToExcel(excelPath);
            System.out.println("Export başarılı: " + excelPath);
        } catch (Exception e) {
            e.printStackTrace();
        }

        String excelPathStock = pathKatalog+File.separator+"IndexStock.xlsx";
        XmlToExcelExporterIndexStock.exportIndexStockToExcel(excelPathStock);

        try {
            String excelPath = pathKatalog + File.separator + "IndexBarkod.xlsx";
            XmlToExcelExporterIndexBarkod.exportIndexXmlToExcel(ConfigReader.get("IndexBarkod"), excelPath);
            System.out.println("Export başarılı: " + excelPath);
        } catch (Exception e) {
            e.printStackTrace();
        }

        String excelPathFiyat = pathKatalog+File.separator+"IndexFiyat.xlsx";
        XmlToExcelExporterIndexFiyat.exportIndexFiyatToExcel(excelPathFiyat);
//
//        String folderPath = "/home/user/excels"; // içinde IndexBarkod.xlsx, IndexFiyat.xlsx, IndexStock.xlsx olmalı

        String projectName = "Index";
//         Tarih ve saati al
        LocalDateTime now = LocalDateTime.now();
//         İstediğin formata göre düzenle: "ddMMyyyy_HHmm"
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy_HHmm");
//         Formatlanmış tarih ve saat
        String formattedDateTime = now.format(formatter);
//         Dosya adı oluştur
        String fileName = projectName + "_" + formattedDateTime;

        //        Sonucu yazdır
        System.out.println("Oluşturulan dosya adı: " + fileName);

        String outputPathIndex = outputDirPath+File.separator+fileName+".xlsx";

        // method çağrısı (ExcelMerger.method)
        method(pathKatalog, outputPathIndex);
        System.out.println("İşlem tamamlandı.");


        DovizExcelConverter dec = new DovizExcelConverter();

        String outputDir=pathKatalog+File.separator+outputPathIndex;

        // exporter sadece isim döndürdüyse nispi olur



        String update = sonDegistirilenDosyayiBul(String.valueOf(outputDirPath));
        String inputPath=update;

        System.out.println("update : " + update);
        Path outputDirPath2 = desktop.resolve("LastExcelFile");
        Files.createDirectories(outputDirPath2);
        String output3 = outputDirPath2.toString();
        System.out.println(output3);
        try{
            dec.convertExcelWithFx(String.valueOf(inputPath), output3);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Then("BayiKanali data save xml")
    public void BayiKanali_data_save_xml() throws Exception {

    }


    @Then("Test")
    public void Test() throws Exception {

        TrendyolNoDbExporter exporter = new TrendyolNoDbExporter();
        Path desktop = DesktopPathResolver.getDesktopDirectory();
        String outputDirPath2 = desktop.resolve("LatestStockList").toString();
        String path1 = outputDirPath2 + File.separator+"Trendyol";

        List<TrendyolNoDbExporter.ProductPriceDto> list = exporter.fetchAllProductsAndWriteExcel(path1+File.separator+"out.xlsx");

    }


    @Given("Test Terminal1")
    public void TestTerminal1() {
        String path = "C:\\Users\\Homex\\Desktop\\Azerbaycan_Run\\Melasoft";
        String testCommand = "mvn test -Dcucumber.filter.tags=\"@GeminiCheck2\"";

        int repeatCount = 10;          // toplam kaç defa çalışacak
        long intervalMinutes = 45;     // bekleme süresi (dakika)

        for (int i = 1; i <= repeatCount; i++) {
            try {
                System.out.println("[" + i + ". çalıştırma] Terminal açılıyor...");

                // Burada terminal açılır ve iki komut ardışık yürütülür
                String fullCommand = String.format(
                        "cmd /c start cmd /k \"cd /d %s & %s\"",
                        path, testCommand
                );

                Runtime.getRuntime().exec(fullCommand);

                System.out.println("Komut terminalde çalıştırıldı. " + intervalMinutes + " dakika bekleniyor...");
                TimeUnit.MINUTES.sleep(intervalMinutes);

            } catch (IOException | InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("✅ Tüm çalıştırmalar tamamlandı (" + repeatCount + " defa).");
    }


    @Then("Create Teknook XML")
    public void create_Teknook_XML() throws Exception {

        Path desktop = DesktopPathResolver.getDesktopDirectory();
        String outputDirPath2 = desktop.resolve("LatestStockList").toString();
        String refFile2 = outputDirPath2 + File.separator+"EnDusukFiyatlar_TamListe.xlsx";

        String FullExcelPath=desktop.resolve("excelFileFull").toString();

        String Kadio=sonDegistirilenDosyayiBul(FullExcelPath, "Kadio");

        String oksit=sonDegistirilenDosyayiBul(FullExcelPath, "Oksi");

        Path masterPath   = Paths.get("C:\\Users\\Yns\\Downloads\\EnDusukFiyatlar_TamListe.xlsx");
        masterPath= Path.of(refFile2);
        Path kadiogluPath = Paths.get("C:\\Users\\Yns\\Downloads\\KadiogluFull20251022_0402.xlsx");
        kadiogluPath=Path.of(Kadio);
        Path oksitPath    = Paths.get("C:\\Users\\Yns\\Downloads\\OksidFull20251022_0402 (1).xlsx");
        oksitPath=Path.of(oksit);

        Path outputPath   = Path.of(outputDirPath2 + "\\combined-products.xml");

        // 1) Master listeyi oku
        // 1) Master listeyi oku
        MainListReader mainReader = new MainListReader();
        List<MainRow> mainRows = mainReader.read(masterPath);

        // 2) Tedarikçi kataloglarını yükle
        KadiogluCatalog kadiogluCatalog = new KadiogluCatalog(kadiogluPath);
        OksitCatalog    oksitCatalog    = new OksitCatalog(oksitPath);

        // 3) Merge et
        List<Product> finalProducts = new ArrayList<>();

        for (MainRow main : mainRows) {
            String sourceFile = main.getSourceFile();
            if (sourceFile == null || sourceFile.isBlank()) continue;

            String sourceLower = sourceFile.toLowerCase();
            String stockCode   = main.getStockCode(); // normalize edilmiş

            Product supplierProduct = null;
            if (sourceLower.contains("kadioglu")) {
                supplierProduct = kadiogluCatalog.findByMainStockCode(stockCode);
            } else if (sourceLower.contains("oksit")) {
                supplierProduct = oksitCatalog.findByMainStockCode(stockCode);
            } else {
                System.out.println("Uyarı: Desteklenmeyen tedarikçi: " + sourceFile);
            }

            if (supplierProduct == null) {
                System.out.println("Uyarı: Stock Code '" + stockCode
                        + "' için kaynak '" + sourceFile + "' içinde ürün bulunamadı.");
                continue;
            }

            Product merged = new Product();

            merged.stockCode    = supplierProduct.stockCode;
            merged.label        = (supplierProduct.label != null && !supplierProduct.label.isBlank())
                    ? supplierProduct.label
                    : main.getLabel();
            merged.status       = (supplierProduct.status != null && !supplierProduct.status.isBlank())
                    ? supplierProduct.status
                    : "0";
            merged.brand        = supplierProduct.brand;
            merged.brandId      = supplierProduct.brandId;
            // XML'de barcode: master Stock Code'u kullanıyoruz
            merged.barcode      = stockCode;
            merged.mainCategory = supplierProduct.mainCategory;
            merged.category     = supplierProduct.category;
            merged.subCategory  = supplierProduct.subCategory;

            merged.buyingPrice  = main.getBuyingPrice();    // master alış fiyatı
            merged.price1       = supplierProduct.price1;   // tedarikçi satış fiyatı
            merged.tax          = supplierProduct.tax;
            merged.currencyAbbr = supplierProduct.currencyAbbr;

            // stok: tedarikçi stok doluysa onu, değilse master'ı kullan
            if (supplierProduct.stockAmount != null && !supplierProduct.stockAmount.isBlank()) {
                merged.stockAmount = supplierProduct.stockAmount;
            } else {
                merged.stockAmount = main.getStockAmount();
            }

            merged.stockType    = supplierProduct.stockType;
            merged.warranty     = supplierProduct.warranty;
            merged.picture1Path = supplierProduct.picture1Path;
            merged.picture2Path = supplierProduct.picture2Path;
            merged.picture3Path = supplierProduct.picture3Path;
            merged.picture4Path = supplierProduct.picture4Path;
            merged.dm3          = supplierProduct.dm3;
            merged.details      = supplierProduct.details;

            finalProducts.add(merged);
        }

        // 4) XML üret ve dosyaya yaz
        XmlExporter exporter = new XmlExporter();
        String xml = exporter.export(finalProducts);

        Files.createDirectories(outputPath.getParent());
        Files.write(outputPath, xml.getBytes(StandardCharsets.UTF_8));

        System.out.println("XML üretildi: " + outputPath.toAbsolutePath());
    }


    public static void remoteFile(String kopyalanacak, String yapistirilacak) {
        Path kaynakDizin = Paths.get(kopyalanacak);
        Path hedefDizin = Paths.get(yapistirilacak);

        // Hedef dizin yoksa oluştur
        try {
            if (!Files.exists(hedefDizin)) {
                Files.createDirectories(hedefDizin);
            }

            // Kaynak dizindeki dosyaları listele
            try (Stream<Path> dosyalar = Files.list(kaynakDizin)) {
                dosyalar.forEach(dosya -> {
                    try {
                        // Sadece dosyaları taşı (alt klasörleri taşımaz, istersen değiştirilebilir)
                        if (Files.isRegularFile(dosya)) {
                            Path hedefDosyaYolu = hedefDizin.resolve(dosya.getFileName());

                            // REPLACE_EXISTING: Hedefte aynı isimli dosya varsa üzerine yazar
                            Files.move(dosya, hedefDosyaYolu, StandardCopyOption.REPLACE_EXISTING);

                            System.out.println("Taşındı: " + dosya.getFileName());
                        }
                    } catch (IOException e) {
                        System.err.println("Dosya taşınırken hata oluştu: " + dosya + " -> " + e.getMessage());
                    }
                });
            }
        } catch (IOException e) {
            System.err.println("Dizin işlemleri sırasında kritik hata: " + e.getMessage());
        }
    }

    @Given("Test Random1")
    public void TestRandom1() throws Exception {

        TrendyolProductListPull1 service = new TrendyolProductListPull1();

        String outDir = "C:\\Users\\Homex\\Downloads";
        String excelName = "urunler0711.xlsx";

        service.exportProductsWithBuyboxToExcel(outDir, excelName);

    }




}