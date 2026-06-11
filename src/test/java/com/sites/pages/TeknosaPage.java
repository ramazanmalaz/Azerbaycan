package com.sites.pages;

import com.sites.utilities.Driver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;


public class TeknosaPage {

    public TeknosaPage() {
        PageFactory.initElements(Driver.get(), this);
    }


    @FindBy(xpath = "//input[@id='username']")
    public  WebElement userNameTeksona;


    @FindBy(xpath = "//button[@class='btn btn-lg btn-login btn-primary']")
    public WebElement IlerleButtonTeknosa;

    @FindBy(xpath = "//input[@id='password']")
    public  WebElement userPassTeknosa;

    @FindBy(xpath = "//button[@name='action']")
    public  WebElement LoginButtonTeknosa;
    //Bayi Girişi
    //Turu Bitir

    @FindBy(xpath = "//button[@id='catalog']//div[@class='_4ea5e__sc-7gtqt3-0 kNJldP _4ea5e__sc-1p07n99-0 kdriIK']")
    public  WebElement KatalogMenuTeknosa;




    @FindBy(xpath = "//span[normalize-space()='Katalog Yönetimi']")
    public  WebElement KatalogYonetimiTeknosa;

    @FindBy(xpath = "//span[contains(text(),'Platform Kataloğu')]")
    public  WebElement PlatformKatalogu;

    @FindBy(xpath = "//button[normalize-space()='Devam']")
    public  WebElement KodSonrasiGirisTeknosa;

    @FindBy(xpath = "//input[@placeholder=\"Tanımlayıcıya, başlığa veya vgc'ye göre ara\"]")
    public WebElement BarkodSearchBar;

    @FindBy(xpath = "//span[@class='sd-cmp-1jLDJ sd-cmp-fuQAp sd-cmp-3_LLS']")
    public  WebElement PupClose;

//    @FindBy(xpath = "//form[@class='userLoginC formC']//li[@class='ftext'][contains(text(),'Doğrulama kodu:')]")
//    public  WebElement DogrulamaKodu;


    @FindBy(xpath = "//div[@class='menu-link menu-product']//*[name()='svg']//*[name()='path' and contains(@xmlns,'http://www')]']")
    public  WebElement UrunlerMenu;

    @FindBy(xpath="//div[@data-testid='products.addProduct']//div[@class='budge-new'][normalize-space()='Yeni']")
    public  WebElement YeniUrunEkle;

    @FindBy(xpath = "//div[normalize-space()='Barkod ile Ürün Ara']")
    public  WebElement BarkodIleUrunAra;

    @FindBy(xpath = "//table[@role='table']//tbody//tr")
    public  WebElement TabloBody;

    @FindBy(xpath="//div//input[@name='search']")
    public  WebElement BarkodNoSearchBar;

    @FindBy(xpath = "//a[@class='mui-button-padding-none btn btn-link btn-link-primary']")
    public WebElement TeklifEkle;

    @FindBy(xpath = "//input[@id='quantity']")
    public  WebElement StokMiktari;

    @FindBy(xpath = "//div[@id='main']//div[@class='panel-default panel']//div[@class='panel-heading']//h2")
    public List<WebElement> UrunAdi;

    @FindBy(xpath = "//div[@id='main']//div[@class='panel-default panel']//div[@class='panel-body']//div[@class='mui-info-content']//div")
    public  List<WebElement> UrunuBody;

    @FindBy(xpath = "//input[@id='runningPricing-0-price']")
    public WebElement UrunuSatisFiyati;

    @FindBy(xpath = "//td[@class='mui-datatable-simple-cell mui-datatable-simple-cell-specific']//div/div")
    public WebElement SonucBulunamadi;

    @FindBy(xpath = "//button[@id='saveOfferButton']")
    public  WebElement TeklifOlustur;

    @FindBy(xpath = "//td[@class='mui-datatable-simple-cell mui-datatable-simple-cell-specific mui-datatable-simple-cell']//div//span")
    public List<WebElement> UrunListeDataAlanlari;

    @FindBy(xpath = "//span[contains(text(),'Yayımlandı')]")
    public WebElement UrunSatisDurumu;

    @FindBy(xpath="//input[@name='stockCode_undefined']")
    public  WebElement UrunStokKoduBar;



    @FindBy(xpath = "//div[@class='g-mb-8']//div[@class='g-d-flex g-d-align-items-center g-alert -warning']")
    public  WebElement UrunListedeUyariMesaji;

    @FindBy(xpath="//div[contains(text(),'Onayla Ve Satışa Aç')]")
    public  WebElement OnaylaVeSatisaAcButonu;

    @FindBy(xpath="//input[@id='search-input']")
    public  WebElement UrunAramaCubugu;

    @FindBy(xpath = "//div//input[@type='text'][@digits='2']")
    public List<WebElement> UrunFiyatBar2;

    @FindBy(xpath = "//input[@name='fromCatalog_quantity']")
    public WebElement StokAdediBar;

    @FindBy(xpath = "//div[@class='attributes']")
    public WebElement UrunTrendyolKayitAdi;

    @FindBy(xpath = "//th//input[@type='checkbox']")
    public WebElement UrunCheckPoint;

    @FindBy(xpath = "//div[@class='g-modal-body g-my-30']//div[3]")
    public WebElement UrunUygula;

}
