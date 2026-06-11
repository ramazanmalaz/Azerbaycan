package com.sites.step_def.Trendyol;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sites.pages.*;
//import com.sites.step_def.TrendyolProductListPull;
import com.sites.utilities.BrowserUtilities;
import com.sites.utilities.ConfigReader;

import com.sites.utilities.Driver;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;


public class TrendyolStepDef {

        static ETaxesPage eTaxesPage = new ETaxesPage();
        BasePage basePage = new BasePage();

        TrendyolPage trendyolPage = new TrendyolPage();

        DengePage dengePage = new DengePage();

    @When("log in to Trendyol site")
    public void log_in_to_trendyol_site() {

        BrowserUtilities.waitUntilPageLoaded();
        String url = "Trendyol";

        String user = "User" + url;
        System.out.println(user);
        BrowserUtilities.staticWait(1);
//        BrowserUtilities.explicitlyWaitVisible(OksitPage.userNameOksit);
        String user1 = ConfigReader.get(user);
        trendyolPage.userNameTrendyol.sendKeys(user1);

        //       BrowserUtilities.explicitlyWaitVisible( oksitPage.userPassW);
        String pass = "Pass" + url;
        System.out.println(pass);
        String pass1 = ConfigReader.get(pass);
        trendyolPage.userPassTrendyol.sendKeys(pass1);


        BrowserUtilities.staticWait(1);
        trendyolPage.LoginButtonTrendyol.click();

        BrowserUtilities.staticWait(1);


        try {
            trendyolPage.TelSecIlerle.click();
        } catch (Exception e) {
            System.out.println("No phone verification step.");
        }
        BrowserUtilities.staticWait(30);



        int deneme = 0;
        boolean gorundu = false;

        while (deneme < 15) {
            try {
                if(trendyolPage.SmsKodu.isDisplayed()){
                    BrowserUtilities.staticWait(20);
                    deneme++;
                };

            } catch (Exception e) {
                break; // element bulunduysa döngüden çık

            }
        }


    }


