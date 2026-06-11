package com.sites.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.ArrayList;
import java.util.List;

public class ETaxesPage extends BasePage{

    @FindBy(xpath = "//input[@name='phone']")
    public WebElement mobileNumberTextBar;

    @FindBy(xpath = "//input[@name='userId']")
    public WebElement userId;

    @FindBy(xpath = "//input[@id='loginFieldUserCode']")
    public WebElement istifadeciKodu;

    @FindBy(xpath = "//input[@id='loginFieldPassword']")
    public WebElement ParolBox;

    @FindBy(xpath = "//input[@id='loginFieldCode']")
    public WebElement SifreBox;

    @FindBy(xpath = "//button[.='Daxil ol']")
    public WebElement dahilOl;

    @FindBy(xpath = "//div[contains(text(), 'BUKET TUNCER')]")
    public WebElement hesapBuketTUNCER;


    //                  //input[contains(text(), 'Gələnlər')]
    @FindBy(xpath = "//div[contains(text(), 'kodu göndərilmişdir')]")
    public WebElement kodGonderildi;


    @FindBy(xpath = "//div//button[contains(text(), 'Yeni kod')]")
    public WebElement kodTekrarGonder;


    @FindBy(xpath = "//div[contains(text(), 'sonra bitir')]")
    public WebElement kodGeriSayim;

    @FindBy(xpath = "//div[contains(text(), 'MƏHDUD MƏSULİYYƏTLİ CƏMİYYƏTİ')]")
    public WebElement hesapBeko;

    @FindBy(xpath = "//div[contains(text(), 'ək istədiyiniz vergi ödəyicisini seçin')]")
    public WebElement hesapSecimSayfasi;


    @FindBy(xpath = "//a[@id='menuInvoice']")
    public WebElement faturalarMenu;

    @FindBy(xpath = "//label[text()='Gələnlər']")
    public WebElement gelenlerMenu;

    @FindBy(xpath = "//button[@class='btn btn-outline-primary']")
    public WebElement filtrelemeButton;

    @FindBy(xpath = "//input[@id='undefinedStartDate']")
    public WebElement aramaBaslangicTarihi;

     @FindBy(xpath = "//input[@id='undefinedEndDate']")
     public WebElement aramaBitisTarihi;

     @FindBy(xpath = "//button[.='Filtr tətbiq et']")
     public WebElement filtreOnayla;

//     @FindBy(xpath = "//div[@class='sidebar-close']")
//     public WebElement filtreClose;

     @FindBy(xpath = "//div[@class='sidebar-close']")
     public List<WebElement> filtreCloseList;

     @FindBy(xpath = "//button[@class='btn btn-outline-primary btn-sm']")
     public WebElement satirsSayisi;

     @FindBy(xpath = "//div[@class='pagination-count']//div[@class='dropdown-menu dropdown-ui']//li[contains(text(),'100')]")
     public WebElement satirsSayisiDropDown;

     //         //div[@class='ml-4 dropdown']//button[@class='btn btn-outline-primary btn-sm']

     //--> //div//div//div[@class='dropdown-menu dropdown-ui']
     @FindBy(xpath = "//table[@class='table table-striped']")
     public WebElement newTable;

    @FindBy(xpath = "//table[@class='table table-striped']//tbody//tr//div[@class='title']//a//div")
    public List<WebElement> tableIlkSatirVoen;

    @FindBy(xpath = "//table[@class='table table-striped']//tbody//tr//div[@class='title']//a")
    public List<WebElement> gelenFaturaLink;

    @FindBy(xpath = "//table[@class='table table-striped']//tbody//tr//div[@class='additional-information d-flex flex-wrap']")
    public List<WebElement> SerialNuSatir;


    @FindBy(xpath = "//iframe[@id='printIframe']")
    public WebElement PrintFrame;


    @FindBy(xpath = "//h4[.='Xəta']")
    public List<WebElement> PrintPageError;

    @FindBy(xpath = "//button[@class='close closeModal']")
    public List<WebElement> PrintPageErrorClose;

    @FindBy(tagName = "iframe")
    public WebElement iframeTagName;

