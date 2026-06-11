package com.sites.pages;

import com.sites.utilities.Driver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;


public class TrendyolPage {

    public TrendyolPage() {
        PageFactory.initElements(Driver.get(), this);
    }


    @FindBy(xpath = "//input[@name='email']")
    public  WebElement userNameTrendyol;

    @FindBy(xpath = "//input[@type='password']")
    public  WebElement userPassTrendyol;

    @FindBy(xpath = "//button[@class='invisible-captcha-btn btn btn-lg btn-mp-primary btn-block g-button -primary']//div[@class='content -big']")
    public  WebElement LoginButtonTrendyol;
    //Bayi Girişi
    //Turu Bitir


    @FindBy(xpath = "//div//bl-button[@kind='neutral']")
    public  WebElement TelSecIlerle;

    @FindBy(xpath = "//div[@class='otp-input-wrapper otp-input-wrapper']")
    public  WebElement SmsKodu;

    @FindBy(xpath = "//span[@class='ins-close-button']")
    public  WebElement PopUpClose;



//    @FindBy(xpath = "//form[@class='userLoginC formC']//li[@class='ftext'][contains(text(),'Doğrulama kodu:')]")
//    public  WebElement DogrulamaKodu;


    @FindBy(xpath = "//div[@class='menu-link menu-product']//*[name()='svg']//*[name()='path' and contains(@xmlns,'http://www')]']")
    public  WebElement UrunlerMenu;

    @FindBy(xpath="//div[@data-testid='products.addProduct']//div[@class='budge-new'][normalize-space()='Yeni']")
    public  WebElement YeniUrunEkle;

    @FindBy(xpath = "//div[normalize-space()='Barkod ile Ürün Ara']")
    public  WebElement BarkodIleUrunAra;

    @FindBy(xpath="//div//bl-input[@type='search']")
    public  WebElement BarkodNoSearchBar;

    @FindBy(xpath = "//div[@bis_skin_checked='1']//bl-button[@variant='primary'][@kind='default'][@size='small'][1]")
    public List<WebElement> AraButonu;

    @FindBy(xpath = "//div[@class='input-search']//button[@id='search-button']")
    public  WebElement AraButonu2;

    @FindBy(xpath = "//div[contains(text(),'Ürünü Seç')]")
    public  WebElement UrunuSecButonu;

    @FindBy(xpath = "//div[contains(normalize-space(.), 'Ürünü Seç')]")
    public List<WebElement> UrunuSecButonlari;

    @FindBy(xpath = "//button[@id='selected-product-button']//div]")
    public List<WebElement> UrunuSecButonlari2;

    @FindBy(xpath = "//div[@class='g-input']//div[@class='g-field-wrapper -borderline big']//input[@type='text']")
    public  WebElement UrunFiyatBar;

    @FindBy(xpath = "//div[@class='g-field-wrapper -borderline big']//input[@suffix='₺']")
    public List<WebElement> UrunFiyatBarList;

    @FindBy(xpath="//input[@name='stockCode_undefined']")
    public  WebElement UrunStokKoduBar;

    @FindBy(xpath = "//div[@class='search-type-btn-group__item search-type-btn-group__item--selected']")
    public  WebElement UrunAdiylaButton;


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