    //Then add product to excel list
    @Then("add product to excel list")
    public void add_product_to_excel_list() throws InterruptedException, IOException {
      String userHome = System.getProperty("user.home");
        // Downloads klasörüne yol oluştur
        Path downloadPath = Paths.get(userHome, "Downloads", "test.xlsx");
        String path = downloadPath.toString();
        BrowserUtilities.waitUntilPageLoaded();
//        trendyolPage.UrunlerMenu.click();
//        BrowserUtilities.waitUntilPageLoaded();
//        BrowserUtilities.staticWait(1);
//        trendyolPage.YeniUrunEkle.click();
//        BrowserUtilities.waitUntilPageLoaded();
//        BrowserUtilities.staticWait(1);
//        trendyolPage.BarkodIleUrunAra.click();
//        BrowserUtilities.staticWait(1);

        try{
            trendyolPage.PopUpClose.click();
        } catch (Exception e) {
            System.out.println("No popup to close.");
        }
        //dongu baslangıcı
        //dongu baslangıcı

        String baslik = "Barkod";
        int sayac=1868;
        int satirSayisi=sayac+2;
        try {
            satirSayisi = sayilariSay(path, baslik);
            System.out.println("\"" + baslik + "\" başlığı altındaki dolu satır sayısı: " + satirSayisi);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }

        System.out.println("sayac : "+sayac);
        System.out.println("satirSayisi : "+ satirSayisi);
       while (sayac<satirSayisi){

            basePage.openHomePage("TrendyolUrunEkle2");
            BrowserUtilities.waitUntilPageLoaded();

            String barkod = readBarkodByRow(path, sayac);
            barkodNoGir(barkod);
//        barkodNoGir("8682226020016");

           try{
               BrowserUtilities.explicitlyWaitVisible(trendyolPage.AraButonu2);
           }catch (Exception e){

           }

            try {
                trendyolPage.AraButonu2.click();
            } catch (Exception e) {
                System.err.println("SİTE ACILAMADI VE SAYFADA ARA BUTONU BULUNAMADI");
            }
            BrowserUtilities.waitUntilPageLoaded();
            //Information sütunu yoksa ekle
            addWordIfNotExists(path, 1, "Information");
            int sayac2 = 0;
            try {
                trendyolPage.UrunuSecButonlari.get(0).click();
            } catch (Exception e) {
                System.out.println("No product to select görülmedi.");
                sayac2++;
//            writeByHeader(path, "Information", sayac, "No Product");
            }
            try {
                trendyolPage.UrunuSecButonlari2.get(0).click();
            } catch (Exception e) {
                System.out.println("No product to select 2 de görülmedi.");
//            writeByHeader(path, "Information", sayac, "No Product");
                sayac2 = sayac2 + 1;
            }
            try {
                trendyolPage.UrunuSecButonu.click();
            } catch (Exception e) {
                sayac2 = sayac2 + 1;
                System.out.println("No product to select 3. kez.");

                if (sayac2 == 3) {
                    writeByHeader(path, "Information",sayac, "No Product/Ürün bulunamadı");

                    sayac=sayac+1;
                    continue;
                }
            }
            BrowserUtilities.waitUntilPageLoaded();

            try {
                if (trendyolPage.UrunListedeUyariMesaji.isDisplayed()) {
                    writeByHeader(path, "Information", sayac, "the product has been added before");
                    sayac=sayac+1;
                    continue;

                }
            } catch (Exception e) {
                System.out.println("No warning message about product.");
                String nextToManCode = readAdjacentByHeader(path, "Buying Price", sayac);
                //Ondalık ayırıcıyı nokta yap, 2 ondalık basamağa yuvarla
                nextToManCode = formatDoubleString(nextToManCode);
//                System.out.println("nextToManCode = " + nextToManCode);


                nextToManCode = nextToManCode.replace(",", ".");
                System.out.println("----------------------------------------------------------------");
                System.out.println("ürün satis fiyatı  = " + nextToManCode);


//        trendyolPage.UrunFiyatBarList.get(0).sendKeys(nextToManCode);
                WebElement el = trendyolPage.UrunFiyatBarList.get(0);

// 1. focus + select all + delete
                new Actions(Driver.get()).moveToElement(el).click().sendKeys(Keys.chord(Keys.CONTROL, "a")).sendKeys(Keys.BACK_SPACE).perform();

// 2. gönderilecek string: formatDoubleString(...) ile hazırla
                String toSend = formatDoubleString(nextToManCode); // aşağıda önerilen implementation var

// 3. gönder
                el.sendKeys(toSend);

// 4. kısa bekleme, sonra değeri oku / doğrula
                Thread.sleep(200);
                String actual = (String) ((JavascriptExecutor) Driver.get()).executeScript("return arguments[0].value||arguments[0].innerText||'';", el);
                System.out.println("gönderilen: " + toSend + " --- görüntülenen: " + actual);


//                BrowserUtilities.staticWait(1);
                String stockAmount = readByHeader(path, "Stock Amount", sayac);
                System.out.println("stockAmount : " + stockAmount);

//        trendyolPage.StokAdediBar.sendKeys(stockAmount);

                new Actions(Driver.get())
                        .click(trendyolPage.StokAdediBar)
                        .pause(Duration.ofMillis(200))
                        .sendKeys(stockAmount)
                        .sendKeys(Keys.TAB)
                        .perform();


                String ManufacturerCode = readByHeader(path, "Manufacturer Code", sayac);
                System.out.print("Manufacturer : ");
                System.out.println(ManufacturerCode);

                if (ManufacturerCode == "") {
//                    System.out.println("Excelde Stock Code bilgisi yok");
                } else {
                    trendyolPage.UrunStokKoduBar.sendKeys(ManufacturerCode);
                }
            }

//            System.out.println(trendyolPage.UrunTrendyolKayitAdi.getText());

            String Information = trendyolPage.UrunTrendyolKayitAdi.getText();

            System.out.println("---------------------------------------------------------------------------");

            Information = cleanInformationData(Information);

//            System.out.println(Information);

            writeByHeader(path, "Information", sayac, Information);


            try {
                BrowserUtilities.explicitlyWaitVisible(trendyolPage.UrunCheckPoint);
            }catch (Exception e){

            }
           System.out.println("trendyolPage.UrunCheckPoint butonu görünür mü : "+ trendyolPage.UrunCheckPoint.isDisplayed());
           try {
               BrowserUtilities.clickButtonWithJS(trendyolPage.UrunCheckPoint);
           }catch ( Exception e){
               System.out.println("ürün bilgileri sisteme kaydedilemedi. hata oluştu. bir sonraki ürün geciliyor ");
               writeByHeader(path, "Information", sayac, "ürün bilgileri sisteme kaydedilemedi. hata oluştu, ürün kaydedilemedi");
               sayac=sayac+1;
               continue;
           }

           try {
               BrowserUtilities.explicitlyWaitVisible(trendyolPage.UrunUygula);
           }catch (Exception e){}


           trendyolPage.UrunUygula.click();

           System.out.println("trendyolPage.OnaylaVeSatisaAcButonu görünür mi : " + trendyolPage.OnaylaVeSatisaAcButonu.isDisplayed());
           trendyolPage.OnaylaVeSatisaAcButonu.click();

           System.out.println("suan işlemi biten satır numarası : "+sayac);
            sayac=sayac+1;
        };
    }