    @FindBy(xpath = "//button[@id='printButton']")
    public WebElement CapEt;

    @FindBy(xpath = "//span[.='Ştrix-kod']")
    public WebElement Karekod;

    @FindBy(xpath ="//button[@class='position-relative mr-2 btn btn-outline-primary btn-md']")                          // "//div[contains(text(), 'Excelə yüklə')]")
    public WebElement excelIndir;


    @FindBy(xpath = "//button[@class='btn btn-secondary']")
    public WebElement PaketUploadMenu;

    @FindBy(xpath = "//button[@class='position-relative  btn btn-primary']")
    public WebElement yazdir;

    @FindBy(xpath = "//h3")
    public WebElement FaturaTitle;

    @FindBy(xpath = "//div[@role='button']")
    public List <WebElement> FaturaContainsM;

    @FindBy(css = ".d-flex.justify-content-end")
    public WebElement StartMFatura;
    @FindBy(xpath = "/html[1]/body[1]/div[2]/div[3]/div[1]/div[2]/div[1]/div[1]/div[1]/div[1]/div[1]/div[1]/div[1]/div[2]/div[1]/div[1]/div[1]")
    public WebElement MFaturaPrint;

    @FindBy(xpath = "//ul[@role='listbox']")
    public WebElement MFaturaPrintDropDwn;
    @FindBy(xpath = "//ul[@role='listbox']//li[.='pdf']")
    public WebElement pdfDowloadClick;
    @FindBy(xpath = "//*[.='Paketin yüklənməsi']")
    public WebElement PaketUploadPageTitle;
    @FindBy(xpath = "//input[@type='file']")
    public WebElement paketYukle;
    @FindBy(xpath = "//button[@class='position-relative ml-3 btn btn-primary']")
    public WebElement paketYukleButtonu;
    @FindBy(xpath = "//label[.='Qaralamalar']")
    public WebElement taslaklarMenu;
    @FindBy(xpath = "//label[.='Göndərilənlər']")
    public WebElement gonderilenlerMenu;
   @FindBy(xpath="//table[@class='table table-striped']//tbody")
   public WebElement tabloBody;
   @FindBy(xpath = "//div[@class='content']//button[.='İmtina']")
   public List<WebElement> yuklemeHata;
   @FindBy(xpath = "//button[.='İmtina']")
   public WebElement yuklemeIptal;
    public List<WebElement> getTableRows() {
        return tabloBody.findElements(By.tagName("tr"));
    }
    @FindBy(xpath = "//button[.='Təmizlə']")
    public WebElement filtreTemizle;
    @FindBy(xpath = "//button[.='Təmizlə']")
    public WebElement filtreTemizleButton;
    @FindBy(xpath = "//input[@name='serialNumber']")
    public WebElement serialNumberSearchBox;
    @FindBy(xpath = "//div[@class='d-flex align-items-center flex-column my-5']")
    public WebElement tabloHasNotBeenSeen;
    @FindBy(xpath = "//button[@class='btn btn-text-secondary btn-md']")
    public WebElement selectTarihYil;

    @FindBy(xpath = "//div[@class='invoice-year-dropdown']//div[@class='dropdown-menu dropdown-ui']//li[.='2023']")
    public WebElement selectTarihYil2023;
    @FindBy(xpath = "//div[@class='invoice-year-dropdown']//div[@class='dropdown-menu dropdown-ui']//li[.='2024']")
    public WebElement selectTarihYil2024;
    @FindBy( xpath= "//button[@class='btn btn-primary']")
    public WebElement taslakIptalAlertOnaylama;
    @FindBy(css = ".modal-body form div[role='button']")
    public WebElement selectIptalSebep;
    @FindBy(xpath = "//li[.='Digər səbəblər']")
    public WebElement selectIptalSebepDiger;

