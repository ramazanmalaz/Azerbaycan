//package com.sites.pages;
//
//import io.cucumber.plugin.event.Node;
//import org.apache.poi.ss.usermodel.*;
//import java.io.FileInputStream;
//import java.io.FileOutputStream;
//import java.util.*;
//
//import com.sites.step_def.AzerbaycanStepDefs;
//import com.sites.utilities.BrowserUtilities;
//import org.junit.Assert;
//import org.openqa.selenium.ElementNotInteractableException;
//import org.openqa.selenium.WebElement;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import java.io.*;
//import java.util.concurrent.TimeUnit;
//
//public class ExelUtils {
//
//
//
//    BasePage basePage=new BasePage();
//    public Workbook workBook;
//    public Sheet workSheet;
//    public String path;
//
//    static int satirsayac=0;
//
//    public ExelUtils(String path, String sheetName) {
//        this.path = path;
//
//        //# Excel dosyasını okuma
//
//        try {
//            // Opening the Excel file
//            FileInputStream fileInputStream = new FileInputStream(path);
//
//            File file = new File (path);
//
//            workBook = WorkbookFactory.create(fileInputStream);
//            //getting the worksheet
//            workSheet = workBook.getSheet(sheetName);
//            //asserting if sheet has data or not
//            Assert.assertNotNull( "Worksheet: \"" + sheetName + "\" was not found\n", workSheet);
//            //-->workSheet dolu ise gecek, değilse mesajı verecek
//
//        } catch (Exception e) {
//            throw
//                    new RuntimeException(e);
//        }
//    }
//
//
//    //    Excel deki verileri List olarak almamizi saglar
//    //    Exceldeki verileri Test sinifinda kullanmak icin bu metotu kullanacaz
//    public List<Map<String, String>> getDataList() {
//        // getting all columns
//        List<String> columns = getColumnsNames();
//        // method will return this
//        List<Map<String, String>> data = new ArrayList<>();
//        for (int i = 1; i < rowCount(); i++) {
//            // get each row
//            Row row = workSheet.getRow(i);
//            // creating map of the row using the column and value
//            // key=column, value=cell
//            Map<String, String> rowMap = new HashMap<String, String>();
//            for (Cell cell :row) {
//                int columnIndex = cell.getColumnIndex();
//                rowMap.put(columns.get(columnIndex), cell.toString());
//            }
//            data.add(rowMap);
//        }
//        return data;
//    }
//    //===============exceldeki toplan sutun sayisini return eder=================
//    public int columnCount() {
//        //getting how many numbers in row 1
//        return workSheet.getRow(0).getLastCellNum();
//    }
//    //===============exceldeki satir sayisini return eder====================
//    public int rowCount() {
//        return workSheet.getLastRowNum() + 1; }//adding 1 to get the actual count
//
//
//    //==============Satir ve sutun sayilari girildiginde, o hucredeki veriyi return eder==========
//    public String getCellData(int rowNum, int colNum) {
//        Cell cell;
//        try {
//            cell = workSheet.getRow(rowNum).getCell(colNum);
//            String cellData = cell.toString();
//
//            //cell.getStringCellValue()
//            return cellData;
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//    //============Exceldeki datalari 2 boyutlu array seklinde alir===
//    public String[][] getDataArray() {
//        String[][] data = new String[rowCount()][columnCount()];
//        for (int i = 0; i < rowCount(); i++) {
//            for (int j = 0; j < columnCount(); j++) {
//                String value = getCellData(i, j);
//                data[i][j] = value;
//            }
//        }
//        return data;
//    }
//    //==============Sutun isimlerini verir==================//
//    public List<String> getColumnsNames() {
//        List<String> columns = new ArrayList<>();
//        for (Cell cell : workSheet.getRow(0)) {
//            columns.add(cell.toString());
//        }
//        return columns;
//    }
//    //=========Deger, Satir, Sutun girindiginde, O satur ve sutuna girilen veriyi ekler===============//
//    public void setCellData(String value, int rowNum, int colNum) {
//        Cell cell;
//        Row row;
//        try {
////            row=workSheet.createRow(rowNum);  deneme
//            row = workSheet.getRow(rowNum);
//            cell = row.getCell(colNum);
//            if (cell == null) {//if there is no value, create a cell.
//                cell = row.createCell(colNum);
//                cell.setCellValue(value);
//            } else {
//                cell.setCellValue(value);
//            }
//            FileOutputStream fileOutputStream = new FileOutputStream(path);
//            workBook.write(fileOutputStream);
//            fileOutputStream.close();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//    //    Bu metot ustdeki metotla birlikde calisir. Overload eder. Parametreleri farklidir
//    public void setCellData(String value, String columnName, int row) {
//        int column = getColumnsNames().indexOf(columnName);
//        setCellData(value, row, column);
//    }
//    //    Exceldeki datalari basliksiz olarak 2 boyurlu array seklinde return eder
//    public String[][] getDataArrayWithoutFirstRow() {
//        String[][] data = new String[rowCount()-1][columnCount()];
//        for (int i = 1; i < rowCount(); i++) {
//            for (int j = 0; j < columnCount(); j++) {
//                String value = getCellData(i, j);
//                data[i-1][j] = value;
//            }
//        }
//        return data;
//    }
//
//
//    //belirtilen satırdaki kullanılan sütün sayısını verir
//    public int columnCount(int rowNumber) {
//        // Belirtilen satırdaki sütun sayısını döndürün
//        return workSheet.getRow(rowNumber - 1).getLastCellNum();
//    }
//
//
//    public Cell getCell(Row row, int cellNum) {
//        return row.getCell(cellNum, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//    }
//
//    public Cell createCell(Row row, int cellNum) {
//        return row.createCell(cellNum);
//    }
//
//    private void setCellData(String data, Cell cell) {
//        cell.setCellValue(data);
//    }
//
//
//    public void doCommandCell(int rowNumber, String commandCell) throws IOException {
//        commandCell=commandCell.toLowerCase();
//        switch (commandCell) {
//            case "upload":
//                System.out.println(rowNumber+". satir upload komutunu run ediyor");
//                /*
//                try{
//                1 s3 key verilen data download et
//                2 paket hazırlaya git
//                2 paket hazırlaya 'da oldugunu check et'
//                3 taslak upload
//                4 alert checked
//                5 qaralamalar sayfasına git
//                6 qaralamalar sayfasında oldugunu checked et
//                7 voen qaralamalar sayfasında oldugunu checked et
//                7 serila number al
//                8 serila number ve succes yazdır
//                }
//                catch
//                1 ekran goruntusunu al
//                2 failde yazdır
//                3 ekran goruntusunu s3key exel'e yazdır
//                break;
//                 */
//                try {
//                    String data=getCellData(rowNumber,1);
//                    String voenNumber=data.split("\\.")[0];
//                    //dowload
//                    String pathNew = basePage.downloadFile(data);
//
//                    //paket Hazırla Sayfasına git
//                    azerbaycanStepDefs.paketHazirlaMenu();
//
//                    //paket Hazırla Sayfasında Oldugunu cHECKED eT
//                    azerbaycanStepDefs.paketHazirlaMenuCheck();
//
//                    //taslak upload
//                    taslakYukle(pathNew);
//
//                    //uploaded check
//                    checkLoadedTaslak();
//
//                    //qaralamalar Menu ac
//                    azerbaycanStepDefs.QaralamalarMenu();
//
//                    //qaralamalar Menu acıldıgını checked et
//                    azerbaycanStepDefs.QaralamalarMenuCheck();
//
//                    //
//                   String serial= azerbaycanStepDefs.clickOnTheRowInTheTableWithTheData
//                           (eTaxesPage.qaralamalarQeydList, voenNumber, eTaxesPage.qaralamalarSeriyaNo).getText();
//
//                    int index=checkTheVoenNumberOnQaralamalar(voenNumber);
////                    System.out.println(index);
//
//                    setCellData("SUCCESS",rowNumber ,2);
//                    setCellData(serial,rowNumber,4);
//                }catch (AssertionError  | Exception ae) {
//                    ae.printStackTrace();
//                    String hatas3key = azerbaycanStepDefs.takeScreenShotAndUpload();
//                    setCellData("ERROR", rowNumber, 2);
//                    setCellData(hatas3key, rowNumber, 3);
//                }
//
//                break;
//            case "draftcancel":
//                System.out.println(rowNumber+". satir draftcancel komutunu run ediyor");
//                   /*
//                try{
//                1 exelden voen no al
//                2 qaralamalar sayfasına git
//                3 qaralamalar sayfasında oldugunu checked et
//                4 Aratir baolumne tıkla
//                5 Seria yaz
//                6 Number yaz
//                7 Axtar'a bas
//                5 Serial qaralamalar sayfasında sec
//                6 Serial qaralamalar sayfasında işlem sec
//                7 Serial qaralamalar sayfasında sil
//                8
//                }
//                catch
//                1 ekran goruntusunu al
//                2 failde yazdır
//                3 ekran goruntusunu s3key exel'e yazdır
//                break;
//                 */
//
//                try {
//                    String param2 = getCellData(rowNumber, 1).trim();
//                    param2=param2.trim();
//                    String seria=param2.split(" ")[0];
//                    String numra=param2.split(" ")[1].trim();
//                    numra=numra.trim();
//
//                    System.out.println("draftcancel numara : "+numra);
//
//                    //qaralamalar Menu ac
//                    azerbaycanStepDefs.QaralamalarMenu();
//
//                    //qaralamalar Menu acıldıgını checked et
//                    azerbaycanStepDefs.QaralamalarMenuCheck();
//
//                    TimeUnit.SECONDS.sleep(1);
//
//                    BrowserUtilities.explicitlyWaitVisibleHomepage(eTaxesPage.qaralamalarArastir);
//                    BrowserUtilities.staticWait(1);
//                    eTaxesPage.qaralamalarArastir.click();
//
//                    try {
//                        eTaxesPage.searchNumarasi.isDisplayed();
//                    }catch (ElementNotInteractableException | NoSuchElementException e ){
//
//                        BrowserUtilities.refresh();
//                        BrowserUtilities.staticWait(1);
//                        eTaxesPage.qaralamalarArastir.click();
//                    }
//
//                    eTaxesPage.searchNumarasi.sendKeys(numra);
//
//                    TimeUnit.SECONDS.sleep(1);
//                    eTaxesPage.qaralamalarSearchArastirBaslat.click();
//
//                    BrowserUtilities.explicitlyWaitVisible(eTaxesPage.gelenlerTableHead);
//
//                    TimeUnit.SECONDS.sleep(1);
//
//                    BrowserUtilities.staticWait(1);
////                  cıkan click
//
////                  qaralamalar dropdown ameliyat sec
//                    satirsayac= azerbaycanStepDefs.findElementRowInTable(eTaxesPage.serialList, param2);
//                    TimeUnit.SECONDS.sleep(2);
//
//                    Thread.sleep(2000);
//
//                    System.out.println("Listede elemanı "+satirsayac+" de buldu");
//
//                    System.out.println(eTaxesPage.qaralamalarAmeliyatiSelect.get(satirsayac));
//                    Thread.sleep(2000);
////                    basePage.clickButtonWithJS(eTaxesPage.qaralamalarAmeliyatiSelect.get(satirsayac));
//                    eTaxesPage.qaralamalarAmeliyatiSelect.get(satirsayac).click();
//
//                    BrowserUtilities.explicitlyWaitVisibleHomepage(eTaxesPage.qaralamalarAlertsilmeButton);
//                    eTaxesPage.qaralamalarAlertsilmeButton.click();
//                    Thread.sleep(2000);
//                    BrowserUtilities.explicitlyWaitVisible60sn(eTaxesPage.qaralamalarSilmeFrame);
////                  cıkan click
//                    BrowserUtilities.switchIframe(eTaxesPage.qaralamalarSilmeFrame);
//                    Thread.sleep(2000);
//
//                    BrowserUtilities.explicitlyWaitVisibleHomepage(eTaxesPage.qaralamalarSilmeOnay);
//                    eTaxesPage.qaralamalarSilmeOnay.click();
//
//                    Thread.sleep(2000);
//                    BrowserUtilities.explicitlyWaitVisibleHomepage(eTaxesPage.malumatButton);
//                    eTaxesPage.malumatButton.click();
//                    Thread.sleep(2000);
//                    BrowserUtilities.staticWait(1);
//
//                    // listede silinen degerin olamdıgını check et
// //                   azerbaycanStepDefs.checkThereIsNotThisDataInWebTable(eTaxesPage.qaralamalarQeydList, data2Voen);
//
//                    setCellData("SUCCESS",rowNumber ,2);
//
//                }catch (AssertionError | Exception ae) {
//                    System.out.println("Sistemde bu taslak bulunamadı");
//                    ae.printStackTrace();
//                    String hatas3key=azerbaycanStepDefs.takeScreenShotAndUpload();
//                    setCellData(hatas3key,rowNumber,3);
//                    setCellData("ERROR",rowNumber ,2);
//                    BrowserUtilities.refresh();
//
//                }
//
//                break;
//            case "sendcancel":
//                System.out.println(rowNumber+". satir sentcancel komutunu run ediyor");
//                /*
//                 try{
//                1 exelden voen no al
//                2 qaralamalar sayfasına git
//                3 qaralamalar sayfasında oldugunu checked et
//                4 voen qaralamalar sayfasında oldugunu checked et
//                5 voen qaralamalar sayfasında sec
//                6 voen qaralamalar sayfasında işlem sec
//                7 voen qaralamalar sayfasında sil
//                8
//                }
//                catch
//                1 ekran goruntusunu al
//                2 failde yazdır
//                3 ekran goruntusunu s3key exel'e yazdır
//                break;
//                 */
//                try {
//
//                    String param2 = getCellData(rowNumber, 1).trim();
//                    param2=param2.trim();
//                    System.out.println("sentcancel serial: "+param2);
//                    String seria=param2.split(" ")[0];
//                    String numra=param2.split(" ")[1].trim();
//                    numra=numra.trim();
//
//                    //qaralamalar Menu ac
//                    azerbaycanStepDefs.GonderdiklerimMenu();
//
//                    //qaralamalar Menu acıldıgını checked et
//                    azerbaycanStepDefs.GonderdiklerimMenuCheck();
//
//                    TimeUnit.SECONDS.sleep(1);
//
//                    BrowserUtilities.explicitlyWaitVisibleHomepage(eTaxesPage.qaralamalarArastir);
//                    BrowserUtilities.staticWait(1);
//                    eTaxesPage.qaralamalarArastir.click();
//
////                    eTaxesPage.searchSeraiasi.sendKeys(seria);
//                    try {
//                        eTaxesPage.searchNumarasi.isDisplayed();
//                    }catch (ElementNotInteractableException | NoSuchElementException e ){
//
//                        BrowserUtilities.refresh();
//                        BrowserUtilities.staticWait(1);
//                        basePage.clickButtonWithJS(eTaxesPage.qaralamalarArastir);
//                        eTaxesPage.qaralamalarArastir.click();
//                    }
//
//
//
////                    eTaxesPage.searchSeraiasi.sendKeys(seria);
//
//                    eTaxesPage.searchNumarasi.sendKeys(numra);
//
//                    eTaxesPage.qaralamalarSearchArastirBaslat.click();
//
//
//
////                     checked et
//                   BrowserUtilities.staticWait(1);
//
//                   BrowserUtilities.explicitlyWaitVisible(eTaxesPage.gelenlerTableHead);
//
//                   satirsayac=azerbaycanStepDefs.findElementRowInTable(eTaxesPage.serialList, param2);
//
//                    System.out.println(satirsayac);
//
//                    System.out.println(eTaxesPage.qaralamalarAmeliyatiSelect.get(satirsayac));
////                    basePage.clickButtonWithJS(eTaxesPage.qaralamalarAmeliyatiSelect.get(satirsayac));
//                    eTaxesPage.qaralamalarAmeliyatiSelect.get(satirsayac).click();
//
//                    BrowserUtilities.explicitlyWaitVisibleHomepage(eTaxesPage.lagvEt);
//                    eTaxesPage.lagvEt.click();
//
//                    BrowserUtilities.staticWait(1);
////                  cıkan click
//
//                    BrowserUtilities.explicitlyWaitVisibleHomepage(eTaxesPage.qaralamalarSilmeFrame);
//                    BrowserUtilities.switchIframe(eTaxesPage.qaralamalarSilmeFrame);
//                    BrowserUtilities.explicitlyWaitVisibleHomepage(eTaxesPage.lagvEtSonOnay);
//                    BrowserUtilities.staticWait(1);
//
//                    basePage.selectDropDown(eTaxesPage.lagvEtSebepDropDown, "Digər");
//                    BrowserUtilities.staticWait(2);
//                    TimeUnit.SECONDS.sleep(1);
//                    eTaxesPage.lagvEtTextAciklama.sendKeys("SAP");
//
////                    eTaxesPage.qaralamalarSilmeOnay.click();
//                    BrowserUtilities.staticWait(2);
//                    Assert.assertTrue(eTaxesPage.lagvEtSonOnay.isDisplayed());
//
//                    BrowserUtilities.staticWait(1);
//                    BrowserUtilities.refresh();
//
//                    azerbaycanStepDefs.checkThereIsNotThisDataInWebTable(eTaxesPage.qaralamalarQeydList, param2);
//
//                    setCellData("SUCCESS",rowNumber ,2);
//
//                }catch (AssertionError  | Exception ae) {
//                    ae.printStackTrace();
//                    String hatas3key=azerbaycanStepDefs.takeScreenShotAndUpload();
//                    setCellData(hatas3key,rowNumber,3);
//                    setCellData("ERROR",rowNumber ,2);
//
//                }
//
//                break;
//
//            case "signandsend":
//                System.out.println(rowNumber+". satir signandsend komutunu run ediyor");
///*
//                try{
//                1 s3 key verilen data download et
//                2 paket hazırlaya git
//                2 paket hazırlaya 'da oldugunu check et'
//                3 taslak upload
//                4 alert checked
//                5 qaralamalar sayfasına git
//                6 qaralamalar sayfasında oldugunu checked et
//                7 voen qaralamalar sayfasında oldugunu checked et
//                7 serila number al
//                8 secime tıkla
//                9 AmeliyatiSelect tıkla
//                10 imzala ve gonder
//
//                }
//                catch
//                1 ekran goruntusunu al
//                2 failde yazdır
//                3 ekran goruntusunu s3key exel'e yazdır
//                break;
//                 */
//
//
//                try {
//
//                    /*
//                    String data=getCellData(rowNumber,1);
//                    String s3key=data.split("-")[0];
//                    String zipliVoenNumber=data.split("-")[1];
//                    String voenNumber=data.split("-")[0];
//                    System.out.println(s3key);
//                     */
//                    String newdata4=getCellData(rowNumber,1);
//
//                    String quenNumber4=newdata4.split("\\.")[0];
//                    System.out.println(rowNumber + "satır sing and send:"+newdata4);
//                    //dowload
//                    String pathNew=basePage.downloadFile(newdata4);
//
//                    //paket Hazırla Sayfasına git
//                    azerbaycanStepDefs.paketHazirlaMenu();
//
//                    //paket Hazırla Sayfasında Oldugunu cHECKED eT
//                    azerbaycanStepDefs.paketHazirlaMenuCheck();
//
//                    //taslak upload
//                    taslakYukle(pathNew);
//
//                    BrowserUtilities.staticWait(1);
//
//                    //uploaded check
//                    checkLoadedTaslak();
//                    //qaralamalar Menu ac
//                    azerbaycanStepDefs.QaralamalarMenu();
//
//                    //qaralamalar Menu acıldıgını checked et
//                    azerbaycanStepDefs.QaralamalarMenuCheck();
//
//                    BrowserUtilities.refresh();
//
//                    BrowserUtilities.explicitlyWaitVisible(eTaxesPage.gelenlerTableHead);
//
//                    //qaralamalar list de voen checked et
////                    azerbaycanStepDefs.checkedDataInWebTable(eTaxesPage.qaralamalarVoenList,voenNumber4);
//
//                    // serila number al
//                    String serial2= azerbaycanStepDefs.clickOnTheRowInTheTableWithTheData
//                            (eTaxesPage.qaralamalarQeydList, quenNumber4, eTaxesPage.qaralamalarSeriyaNo).getText();
//
//                    setCellData(serial2,rowNumber,4);
//
//
//                   // dropdown'a AmeliyatiSelect
//                   satirsayac=azerbaycanStepDefs.findElementRowInTable(eTaxesPage.qaralamalarQeydList, quenNumber4);
//
//
////                    BrowserUtilities.scrollToElement(eTaxesPage.qaralamalarAmeliyatiSelect.get(satirsayac));
//
//                    eTaxesPage.qaralamalarAmeliyatiSelect.get(satirsayac).click();
//
//                    BrowserUtilities.explicitlyWaitClickable(eTaxesPage.qaralamalarImzalaVeGonderQaralamalar);
//
//                    eTaxesPage.qaralamalarImzalaVeGonderQaralamalar.click();
//
//                    BrowserUtilities.staticWait(1);
//
//
//
//
//                    BrowserUtilities.explicitlyWaitVisible(eTaxesPage.qaralamalarSilmeFrame);
//                    BrowserUtilities.switchIframe(eTaxesPage.qaralamalarSilmeFrame);
//                    BrowserUtilities.staticWait(1);
//
//                    BrowserUtilities.explicitlyWaitClickable(eTaxesPage.qaralamalarGonderAsanimza);
//
//                    Assert.assertTrue((eTaxesPage.qaralamalarGonderAsanimza.isDisplayed()));
////                   eTaxesPage.qaralamalarImzalaVeGonderQaralamalar.click();
//
//
//
//                    BrowserUtilities.refresh();
//
//                    setCellData("SUCCESS",rowNumber ,2);
//
//                }catch (AssertionError | Exception ae) {
//                    ae.printStackTrace();
//                    String hatas3key=azerbaycanStepDefs.takeScreenShotAndUpload();
//                    setCellData(hatas3key,rowNumber,3);
//                    setCellData("ERROR",rowNumber ,2);
//                }
//
//                break;
//
//            default:
//                System.out.println(rowNumber+". satir UNDEFINED_COMMAND komutunu run ediyor");
//                setCellData("UNDEFINED_COMMAND",rowNumber ,2);
//                break;
//        }
//    }
//
//
//    public void doCommandCell2(int rowNumber, String commandCell) throws IOException {
//        commandCell=commandCell.toLowerCase();
//        switch (commandCell) {
//            case "upload":
//                System.out.println(rowNumber+". satir upload komutunu run ediyor");
//                /*
//                try{
//                1 s3 key verilen data download et
//                2 paket hazırlaya git
//                2 paket hazırlaya 'da oldugunu check et'
//                3 taslak upload
//                4 alert checked
//                5 qaralamalar sayfasına git
//                6 qaralamalar sayfasında oldugunu checked et
//                7 voen qaralamalar sayfasında oldugunu checked et
//                7 serila number al
//                8 serila number ve succes yazdır
//                }
//                catch
//                1 ekran goruntusunu al
//                2 failde yazdır
//                3 ekran goruntusunu s3key exel'e yazdır
//                break;
//                 */
//                try {
//                    String data=getCellData(rowNumber,1);
//                    String voenNumber=data.split("\\.")[0];
//                    voenNumber=voenNumber.trim();
////                    String pathNew = basePage.downloadFile(data);
//                    String remoteFileName=data;
//                    String remoteDirectory = "/Test/FilesToUpload";
//                    String downloadFilePath= "src/test/resources/files/" ;
//                    AzerbaycanStepDefs.downloadFileFromFTP(downloadFilePath, remoteFileName, remoteDirectory);
//
//                    String directoryPath = System.getProperty("user.dir") + File.separator + "src" + File.separator + "test" + File.separator + "resources" + File.separator + "files" ;
////
//                    String pathNew=directoryPath+ File.separator +remoteFileName;
//                    //paket Hazırla Sayfasına git
//                    azerbaycanStepDefs.paketYukleStep1and2();
//                    Thread.sleep(3000);
//                    //paket Hazırla Sayfasında Oldugunu cHECKED eT
////                    System.out.println(pathNew);
////
////                    pathNew= azerbaycanStepDefs.getTamYol(pathNew);
//
//                    System.out.println(pathNew);
//
//                    eTaxesPage.paketYukle.sendKeys(pathNew);
//
//                    //taslak upload
//                    Thread.sleep(1000);
//                    eTaxesPage.paketYukleButtonu.click();
//
//                    Thread.sleep(3000);
//
//                    try {
//                        if (!eTaxesPage.yuklemeHata.isEmpty() && eTaxesPage.yuklemeHata.get(0).isDisplayed()) {
//                            eTaxesPage.yuklemeHata.get(0).click();
//                            Thread.sleep(1000);
//                            BrowserUtilities.explicitlyWaitVisible(eTaxesPage.yuklemeIptal);
//                            eTaxesPage.yuklemeIptal.click();
//                            System.err.println("------------------------Fatura format hatası mevcut-----------------------");
//                            throw new AssertionError();
//                        }
//                    }catch (NoSuchElementException e) {
//                        System.out.println("yüklemede hata mesajı gelmedi "+e.getMessage());
//                    }
//                    //uploaded check
//                    int satirNo=-1;
//                    for(int i=0; i<4; i++) {
//
//                        azerbaycanStepDefs.goQaralamalarList();
//                        Thread.sleep(2000);
//                        eTaxesPage.tablePageRefresh.click();
//                        Thread.sleep(2000);
//
//                        BrowserUtilities.explicitlyWaitVisible(eTaxesPage.tabloBody);
//
//                        satirNo = azerbaycanStepDefs.tabloSearchVeri(voenNumber);
//
//                        for(int k=0; k<4; k++) {
//                            if (satirNo == -1) {
//                                azerbaycanStepDefs.goQaralamalarList();
//                                Thread.sleep(4000);
//                                eTaxesPage.tablePageRefresh.click();
//                                Thread.sleep(4000);
//                                satirNo = azerbaycanStepDefs.tabloSearchVeri(voenNumber);
//                            }else {
//                                break;
//                            }
//                        }
//                    }
//                    if (satirNo ==-1) {
//                        eTaxesPage.tablePageRefresh.click();
//                        Thread.sleep(4000);
//                        try {
//                            BrowserUtilities.explicitlyWaitVisibleHomepage(eTaxesPage.tabloBody);
//                        }catch (Exception e){
//                            System.out.println("Tablo body bulunamadı");
//                        }
//                        satirNo = azerbaycanStepDefs.tabloSearchVeri(voenNumber);
//                    }
//                    if (satirNo ==-1) {
//                        throw new AssertionError("---------------TASLAK YUKLEME SONUCU TABLODA BULUNAMADI------------------");
//                    }
//
//
//                    String elementText = eTaxesPage.SerialNuSatir.get(satirNo).getText();
//
//                    // Adım 3: Local array listinizle karşılaştırma yapın.
//
//                    String arzuEdilenIfade=azerbaycanStepDefs.trimSerialNo(elementText);
//
//                    setCellData("SUCCESS",rowNumber ,2);
//                    setCellData(arzuEdilenIfade,rowNumber,4);
//                }catch (AssertionError | Exception  ae) {
//                    System.out.println(ae.getMessage());
////                    String hatas3key = azerbaycanStepDefs.takeScreenShotAndUpload();
//                    String hatas3key= azerbaycanStepDefs.takeScreenShotAndUploadToFTP();
//                    setCellData("ERROR", rowNumber, 2);
//                    setCellData(hatas3key, rowNumber, 3);
//                }
//
//                break;
//            case "draftcancel":
//                System.out.println(rowNumber+". satir draftcancel komutunu run ediyor");
//                   /*
//                try{
//                1 exelden serial al
//                2 qaralamalar sayfasına git
//                3 qaralamalar sayfasında filtrede arat method
//                5 Serial qaralamalar sayfasında sec
//                6 Serial qaralamalar sayfasında işlem sec
//                7 Serial qaralamalar sayfasında sil
//                8
//                }
//                catch
//                1 ekran goruntusunu al
//                2 failde yazdır
//                3 ekran goruntusunu s3key exel'e yazdır
//                break;
//                 */
//
//                try {
//                    String seialNu = getCellData(rowNumber, 1).trim();
//                    seialNu=seialNu.trim();
//                    System.out.println("draftcancel numara : "+seialNu);
//
//                    //qaralamalar Menu ac
//                    //uploaded check
//                    int satirNo=-1;
//                    for(int i=0; i<4; i++) {
//                        azerbaycanStepDefs.goQaralamalarList();
//                        try {
//                            Thread.sleep(500);
//                            eTaxesPage.filtreCloseList.get(0).click();
//                        }catch (Exception d){
//                            System.out.println("Filtre close butonu bulunamadı");
//                        }
//
//                        azerbaycanStepDefs.serailNuFiltre(seialNu);
//                        Thread.sleep(1000);
//                        try{
//                            BrowserUtilities.explicitlyWaitVisible60sn(eTaxesPage.tabloBody);
//                        }catch (Exception e){
//                            System.out.println("Tablo body bulunamadı");
//                        }
//                        AzerbaycanStepDefs.DropDown100();
//                        satirNo = azerbaycanStepDefs.tabloSearchVeri(seialNu);
//                        if(satirNo!=-1){
//                            System.out.println("Gönderilenlerde "+satirNo+" satırında "+seialNu +" bulundu");
//                            break;
//                        }
//                    }
//                    if (satirNo == -1) {
//                        throw new Exception("---------------TASLAK SİLME LİSTEDE BULUNAMADI------------------");
//                    }
//                    BrowserUtilities.explicitlyWaitVisible(eTaxesPage.DeleteButtonInRow(satirNo));
//                    System.out.println("---------------------------------------------------------------------------------");
//                    System.out.println("DeleteButtonInRow" +(satirNo)+ " satir tiklanabilir mi:" +BrowserUtilities.isElementClickable(eTaxesPage.DeleteButtonInRow(satirNo)));
//                    eTaxesPage.DeleteButtonInRow(satirNo).click();
//                    BrowserUtilities.explicitlyWaitVisible(eTaxesPage.taslakIptalAlertOnaylama);
//                    Thread.sleep(2000);
//                    eTaxesPage.taslakIptalAlertOnaylama.click();
//                    Thread.sleep(2000);
//                    System.out.println("---------------------------------------------------------------------------------");
//                    System.out.println("selectIptalSebep tıklanabilir mi : "+BrowserUtilities.isElementClickable(eTaxesPage.selectIptalSebep));
//                    eTaxesPage.selectIptalSebep.click();
//                    Thread.sleep(2000);
//                    System.out.println("---------------------------------------------------------------------------------");
//                    System.out.println("selectIptalSebepDiger tıklanabilir mi : "+BrowserUtilities.isElementClickable(eTaxesPage.selectIptalSebepDiger));
//                    eTaxesPage.selectTeknikiHata.click();
//                    System.out.println("---------------------------------------------------------------------------------");
//                    eTaxesPage.selectIptalSebepAciklama.sendKeys("Diger");
//                    Thread.sleep(2000);
//                    System.out.println("---------------------------------------------------------------------------------");
//                    System.out.println("select Iptal Sebep Gonder Button tıklanibilir mi : "+BrowserUtilities.isElementClickable(eTaxesPage.iptalGonderButton));
//                    eTaxesPage.iptalGonderButton.click();
//                    System.out.println("---------------------------------------------------------------------------------");
//                    try{
//                        Thread.sleep(1000);
//                        if (eTaxesPage.iptalIslemBasarili.isDisplayed()) {
//                            System.out.println("İptal işlemi başarılı mesaji göründü");
//                            setCellData("SUCCESS",rowNumber ,2);
//                            break;
//                        }
//                    }catch (Exception x){
//                        System.out.println("İptal işlemi başarılı mesaji görünmedi");
//                    }
//                    Thread.sleep(1000);
//                    azerbaycanStepDefs.goQaralamalarList();
//                    try {
//                        Thread.sleep(2000);
//                        eTaxesPage.filtreCloseList.get(0).click();
//                    }catch (Exception d){
//                        System.out.println("Filtre close butonu bulunamadı");
//                    }
//                    Thread.sleep(3);
//                    azerbaycanStepDefs.serailNuFiltre(seialNu);
//                    Thread.sleep(1000);
//                    BrowserUtilities.explicitlyWaitVisible60sn(eTaxesPage.tabloBody);
////                    boolean silmeChecked=azerbaycanStepDefs.checkingThatInvoiceHasBeenDeleted(seialNu, "qaralama");
//
//                    satirNo = azerbaycanStepDefs.tabloSearchVeri(seialNu);
//                    System.out.println("tablo satir no"+satirNo);
//                    if(satirNo >=0){
//                        String hataskey3 = azerbaycanStepDefs.takeScreenShotAndUploadToFTP();
//                        setCellData(hataskey3,rowNumber,3);
//                        throw new Exception("---------------TASLAK SİLME BAŞARILI OLMADI------------------");
//                    }else {
//                        System.out.println("Taslak silme başarılı");
//                        setCellData("SUCCESS",rowNumber ,2);
//                        break;
//                    }
//                }catch (AssertionError | Exception ae) {
//                    System.err.println("Sistemde bu taslak bulunamadı ya da işlem sırasında hata oluştu");
//                    String hatas3key=azerbaycanStepDefs.takeScreenShotAndUploadToFTP();
//                    setCellData(hatas3key, rowNumber, 3);
//                    setCellData("ERROR",rowNumber ,2);
//                    BrowserUtilities.refresh();
//                }
//                break;
//            case "sendcancel":
//                System.out.println(rowNumber+". satir sentcancel komutunu run ediyor");
//                /*
//                 try{
//                1 exelden voen no al
//                2 qaralamalar sayfasına git
//                3 qaralamalar sayfasında oldugunu checked et
//                4 voen qaralamalar sayfasında oldugunu checked et
//                5 voen qaralamalar sayfasında sec
//                6 voen qaralamalar sayfasında işlem sec
//                7 voen qaralamalar sayfasında sil
//                8
//                }
//                catch
//                1 ekran goruntusunu al
//                2 failde yazdır
//                3 ekran goruntusunu s3key exel'e yazdır
//                break;
//                 */
//                try {
//                    String param2 = getCellData(rowNumber, 1).trim();
//                    String SerialNumber=param2.trim();
//                    System.out.println("sentcancel serial: "+SerialNumber);
//                    int satirNo=-1;
//                    for(int i=0; i<4; i++) {
//                        try {
//                            azerbaycanStepDefs.goGonderilenlerList();
//                            BrowserUtilities.explicitlyWaitClickable(eTaxesPage.selectTarihYil);//----
//                            eTaxesPage.selectTarihYil.click();  //----
//                            BrowserUtilities.explicitlyWaitClickable(eTaxesPage.selectTarihYil2024);//----
//                            eTaxesPage.selectTarihYil2024.click();//----
//                            azerbaycanStepDefs.serailNuFiltre(SerialNumber);
//                            Thread.sleep(1000);
////                        BrowserUtilities.explicitlyWaitVisible60sn(eTaxesPage.tabloBody);
//                            satirNo = azerbaycanStepDefs.tabloSearchVeri(SerialNumber);
//                        }catch (Exception e){
//                            System.out.println("Gönderilenler listesinde "+SerialNumber+" bulunamadı");
//                        }
//                        if(satirNo!=-1){
//                            System.out.println("Gönderilenlerde "+satirNo+" satırında "+SerialNumber +" bulundu");
//                            break;
//                        }
//                    }
//////            --------------------------------------------------------------
////                    try {
////                        if (eTaxesPage.selectTarihYil.isDisplayed()) {
////                            BrowserUtilities.explicitlyWaitVisible(eTaxesPage.selectTarihYil);
////                            eTaxesPage.selectTarihYil.click();
////
////                            BrowserUtilities.explicitlyWaitVisible60sn(eTaxesPage.selectTarihYil2023);
////                            eTaxesPage.selectTarihYil2023.click();
////                        }
////                    }catch (NoSuchElementException e){
////                        System.err.println("----------------------Select tarih yıl  bulunamadı----------------------");
////                        System.err.println(e.getMessage());
////                    }
////            --------------------------------------------------------------
//                    if (satirNo == -1) {
//                        throw new Exception("---------------Giden Fatura SİLME LİSTEDE BULUNAMADI------------------");
//                    }
//                    BrowserUtilities.explicitlyWaitVisible(eTaxesPage.AmeliyatSelctButtonInRow(satirNo));
//                    eTaxesPage.DeleteButtonInRow(satirNo).click();
//                    BrowserUtilities.explicitlyWaitVisible(eTaxesPage.GonderilenIstekIptal);
//                    System.out.println("--------------------------------------------------------------------");
//                    System.out.println(eTaxesPage.GonderilenIstekIptal.getText());
//                    System.out.println("GonderilenIstekIptal isElementClickable"+BrowserUtilities.isElementClickable(eTaxesPage.GonderilenIstekIptal));
//                    System.out.println("--------------------------------------------------------------------");
//                    System.out.println(eTaxesPage.GonderilenIptal163Madde.getText());
//                    System.out.println(BrowserUtilities.isElementClickable(eTaxesPage.GonderilenIptal163Madde));
//                    System.out.println("--------------------------------------------------------------------");
//                    BrowserUtilities.refresh();
//                    Thread.sleep(1000);
//                    azerbaycanStepDefs.goGonderilenlerList();
//                    Thread.sleep(1000);
//                    azerbaycanStepDefs.serailNuFiltre(SerialNumber);
//                    Thread.sleep(1000);
//                    BrowserUtilities.explicitlyWaitVisible60sn(eTaxesPage.tabloBody);
////                    boolean silmeChecked=azerbaycanStepDefs.checkingThatInvoiceHasBeenDeleted(SerialNumber, "Gonderilen");
////                    if(!silmeChecked){
////                        throw new AssertionError("---------------TASLAK SİLME BAŞARILI OLMADI------------------");
////                    }//
//
//                    satirNo = azerbaycanStepDefs.tabloSearchVeri(SerialNumber);
//                    System.out.println("tablo satir no"+satirNo);
//                    if(satirNo >=0){
//                        String hataskey3 = azerbaycanStepDefs.takeScreenShotAndUploadToFTP();
//                        setCellData(hataskey3,rowNumber,3);
//                        throw new Exception("---------------GONDERİLEN SİLME BAŞARILI OLMADI------------------");
//                    }else {
//                        System.out.println("GONDERİLEN silme başarılı");
//                        setCellData("SUCCESS",rowNumber ,2);
//                        break;
//                    }
//                }catch (AssertionError  | Exception ae) {
//                    ae.printStackTrace();
//                    String hatas3key=azerbaycanStepDefs.takeScreenShotAndUploadToFTP();
//                    setCellData(hatas3key,rowNumber,3);
//                    setCellData("ERROR",rowNumber ,2);
//                }
//                break;
//            case "signandsend":
//                System.out.println(rowNumber+". satir signandsend komutunu run ediyor");/*
//                try{
//                1 s3 key verilen data download et
//                2 paket hazırlaya git
//                2 paket hazırlaya 'da oldugunu check et'
//                3 taslak upload
//                4 alert checked
//                5 qaralamalar sayfasına git
//                6 qaralamalar sayfasında oldugunu checked et
//                7 voen qaralamalar sayfasında oldugunu checked et
//                7 serila number al
//                8 secime tıkla
//                9 AmeliyatiSelect tıkla
//                10 imzala ve gonder
//
//                }
//                catch
//                1 ekran goruntusunu al
//                2 failde yazdır
//                3 ekran goruntusunu s3key exel'e yazdır
//                break;
//                 */
//                try {
//                    /*
//                    String data=getCellData(rowNumber,1);
//                    String s3key=data.split("-")[0];
//                    String zipliVoenNumber=data.split("-")[1];
//                    String voenNumber=data.split("-")[0];
//                    System.out.println(s3key);
//                     */
//                    String newdata4=getCellData(rowNumber,1);
//
//                    String quenNumber4=newdata4.split("\\.")[0];
//                    quenNumber4=quenNumber4.trim();
//                    System.out.println(rowNumber + "satır sing and send:"+quenNumber4);
//                    //dowload
////                    String pathNew=basePage.downloadFile(newdata4);
//                    String remoteFileName=newdata4;
//                    String remoteDirectory = "/Test/FilesToUpload";
//                    String downloadFilePath= "src/test/resources/files" ;
//                    AzerbaycanStepDefs.downloadFileFromFTP(downloadFilePath, remoteFileName, remoteDirectory);
//
//                    String directoryPath = System.getProperty("user.dir") + File.separator + "src" + File.separator + "test" + File.separator + "resources" + File.separator + "files" ;
////
//                    String pathNew=directoryPath+ File.separator +remoteFileName;
////                    //paket Hazırla Sayfasına git
////                    String pathNew=downloadFilePath+"/"+remoteFileName;
//                    azerbaycanStepDefs.paketYukleStep1and2();
//                    //paket Hazırla Sayfasında Oldugunu cHECKED eT
//                    eTaxesPage.paketYukle.sendKeys(pathNew);
//                    //taslak upload
//                    Thread.sleep(1000);
//                    eTaxesPage.paketYukleButtonu.click();
//                    Thread.sleep(3000);
//                    try {
//                        if (!eTaxesPage.yuklemeHata.isEmpty() && eTaxesPage.yuklemeHata.get(0).isDisplayed()) {
//                            eTaxesPage.yuklemeHata.get(0).click();
//                            Thread.sleep(1000);
//                            BrowserUtilities.explicitlyWaitVisible(eTaxesPage.yuklemeIptal);
//                            eTaxesPage.yuklemeIptal.click();
//
//                            System.err.println("------------------------Fatura format hatası mevcut-----------------------");
//                            throw new AssertionError();
//                        }
//                    }catch (NoSuchElementException e) {
//                        System.out.println("yüklemede hata mesajı gelmedi "+e.getMessage());
//                    }
//                    //uploaded check
//                    int satirNo=-1;
//                    for(int i=0; i<4; i++) {
//
//                        azerbaycanStepDefs.goQaralamalarList();
//
//                        Thread.sleep(3000);
//
//                        BrowserUtilities.explicitlyWaitVisible(eTaxesPage.tabloBody);
//
//                        satirNo = azerbaycanStepDefs.tabloSearchVeri(quenNumber4);
//
//                        for(int k=0; k<3; k++) {
//                            if (satirNo == -1) {
//                                azerbaycanStepDefs.goQaralamalarList();
//                                Thread.sleep(3000);
//
//                                satirNo = azerbaycanStepDefs.tabloSearchVeri(quenNumber4);
//                            }else {
//                                break;
//                            }
//                        }
//                    }
//                    if (satirNo == -1) {
//                        throw new AssertionError("---------------TASLAK YUKLEME SONUCU TABLODA BULUNAMADI------------------");
//                    }
//                    /*
//
//                        BrowserUtilities.explicitlyWaitVisible(eTaxesPage.tabloBody);
//
//                        satirNo = azerbaycanStepDefs.tabloSearchVeri(voenNumber);
//
//                        for(int k=0; k<3; k++) {
//                            if (satirNo == -1) {
//                                azerbaycanStepDefs.goQaralamalarList();
//                                Thread.sleep(3000);
//
//                                satirNo = azerbaycanStepDefs.tabloSearchVeri(voenNumber);
//                            }else {
//                                break;
//                            }
//
//                        }
//                     */
//                    String elementText = eTaxesPage.SerialNuSatir.get(satirNo).getText();
//                    String arzuEdilenIfade=azerbaycanStepDefs.trimSerialNo(elementText);
//                    System.out.println("-------------------------------------------------------------------------");
//                    System.out.println("-------------------------------------------------------------------------");
//                    System.out.println(eTaxesPage.ImzaGonderButtonInRow(satirNo).getText());
//                    System.out.println(BrowserUtilities.isElementClickable(eTaxesPage.ImzaGonderButtonInRow(satirNo)));
//                    System.out.println("-------------------------------------------------------------------------");
//                    System.out.println("-------------------------------------------------------------------------");
//
//                    setCellData("SUCCESS",rowNumber ,2);
//
//                    setCellData(arzuEdilenIfade,rowNumber,4);
//                }catch (AssertionError | Exception ae) {
//                    ae.printStackTrace();
//                    String hatas3key=azerbaycanStepDefs.takeScreenShotAndUploadToFTP();
//                    setCellData(hatas3key,rowNumber,3);
//                    setCellData("ERROR",rowNumber ,2);
//                }
//                break;
//            default:
//                System.out.println(rowNumber+". satir UNDEFINED_COMMAND komutunu run ediyor");
//                setCellData("UNDEFINED_COMMAND",rowNumber ,2);
//                break;
//        }
//    }
//    ETaxesPage eTaxesPage=new ETaxesPage();
//    public void taslakYukle(String dataPath) throws InterruptedException {
//        BrowserUtilities.staticWait(1);
//            TimeUnit.SECONDS.sleep(1);
//        BrowserUtilities.fluentWait(eTaxesPage.yukleBtn);
//            eTaxesPage.uploadFileBtn.sendKeys(dataPath);
//        System.out.println("taslak gonderildi");
//        BrowserUtilities.explicitlyWaitClickable(eTaxesPage.yukleBtn);
//        BrowserUtilities.staticWait(3);
//        eTaxesPage.yukleBtn.click();
//
//    }
//
//    public void checkLoadedTaslak()  {
//        BrowserUtilities.staticWait(10);
//            BrowserUtilities.explicitlyWaitVisible60sn(eTaxesPage.yuklemeSuccesAlert);
//            System.out.println("taslak yüklendi");
//    }
//    public int  checkTheVoenNumberOnQaralamalar(String arama){
//            int i=0;
//        for (WebElement w: eTaxesPage.qaralamalarQeydList){
//            if((w.getText()).equals(arama)){
//                break;
//            }
//            i++;
//        }
//        return i;
//    }
//    public int numberOfRowsInColumn(int index){
//        int totalColumns = workSheet.getRow(0).getPhysicalNumberOfCells();
//        List<List<String>> nonNullCells = new ArrayList<>();
//
//        // Initialize lists for each column
//        for (int i = 0; i < totalColumns; i++) {
//            nonNullCells.add(new ArrayList<>());
//        }
//
//        // Iterate through rows and cells to find non-null values
//        for (Row row : workSheet) {
//            for (int columnIndex = 0; columnIndex < totalColumns; columnIndex++) {
//                Cell cell = row.getCell(columnIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                String cellValue = cell.toString().trim(); // Trim to remove leading/trailing spaces
//
//                if (!cellValue.isEmpty()) {
//                    nonNullCells.get(columnIndex).add(cellValue);
//                }
//            }
//        }
//        return nonNullCells.get(index-1).size()-1;
//            }
//    public int numberOfRowsInColumn(int first, int second){
//        int totalColumns = workSheet.getRow(0).getPhysicalNumberOfCells();
//        List<List<String>> nonNullCells = new ArrayList<>();
//        // Initialize lists for each column
//        for (int i = 0; i < totalColumns; i++) {
//            nonNullCells.add(new ArrayList<>());
//        }
//        // Iterate through rows and cells to find non-null values
//        for (Row row : workSheet) {
//            for (int columnIndex = 0; columnIndex < totalColumns; columnIndex++) {
//                Cell cell = row.getCell(columnIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                String cellValue = cell.toString().trim(); // Trim to remove leading/trailing spaces
//
//                if (!cellValue.isEmpty()) {
//                    nonNullCells.get(columnIndex).add(cellValue);
//                }
//            }
//        }
//
//        int fark=((nonNullCells.get(first-1).size())-(nonNullCells.get(second-1).size()));
//        return fark;
//    }
//            public int getLastRow(){
//              int lastFilledRow = -1;
//                for (Row row :workSheet) {
//                    if (!isRowEmpty(row)) {
//                        lastFilledRow = row.getRowNum();
//                    }
//                }
//
//
//                return lastFilledRow;
//            }
//
//    private static boolean isRowEmpty(Row row) {
//        if (row == null) {
//            return true;
//        }
//        for (int cellNum = row.getFirstCellNum(); cellNum < row.getLastCellNum(); cellNum++) {
//            Cell cell = row.getCell(cellNum);
//            if (cell != null && cell.getCellType() != CellType.BLANK) {
//                return false;
//            }
//        }
//        return true;
//    }
//    public InputStream convertToInputStram(Workbook workbook) throws IOException {
//        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
//        workbook.write(byteArrayOutputStream);
//        return new ByteArrayInputStream(byteArrayOutputStream.toByteArray());
//    }
//
//}