  //  Add the product to the Excel list with the product name
//Add the product to the Excel list with the product name
    @Then("Add the product to the Excel list with the product name")
    public void Add_the_product_to_the_Excel_list_with_the_product_name() throws InterruptedException, IOException {
        String userHome = System.getProperty("user.home");
        // Downloads klasörüne yol oluştur
        Path downloadPath = Paths.get(userHome, "Downloads", "test.xlsx");
        String path = downloadPath.toString();;
        BrowserUtilities.waitUntilPageLoaded();

        try{
            trendyolPage.PopUpClose.click();
        } catch (Exception e) {
            System.out.println("No popup to close.");
        }
        //dongu baslangıcı

        String baslik = "Label";
        int sayac=1790;
        int satirSayisi=sayac+2;
        try {
            satirSayisi = sayilariSay(path, baslik);
            System.out.println("\"" + baslik + "\" başlığı altındaki dolu satır sayısı: " + satirSayisi);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
        }

        System.out.println("sayac : "+sayac);
        System.out.println("satirSayisi : "+ satirSayisi);

        String CheckValue = "No Product/Ürün bulunamadı";
        String CheckValue2 = "SİTE ACILAMADI VE SAYFADA ARA BUTONU BULUNAMADI";
        String CheckValue3 = "Ürün bilgileri sisteme kaydedilemedi. hata oluştu, ürün kaydedilemedi";



        while (sayac<satirSayisi){
            boolean check2= false;
            boolean check3=false;


            basePage.openHomePage("TrendyolUrunAdiylaEkle");
            BrowserUtilities.waitUntilPageLoaded();

            String InformationValue= readByHeader(path, "Information", sayac);

            System.out.println("-----------------------------------------------------------------------------------");
            System.out.println("Satır yazılma durumu : ");
            System.out.println(InformationValue);
            System.out.println("-----------------------------------------------------------------------------------");

            check2 = InformationValue.contains(CheckValue) || InformationValue.contains(CheckValue2);
            check3 = check2 || InformationValue.contains(CheckValue3);

            if (!check3) {
                System.err.println("Urun daha once kaydedilmiş");
                sayac++;
                continue;
            }

            String Label =readAdjacentByHeader(path, "Label", sayac);

            BrowserUtilities.staticWait(1);

            try{
                trendyolPage.UrunAramaCubugu.isDisplayed();
                System.out.println("trendyolPage.UrunAramaCubugu.isDisplayed();"+ trendyolPage.UrunAramaCubugu.isDisplayed());
            }catch (Exception e){
                System.out.println("Urun ismi yazam cubugu görünmedi");
            }

            String mevcutDeger = trendyolPage.UrunAramaCubugu.getAttribute("value");

            if (mevcutDeger != null && !mevcutDeger.trim().isEmpty()) {
                // Değer varsa temizle
                trendyolPage.UrunAramaCubugu.clear();
            }

            if (Label != null && !Label.trim().isEmpty()) {
                trendyolPage.UrunAramaCubugu.sendKeys(Label);
            }else{
                System.err.println("yine hata olustu");
                System.err.println("Urun ismi boş");
                sayac++;
                continue;
            }
//        barkodNoGir("8682226020016");

            try{
                BrowserUtilities.explicitlyWaitVisible(trendyolPage.AraButonu2);
            }catch (Exception e){

            }

            try {
                trendyolPage.AraButonu2.click();
            } catch (Exception e) {
                System.err.println("SİTE ACILAMADI VE SAYFADA ARA BUTONU BULUNAMADI");

                System.err.println("yine hata olustu");
                sayac++;
                continue;
            }

            BrowserUtilities.waitUntilPageLoaded();

            try{
                BrowserUtilities.explicitlyWaitVisible(trendyolPage.UrunuSecButonlari2.get(0));
            }catch (Exception e){}

            try {
                trendyolPage.UrunuSecButonlari2.get(0).click();
            } catch (Exception e) {
                System.out.println("urun sec butonu calısmadı.");
             System.err.println("SİTE ACILAMADI VE SAYFADA ARA BUTONU BULUNAMADI");

                System.err.println("yine hata olustu");
                sayac++;
                continue;
            }

            BrowserUtilities.waitUntilPageLoaded();

            try {
                if (trendyolPage.UrunListedeUyariMesaji.isDisplayed()) {
                    writeByHeader(path, "Information", sayac, "the product has been added before");
                    sayac=sayac+1;

                }
            } catch (Exception e) {
                System.out.println("No warning message about product.");

                String nextToManCode = readAdjacentByHeader(path, "Buying Price", sayac);
                //Ondalık ayırıcıyı nokta yap, 2 ondalık basamağa yuvarla
                nextToManCode = formatDoubleString(nextToManCode);
//                System.out.println("nextToManCode = " + nextToManCode);


                nextToManCode = nextToManCode.replace(",", ".");
                System.out.println("----------------------------------------------------------------");
                System.out.println("ürün satis fiyatı  = " + nextToManCode);


//        trendyolPage.UrunFiyatBarList.get(0).sendKeys(nextToManCode);
                WebElement el = trendyolPage.UrunFiyatBarList.get(0);

// 1. focus + select all + delete
                new Actions(Driver.get()).moveToElement(el).click().sendKeys(Keys.chord(Keys.CONTROL, "a")).sendKeys(Keys.BACK_SPACE).perform();

// 2. gönderilecek string: formatDoubleString(...) ile hazırla
                String toSend = formatDoubleString(nextToManCode); // aşağıda önerilen implementation var

// 3. gönder
                el.sendKeys(toSend);

// 4. kısa bekleme, sonra değeri oku / doğrula
                Thread.sleep(200);
                String actual = (String) ((JavascriptExecutor) Driver.get()).executeScript("return arguments[0].value||arguments[0].innerText||'';", el);
                System.out.println("gönderilen: " + toSend + " --- görüntülenen: " + actual);


//                BrowserUtilities.staticWait(1);
                String stockAmount = readByHeader(path, "Stock Amount", sayac);
                System.out.println("stockAmount : " + stockAmount);

//        trendyolPage.StokAdediBar.sendKeys(stockAmount);

                new Actions(Driver.get())
                        .click(trendyolPage.StokAdediBar)
                        .pause(Duration.ofMillis(200))
                        .sendKeys(stockAmount)
                        .sendKeys(Keys.TAB)
                        .perform();


                String ManufacturerCode = readByHeader(path, "Manufacturer Code", sayac);
                System.out.print("Manufacturer : ");
                System.out.println(ManufacturerCode);

                if (ManufacturerCode == "") {
//                    System.out.println("Excelde Stock Code bilgisi yok");
                } else {
                    trendyolPage.UrunStokKoduBar.sendKeys(ManufacturerCode);
                }
            }

//            System.out.println(trendyolPage.UrunTrendyolKayitAdi.getText());

            String Information = trendyolPage.UrunTrendyolKayitAdi.getText();

            System.out.println("---------------------------------------------------------------------------");

            Information = cleanInformationData(Information);

//            System.out.println(Information);

            writeByHeader(path, "Information", sayac, Information);


            try {
                BrowserUtilities.explicitlyWaitVisible(trendyolPage.UrunCheckPoint);
            }catch (Exception e){

            }
            System.out.println("trendyolPage.UrunCheckPoint butonu görünür mü : "+ trendyolPage.UrunCheckPoint.isDisplayed());
            try {
                BrowserUtilities.clickButtonWithJS(trendyolPage.UrunCheckPoint);
            }catch ( Exception e){
                System.out.println("ürün bilgileri sisteme kaydedilemedi. hata oluştu. bir sonraki ürün geciliyor ");
                writeByHeader(path, "Information", sayac, "ürün bilgileri sisteme kaydedilemedi. hata oluştu, ürün kaydedilemedi");
                sayac=sayac+1;
                continue;
            }

            try {
                BrowserUtilities.explicitlyWaitVisible(trendyolPage.UrunUygula);
            }catch (Exception e){}


            trendyolPage.UrunUygula.click();

            System.out.println("trendyolPage.OnaylaVeSatisaAcButonu görünür mi : " + trendyolPage.OnaylaVeSatisaAcButonu.isDisplayed());
            trendyolPage.OnaylaVeSatisaAcButonu.click();

            System.out.println("suan işlemi biten satır numarası : "+sayac);
            sayac=sayac+1;

        }
 }