    @FindBy(xpath = "//li[.='Ehtiyac qalmadı']")
    public WebElement selectIptalSebepIhtiyacKalma;
    @FindBy(xpath = "//li[.='Yaranmış texniki xəta (xətalar)']")
    public WebElement selectTeknikiHata;
    @FindBy(xpath = "//textarea[@name='comment']")
    public WebElement selectIptalSebepAciklama;
    @FindBy(xpath = "//div[.='Göndər']")
    public WebElement iptalGonderButton;
    //div[@class='d-flex align-items-center justify-content-between']//*[.='Qaimə / qaimələr üzərində əməliyyat uğurla tamamlandı.']
    @FindBy(xpath = "//div[@class='d-flex align-items-center justify-content-between']//*[.='Qaimə / qaimələr üzərində əməliyyat uğurla tamamlandı.']")
    public WebElement iptalIslemBasarili;
    @FindBy(xpath = "//div[@class='vhf-page-list-controls-sort-right']//button[@class='mr-2 btn btn-outline-primary']")
    public WebElement tablePageRefresh;

    @FindBy(xpath = "//h3[contains(text(),'Hiçbir bilgi bulunamadı.')]")
    public WebElement aramaBulunamadi;
    @FindBy(xpath = "//li[.='Ləğv et']")
    public WebElement GonderilenIstekIptal;
    @FindBy(xpath = "//font[contains(text(), 'Malların iadesi hariç, VM')]")
    public WebElement GonderilenIptal163Madde;
    public WebElement DeleteButtonInRow(int rowIndex) {
        // Belirli satırın WebElement'ini al
        WebElement row = tabloBody.findElements(By.tagName("tr")).get(rowIndex);
        // Satır içindeki button elementini bul
        WebElement button = row.findElement(By.xpath(".//button[contains(@class, 'btn-outline-danger')]"));
        return button;
    }
    public WebElement ImzaGonderButtonInRow(int rowIndex) {
        // Belirli satırın WebElement'ini al
        WebElement row = tabloBody.findElements(By.tagName("tr")).get(rowIndex);
        // Satır içindeki button elementini bul
        WebElement button = row.findElement(By.xpath(".//button[contains(@class, 'position-relative  btn btn-primary btn-md')]"));
        return button;
    }
    public WebElement AmeliyatSelctButtonInRow(int rowIndex){
            // Belirli satırın WebElement'ini al
            WebElement row = tabloBody.findElements(By.tagName("tr")).get(rowIndex);
            // Satır içindeki button elementini bul
            WebElement button =
                    row.findElement(By.xpath(".//button[contains(@class, 'MuiFormControl-root invoice-actions jss25')]"));
            return button;
    }
//    public WebElement AmeliyatSelctButtonInRow(int rowIndex) {
//        // Belirli satırın WebElement'ini al
//        WebElement row = tabloBody.findElements(By.tagName("tr")).get(rowIndex);
//
//        // Satır içindeki button elementini bul
//        WebElement button =
//                row.
//                   findElement(By.xpath(".//button[contains(@class, 'MuiSelect-root MuiSelect-select jss38 MuiSelect-selectMenu MuiSelect-outlined MuiInputBase-input MuiOutlinedInput-input')]"));
//
//        return button;
//    }
    @FindBy(xpath = "//input[@id='phoneNumber']")
    public WebElement mobileNumberTextBox;
    @FindBy(xpath = "//input[@id='personalCode']")
    public WebElement idTextBox;
    @FindBy(xpath = "//select[@id='imzaSelect2']")
    public WebElement bolmeDropdown;
    @FindBy(xpath = "//button[@onclick='imzaGonder();']")
    public WebElement daxilOlBtn;
    @FindBy(xpath = "//select[@id='subject']")
    public WebElement subjectDropdown;
    @FindBy(id = "areaSetSubject")
    public WebElement temsilEttigiSube;
    @FindBy(xpath = "//span[contains(text(), 'BEKO')]")
    public WebElement userVerify;
    @FindBy(xpath = "//span[@id='leftMenuOrgName']")
    public WebElement eQaimaText;

    @FindBy(xpath = "div[class='media-body']")
    public WebElement profilSimgesi;
    @FindBy(xpath = "//span[text()='Paket hazırla']")
    public WebElement paketHazirlaBtn;
    @FindBy(xpath = "//span[.='Paket göndər']")
    public WebElement getPaketHazirlaTitle;
    @FindBy(xpath = "//input[@type='file']")
    public WebElement uploadFileBtn;

