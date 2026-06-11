package com.sites.pages;

import com.sites.utilities.Driver;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;


public class DengePage {

    public DengePage() {
        PageFactory.initElements(Driver.get(), this);
    }


    @FindBy(xpath = "//input[@id='username_']")
    public  WebElement UserNameDenge;

    @FindBy(xpath = "//input[@id='password_']")
    public  WebElement PassWordDenge;
    //Bayi Girişi
    //Turu Bitir


    @FindBy(xpath = "//button[@type='submit']")
    public  WebElement GirisDenge;

    @FindBy(xpath = "//a[@class='navigation-categories-item-title'][contains(text(),'Kişisel Bilgisayar')]")
    public WebElement KisiselBilgisayar;

    @FindBy(xpath = "//a[@class='product-export d-none d-lg-block js_exportexcel']//span[1]")
    public WebElement ExcelIndir;


    @FindBy(xpath = "//span[contains(text(),'TÜM KATEGORİLER')]")
    public WebElement TumKategoriler;

    @FindBy(xpath = "//a[@class='navigation-categories-item-title'][contains(text(),'Bilgisayar Bileşenleri')]")
    public WebElement BilgisayarBilesenleri;

    @FindBy(xpath = "/a[@class='navigation-categories-item-title'][contains(text(),'Yazılım')]")
    public WebElement Yazilim;

    @FindBy(xpath = "//a[@class='navigation-categories-item-title'][contains(text(),'Baskı Çözümleri')]")
    public WebElement BaskiCizimleri;

    @FindBy(xpath = "//a[@class='navigation-categories-item-title'][normalize-space()='Kurumsal Çözümler']")
    public WebElement KurumsalCozumler;

    @FindBy(xpath = "//a[@class='navigation-categories-item-title'][normalize-space()='Network Çözümleri']")
    public WebElement NetworkCozumleri;

    @FindBy(xpath = "//a[@class='navigation-categories-item-title'][normalize-space()='Güvenlik Çözümleri (CCTV)']")
    public WebElement GuvenlikCozumleri;

    @FindBy(xpath = "//a[@class='navigation-categories-item-title'][normalize-space()='Görüntü & Ses Sistemleri']")
    public WebElement GoruntuSesSistemleri;

    @FindBy(xpath = "//a[@class='navigation-categories-item-title'][normalize-space()='OT/VT Çözümleri']")
    public WebElement OTVTCozumleri;

    @FindBy(xpath = "//a[@class='navigation-categories-item-title'][normalize-space()='Aksesuar ve Kablo']")
    public WebElement AksesuarKablo;

    @FindBy(xpath = "//div[@class='breadcrumb-sub']//a[contains(text(),'Enerji Çözümleri (UPS)')]']")
    public WebElement EnerjiCozumleri;

    @FindBy(xpath = "//a[normalize-space()='Oyuncu Ürünleri']")
    public WebElement OyuncuUrunleri;

    @FindBy(xpath = "//ul[@class='navigation-categories-ul']//li[@class='navigation-categories-item']")
    public List<WebElement> KategoritTitleList;

    @FindBy(xpath = "//ul[@class='breadcrumb']//a[text()='Anasayfa']")
    public WebElement AnaSayfaMenu;








}