    @Given("Trenyol product information with API test")
    public void trenyol_product_information_with_apı_test() throws Exception {

//        TrendyolProductListPull service = new TrendyolProductListPull();
//
//        // Burada path ve dosya ismini sen belirliyorsun
//
//        String outDir =  "C:\\Users\\Yns\\Downloads";   // Klasör yolu
//        String excelName = "urunler.xlsx"; // Dosya adı

//        List<Map<String,Object>> products = service.fetchAllProductsAndSaveRaw(outDir, 200);
//
//        service.exportProductsToExcelWithDiagnostics(outDir, excelName, products);
    }




    public void barkodNoGir(String barkodNo) {
        String mevcutDeger = trendyolPage.UrunAramaCubugu.getAttribute("value");
        // Eğer alan boş değilse temizle
        if (mevcutDeger != null && !mevcutDeger.isEmpty()) {
            try {
                trendyolPage.UrunAramaCubugu.clear();
            } catch (Exception e) {
                // Bazı özel inputlar clear() ile silinmez, alternatif yol
                trendyolPage.UrunAramaCubugu.sendKeys(Keys.CONTROL + "a");
                trendyolPage.UrunAramaCubugu.sendKeys(Keys.DELETE);
            }
        }

        // Yeni değer gönder
        trendyolPage.UrunAramaCubugu.sendKeys(barkodNo);
//        trendyolPage.AraButonu.get(0).click();
    }