    @FindBy(xpath = "//div[@class='cbir-icon input__cbir-button-icon']")
    public WebElement photoBtn;

    @FindBy(xpath = "//input[@type='file']")
    public WebElement sendFilesBtn;
    @FindBy(xpath = "//button[@id='upload']")
    public WebElement yukleBtn;
    @FindBy(xpath = "//div[@class='alert alert-success']")
    public WebElement yuklemeSuccesAlert;
    @FindBy(xpath = "//a[@href='/getDrafts']")
    public WebElement qaralamalarBtn;
    @FindBy(xpath = "//span[.='Qaralama']")
    public WebElement qaralamalarMenuTitle;
    @FindBy(xpath = "//a[@href='/getAllDocList']")
    public WebElement gonderdiklerim;
    @FindBy(xpath = "//a[@href='/getDocList']")
    public WebElement gelenler;
    @FindBy(xpath = "//div[@class='page-title']//h4")
    public WebElement gelenlerTitle;

    @FindBy(id = "documentTypeTitle")
    public WebElement gelenlerFaturaYazdir;
    @FindBy(id="printButton")
    public WebElement gelenlerFaturaYazdirButton;
    @FindBy(xpath = "//a[@data-tab='tabPrint']")
    public WebElement gelenlerYazdirSayfaAc;
    @FindBy(xpath = "//span[contains(text(), 'fayllar')]")
    public WebElement gelenlerYazdirXmlSayfaAc;
    @FindBy(xpath = "//div[@class='modal-footer']//button")
    public WebElement baglaButton;
    @FindBy(xpath = "//h4//span[.='Göndərdiklərim']")
    public WebElement GonderdiklerimMenuTitle;

    @FindBy(xpath = "//button[@aria-expanded='true']")
    public WebElement islemSecmeButtonQaralamalar;
    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td//div//*[contains(text(),'Silinmə')]")
    public WebElement qaralamalarAlertsilmeButton;
    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td//div//*[contains(text(),'Ləğv et')]")
    public WebElement lagvEt;
    @FindBy(xpath = "//div[@id='regContent']//*[@id='btnRegister']")
    public WebElement lagvEtSonOnay;
    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td//div//*[contains(text(),'İmzala və Göndər')]")
    public WebElement qaralamalarImzalaVeGonderQaralamalar;
    @FindBy(xpath = "//select[@name='reason']")
    public WebElement lagvEtSebepDropDown;
    @FindBy(xpath = "//textarea[@name='description']")
    public WebElement lagvEtTextAciklama;
    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td[5]")
    public List<WebElement> qaralamalarSeriyaNo;
    @FindBy(xpath = "//*[@id='loading']")
    public WebElement loadingDiv;

    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td[6]")
    public List<WebElement> qaralamalarVoenList;
    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td[5]")
    public List<WebElement> serialList;
    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td[8]")
    public List<WebElement> qaralamalarQeydList; //dv ile baslayanlar

    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td[9]")
    public List<WebElement> qaralamalarIlaveQuedList; //dv ile baslayanlar

    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td[1]//input[@type='checkbox']")
    public List<WebElement> qaralamalarSelect;
    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td[14]//div")
    public List<WebElement> qaralamalarAmeliyatiSelect;
    @FindBy(xpath = "//iframe[@id='mainModalBody']")
    public WebElement qaralamalarSilmeFrame;

    @FindBy(id = "edocOperations")
    public WebElement qaralamalarGonderEimza;

    @FindBy(xpath = "//div[@class='alert alert-danger']")
    public WebElement uploadHata;
    @FindBy(xpath = "//button[@onclick='showAsanImzaModal()']")
    public WebElement qaralamalarGonderAsanimza;
    @FindBy(xpath = "//div[@class='modal-footer']//button")
    public WebElement malumatButton;
    @FindBy(xpath = "//button[@id='btnRegister']")
    public WebElement qaralamalarSilmeOnay;
    @FindBy(xpath = "//h6//a")
    public WebElement qaralamalarArastir;