    private static final DataFormatter FORMATTER = new DataFormatter(Locale.ROOT);

    /** (1) Barkod sütunundan i'inci veri satırını oku */
    public static String readBarkodByRow(String path, int dataRowIndex) throws IOException {
        return readByHeader(path, null, "Barkod", dataRowIndex);
    }

    /** (2) Verilen başlıktaki sütundan i'inci veri satırını oku (ilk sayfa). */
    public static String readByHeader(String path, String headerName, int dataRowIndex) throws IOException {
        return readByHeader(path, null, headerName, dataRowIndex);
    }

    /** İstersen sayfa adı da verebilirsin; vermezsen ilk sayfa kullanılır. */
    public static String readByHeader(String path, String sheetName, String headerName, int dataRowIndex) throws IOException {
        try (InputStream in = Files.newInputStream(Path.of(path));
             Workbook wb = new XSSFWorkbook(in)) {

            Sheet sheet = (sheetName == null) ? wb.getSheetAt(0) : wb.getSheet(sheetName);
            if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);

            int col = findColumnIndexByHeader(sheet, headerName);
            Row row = sheet.getRow(dataRowIndex);
            if (row == null) return "";

            Cell cell = row.getCell(col);
            if (cell == null) return "";

            if (cell.getCellType() == CellType.NUMERIC) {
                // Locale.TR kullanarak virgül formatında string üret
                NumberFormat format = NumberFormat.getInstance(new Locale("tr", "TR"));
                format.setGroupingUsed(false);
                return format.format(cell.getNumericCellValue());
            }

            return FORMATTER.formatCellValue(cell);
        }
    }

    /** (3) Verilen başlıktaki sütunun i'inci satırına değer yaz ve kaydet. */
    public static void writeByHeader(String path, String headerName, int dataRowIndex, Object value) throws IOException {
        writeByHeader(path, null, headerName, dataRowIndex, value);
    }

    public static void writeByHeader(String path, String sheetName, String headerName, int dataRowIndex, Object value) throws IOException {
        File file = Path.of(path).toFile();

        try (InputStream in = new FileInputStream(file);
             Workbook wb = new XSSFWorkbook(in)) {

            Sheet sheet = (sheetName == null) ? wb.getSheetAt(0) : wb.getSheet(sheetName);
            if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);

            int col = findColumnIndexByHeader(sheet, headerName);

            Row row = sheet.getRow(dataRowIndex);
            if (row == null) row = sheet.createRow(dataRowIndex);

            Cell cell = row.getCell(col);
            if (cell == null) cell = row.createCell(col);

            setCellValue(cell, value);

            try (OutputStream out = new FileOutputStream(file)) {
                wb.write(out);
            }
        }
    }

    /** (4) Verilen başlığın **bir yanındaki (sağ)** sütundan i'inci satırı oku. */
    public static String readAdjacentByHeader(String path, String headerName, int dataRowIndex) throws IOException {
        return readAdjacentByHeader(path, null, headerName, dataRowIndex);
    }

    public static String readAdjacentByHeader(String path, String sheetName, String headerName, int dataRowIndex) throws IOException {
        try (InputStream in = Files.newInputStream(Path.of(path));
             Workbook wb = new XSSFWorkbook(in)) {

            Sheet sheet = (sheetName == null) ? wb.getSheetAt(0) : wb.getSheet(sheetName);
            if (sheet == null) throw new IllegalArgumentException("Sheet not found: " + sheetName);

            int baseCol = findColumnIndexByHeader(sheet, headerName);
            int targetCol = baseCol + 1;

            Row row = sheet.getRow(dataRowIndex);
            if (row == null) return "";

            Cell cell = row.getCell(targetCol);
            if (cell == null) return "";

            FormulaEvaluator evaluator = wb.getCreationHelper().createFormulaEvaluator();
            DataFormatter formatter = new DataFormatter();

            if (cell.getCellType() == CellType.FORMULA) {
                CellValue cv = evaluator.evaluate(cell);
                if (cv != null) {
                    switch (cv.getCellType()) {
                        case NUMERIC:
                            return Double.toString(cv.getNumberValue());
                        case STRING:
                            return cv.getStringValue();
                        case BOOLEAN:
                            return Boolean.toString(cv.getBooleanValue());
                        case ERROR:
                            return "#ERROR";
                    }
                }
                // fallback: cached
                return formatter.formatCellValue(cell, evaluator);
            } else {
                // normal hücre (numeric, string, vs.)
                return formatter.formatCellValue(cell, evaluator);
            }
        }
    }




    // ---------- yardımcılar ----------

    /** Başlıklarda eşleşmeyi (case-insensitive & trim) yapar, yoksa hata fırlatır. */
    private static int findColumnIndexByHeader(Sheet sheet, String headerName) {
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) throw new IllegalStateException("Header row (row 0) is missing.");

        String wanted = norm(headerName);
        for (Cell cell : headerRow) {
            String text = norm(FORMATTER.formatCellValue(cell));
            if (wanted.equals(text)) {
                return cell.getColumnIndex();
            }
        }
        throw new IllegalArgumentException("Header not found: '" + headerName + "'");
    }

    private static String norm(String s) {
        return s == null ? "" : s.trim().replace('\u00A0',' ').toLowerCase(Locale.ROOT);
    }

    private static void setCellValue(Cell cell, Object value) {
        if (value == null) { cell.setBlank(); return; }
        if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else {
            cell.setCellValue(String.valueOf(value));
        }
    }

    public static String formatDoubleString(String input) {
        // Virgül varsa noktaya çevir (ondalık ayırıcı olarak)
        String cleanedInput = input.replace(",", ".");

        double value;
        try {
            value = Double.parseDouble(cleanedInput);
        } catch (NumberFormatException e) {
            return "Geçersiz sayı formatı: " + input;
        }

        // İki ondalık basamağa yuvarla (50 ve üstü yukarı, altı aşağı)
        double roundedValue = customRound(value);

        // Tekrar string'e çevir, 2 ondalık hane ile
        DecimalFormat df = new DecimalFormat("#.00");


        return df.format(roundedValue);
    }

    private static double customRound(double value) {
        // x.xx değerindeki .xx kısmını bul
        double fractional = value * 100 - (int)(value * 100);

        // 0.50 ve üstü yukarı, altı aşağı yuvarla
        if (fractional >= 0.5) {
            return Math.ceil(value * 100) / 100.0;
        } else {
            return Math.floor(value * 100) / 100.0;
        }
    }

    public static void addWordIfNotExists(String filePath, int rowNumber, String word) throws IOException {
        FileInputStream fis = new FileInputStream(filePath);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0); // İlk sayfa, istersen sheet ismiyle de alabilirsin
        Row row = sheet.getRow(rowNumber - 1); // Excel'de 1-based, POI'de 0-based index

        if (row == null) {
            row = sheet.createRow(rowNumber - 1);
        }

        boolean exists = false;
        int lastCellIndex = -1;

        // Satırdaki tüm hücreleri kontrol et
        for (Cell cell : row) {
            if (cell.getCellType() == CellType.STRING && cell.getStringCellValue().equals(word)) {
                exists = true;
                break;
            }
            lastCellIndex = Math.max(lastCellIndex, cell.getColumnIndex());
        }

        if (!exists) {
            // Son dolu sütundan sonraki hücreye yaz
            Cell newCell = row.createCell(lastCellIndex + 1, CellType.STRING);
            newCell.setCellValue(word);
        }

        fis.close();

        FileOutputStream fos = new FileOutputStream(filePath);
        workbook.write(fos);
        fos.close();
        workbook.close();
    }



    public static void typeSlowly(WebDriver driver, WebElement input, String value, long delayMs) throws InterruptedException {
        input.click();
        try {
            // select all + delete
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        } catch (Exception e) {
            // mac: try command
            try { input.sendKeys(Keys.chord(Keys.COMMAND, "a")); } catch (Exception e2) {}
        }
        input.sendKeys(Keys.BACK_SPACE);
        for (char c : value.toCharArray()) {
            input.sendKeys(String.valueOf(c));
            Thread.sleep(delayMs);
        }
        // force blur so plugin formats
        input.sendKeys(Keys.TAB);
    }


    public static String cleanInformationData(String input) {
        if (input == null) return null;

        // 1. Satır sonu (\n, \r) ve tab karakterlerini boşluk yap
        String cleaned = input.replaceAll("[\\t\\n\\r]+", " ");

        // 2. Fazla boşlukları tek boşluğa indir
        cleaned = cleaned.replaceAll(" +", " ").trim();

        // 3. Eğer "KDV" varsa oradan sonrasını sil
        int kdvIndex = cleaned.indexOf("KDV");
        if (kdvIndex != -1) {
            cleaned = cleaned.substring(0, kdvIndex).trim();
        }

        return cleaned;
    }



    public static int sayilariSay(String path, String baslik) throws IOException {
        FileInputStream fis = new FileInputStream(path);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0); // ilk sayfa (tek sayfa varsayılıyor)

        // Başlık satırı (ilk satır) alınır
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            workbook.close();
            throw new IllegalArgumentException("Excel dosyasında başlık satırı yok.");
        }

        // Başlık sütununun index'ini bul
        int targetColumnIndex = -1;
        for (Cell cell : headerRow) {
            if (baslik.equalsIgnoreCase(cell.getStringCellValue().trim())) {
                targetColumnIndex = cell.getColumnIndex();
                break;
            }
        }

        if (targetColumnIndex == -1) {
            workbook.close();
            throw new IllegalArgumentException("Belirtilen başlık bulunamadı: " + baslik);
        }

        // Dolu hücreleri say (başlık satırı hariç)
        int count = 0;
        for (int i = 1; i <= sheet.getLastRowNum(); i++) { // 1'den başla çünkü 0 başlık satırı
            Row row = sheet.getRow(i);
            if (row != null) {
                Cell cell = row.getCell(targetColumnIndex);
                if (cell != null && !cell.toString().trim().isEmpty()) {
                    count++;
                }
            }
        }

        workbook.close();
        return count;
    }
    private static final ObjectMapper mapper = new ObjectMapper();

// excel doldurma kısmında


    public void exportProductsToExcelWithDiagnostics(String excelDir, String excelName, List<Map<String,Object>> products, List<String> diagnostics) throws Exception {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet s = wb.createSheet("Products");
            int r = 0;
            Row header = s.createRow(r++);
            String[] cols = new String[] {"merchantSku","barcode","title","price","stock","approved","status","createdDate","lastModifiedDate","rawJson"};
            for (int i=0;i<cols.length;i++) header.createCell(i).setCellValue(cols[i]);

            for (Map<String,Object> p : products) {
                Row row = s.createRow(r++);
                for (int c = 0; c < cols.length-1; c++) {
                    String key = cols[c];
                    Object val = p.getOrDefault(key, p.get(toAlternateKey(key))); // attempt alt keys if present
                    row.createCell(c).setCellValue(val == null ? "" : val.toString());
                }


                // rawJson
                row.createCell(cols.length-1).setCellValue(mapper.writeValueAsString(p));
            }

            // Diagnostics sheet if products empty or diagnostics exist
            if ((products == null || products.isEmpty()) || (diagnostics != null && !diagnostics.isEmpty())) {
                Sheet d = wb.createSheet("Diagnostics");
                int dr = 0;
                for (String line : diagnostics) {
                    Row row = d.createRow(dr++);
                    row.createCell(0).setCellValue(line);
                }
            }

            String outPath = excelDir.endsWith("\\") || excelDir.endsWith("/") ? excelDir + excelName : excelDir + System.getProperty("file.separator") + excelName;
            try (FileOutputStream fos = new FileOutputStream(outPath)) {
                wb.write(fos);
            }
            System.out.println("Excel yazıldı: " + outPath);
        }
    }

    private String toAlternateKey(String key) {
        // map column name to possible JSON field alternatives
        switch (key) {
            case "merchantSku": return "merchantSku";
            case "barcode": return "barcode";
            case "title": return "title";
            case "price": return "sellingPrice";
            case "stock": return "quantity";
            default: return key;
        }
    }

    public static int satirSayisiSonDoluyaKadar(String path, String baslik) throws IOException {
        FileInputStream fis = new FileInputStream(path);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0);

        // Başlık satırı (genellikle ilk satır, index 0)
        Row headerRow = sheet.getRow(0);
        if (headerRow == null) {
            workbook.close();
            throw new IllegalArgumentException("Başlık satırı yok.");
        }

        // Başlık sütununun index'ini bul
        int baslikIndex = -1;
        for (Cell cell : headerRow) {
            if (baslik.equalsIgnoreCase(cell.getStringCellValue().trim())) {
                baslikIndex = cell.getColumnIndex();
                break;
            }
        }

        if (baslikIndex == -1) {
            workbook.close();
            throw new IllegalArgumentException("Belirtilen başlık bulunamadı: " + baslik);
        }

        // En son dolu hücreye kadar olan satır sayısını bul
        int lastNonEmptyRowIndex = -1;
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                Cell cell = row.getCell(baslikIndex);
                if (cell != null && !cell.toString().trim().isEmpty()) {
                    lastNonEmptyRowIndex = i;
                }
            }
        }

        workbook.close();

        // Eğer hiç dolu hücre yoksa 0 dön
        if (lastNonEmptyRowIndex == -1) {
            return 0;
        }

        // Başlıktan sonraki satır sayısı = son dolu satır indexi (çünkü başlık 0. satır)
        return lastNonEmptyRowIndex;
    }

}