    @FindBy(xpath = "//div[@class='col-lg-9']//input[@name='voen']")
    public WebElement qaralamalarVoenSearcbox;
    @FindBy(id = "filterButton")
    public WebElement qaralamalarSearchArastirBaslat;

    @FindBy(xpath = "//input[@id='vhfSeria']")
    public WebElement searchSeraiasi;
    @FindBy(xpath = "//input[@id='vhfNum']")
    public WebElement searchNumarasi;

    @FindBy(xpath = "//iframe[@id='mainModalBody']")
    public WebElement iframeSendCancel;
    @FindBy(xpath = "//div[@id='datetimepicker1']//input")
    public WebElement TarihSelectBaslangic;
    @FindBy(xpath = "//div[@id='datetimepicker2']//input")
    public WebElement TarihSelectbitis;
    @FindBy(xpath = "//span[contains(text(), 'Seriya')]")
    public WebElement serialNumberVisibility;

    @FindBy(xpath = "//table[@id='example']//tbody")
    public WebElement selectDisplay;

    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td[2]")
    public List<WebElement> denemeName;

    @FindBy (xpath = "//table[@id='default-datatable']//tbody//td[4]")
    public List<WebElement> denemeListCountry;
    //table[@class='table_directory']//tbody//td[1]

    @FindBy(xpath = "//input[@type='search']")
    public WebElement denemeSearchBar;

    @FindBy(xpath = "//table[@id='example']//tbody//td[1]")
    public List<WebElement> satirsayisi;

    @FindBy(xpath = "//iframe[@id='printIframe']")
    public WebElement gelenlerIframe;
    @FindBy(xpath = "//table[@id='default-datatable']/tbody")
    public WebElement gelenTable;
    @FindBy(xpath = "//table[@id='example']//tbody")
    public WebElement denemeText;
    @FindBy(xpath = "//table[@id='default-datatable']/thead")
    public WebElement gelenlerTableHead;
    @FindBy(xpath = "//h3")
    public WebElement denemeTitle;

    @FindBy(xpath = "//table[@id='example']//tbody//tr[1]//td")
    public  List<WebElement> stnsayisi;

    @FindBy(xpath = "//button[normalize-space()='Print Color Test Page']")
    public WebElement print;

    @FindBy(xpath = "//div[contains(@class, 'print-page-footer')]//button[text()='Kaydet']")
    public WebElement savePrint;

    @FindBy(xpath="//iframe[@src='index.html']")
    public WebElement denemeiframe;

    @FindBy(xpath="//h1[.='Testing Arena']")
    public WebElement teyit;
    @FindBy(xpath = "//input[@id='file-upload']")
    public WebElement testSendfileDosyaSec;
    @FindBy(xpath = "//table[@id='default-datatable']//tbody//td[4]")
    public  List<WebElement> Vaziyeti;

    @FindBy(xpath = "//*[.='Qoşma fayllar']//span")
    public  List<WebElement> ekler;
    @FindBy(xpath = "//table[@class='table table-bordered table-framed']//tbody//tr[2]//td[4]//button")
    public WebElement downloadXml;

    public List <List <String>> result() {//
        List <List <String>> disList=new ArrayList<>();
        for (WebElement row : gelenTable.findElements(By.tagName("tr"))) {
         List <String> icList=new ArrayList<>();
           try {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                for (int i = 1; i < (cells.size()-1); i++) {
                    if ((i != 0 )|| (i != 13)) { //
                        icList.add(cells.get(i).getText());
                    }
                }
            }catch (StaleElementReferenceException e){
                List<WebElement> cells = row.findElements(By.tagName("td"));
                for (int i = 0; i < cells.size(); i++) {
                    if ((i != 14 )|| (i != 0)) { // 3. sütunu atla (Java'da sıfırdan başlayan indeks)
                        icList.add(cells.get(i).getText());
                    }
                }
            }
            disList.add(icList);
        }
        return disList;
    }
    //Driver.get().findElement(By.xpath("//li[@id='menu-item-4183']/../..//span[text()='" + string1 + "']"));
}
