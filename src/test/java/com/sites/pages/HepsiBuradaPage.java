package com.sites.pages;

import com.sites.utilities.Driver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

public class HepsiBuradaPage {

    public HepsiBuradaPage()
    {
        PageFactory.initElements(Driver.get(), this);
    }

    @FindBy(xpath = "//input[@id='username']")
    public  WebElement userNameHepsiBurada;

    @FindBy(xpath = "//input[@name='username']")
    public  WebElement userNameHepsiBurada2bar;

    @FindBy(xpath = "//input[@name='password']")
    public  WebElement userPassHepsiBurada;

    @FindBy(xpath = "//button[@id='merchant-sign-in-button']")
    public WebElement HepsiBuradaMailGiris;

    @FindBy(xpath = "//button[@id='btnHalfLogin']")
    public  WebElement LoginButtonHepsiBurada;

    @FindBy(xpath = "//div[contains(@class, 'info-area')]")
    public WebElement FiyatUyari;

    @FindBy(xpath = "//div[@class='searchNoResult']//span")
    public WebElement UrunBulunamadi;

    @FindBy(xpath = "//button[@name='btnLoginWithPhone']")
    public  WebElement LoginPhoneButton;

    @FindBy(xpath = "//input[@type='tel']")
    public  WebElement PhoneBar;
    //Bayi Girişi
    //Turu Bitir

    @FindBy(xpath = "//h1[@class='_23VrmNO7x10AEw4VK8gR1l undefined _2CLs9iuj7pcM_CEJtj1AF5']")
    public WebElement SMSpanel;

    @FindBy(xpath = "//button[@id='btnLogin']")
    public  WebElement LoginButton2HepsiBurada;

    //input[@required='required']
    @FindBy(xpath = "//input[@placeholder='Ürün numarasını, barkodunu veya ürün adını ara']")
    public  WebElement UrunSearchBar;

    @FindBy(xpath = "//div[@class='col-md-12 d-flex justify-content-center mt-32 noResults underlined']//span")
    public  WebElement UrunSearchTemizle;

    @FindBy(xpath = "//div[@class='searchNoResult']")
    public  WebElement UrunBulunamadi2;

    @FindBy(xpath = "//button[@id='onetrust-accept-btn-handler']")
    public  WebElement PopUpClose;


    @FindBy(xpath = "//div[@class='buttonContainer']//div")
    public WebElement UrunSatisaAc;

    @FindBy(xpath = "//div[@data-testid='hb-sale-price']//input[@type='text']")
    public WebElement UrunFiyatiBar;

    @FindBy(xpath = "//input[@id='input-text-4']")
    public WebElement UrunStokBar;

    @FindBy(xpath = "//div[@class='text-toggle-input full']//span")
    public WebElement TeslimGunOff;

    @FindBy(xpath = "//input[@placeholder='Örn. 3 gün']")
    public WebElement TeslimGunBar;

    @FindBy(xpath = "//div[@class='col-7 productInfoContainer']//div")
    public List<WebElement> UrunBilgileri;


    @FindBy(xpath = "//div[@class='item-card second-card-container']//div[@class='texts']//span")
    public List<WebElement> UrunSatisBilgileri;

    @FindBy(xpath = "//div[@class='product-info-content']")
    public List<WebElement> UrunHepsiBuradaBilgileri;


    @FindBy(xpath = "//div[@id='select-input-select-1']//div[@class='selected-values-container']")
    public WebElement GonderimAdresi;

    @FindBy(xpath = "//li[@id='input-select-1-list-item-0']")
    public WebElement GonderimAdresiSelect;

    @FindBy(xpath = "//div[@id='select-input-select-2']//div[@class='selected-values-container']")
    public WebElement IadeAdresi;

    @FindBy(xpath = "//li[@id='input-select-2-list-item-0']")
    public WebElement IadeAdresiSelect;

    @FindBy(xpath = "//button[contains(text(),'Satışa aç')]")
    public WebElement UrunSatisaAcSon;

    private By alertMessageLocator = By.cssSelector("div.alert-content div.message");

    public WebElement getAlertMessageElement() {
        return Driver.get().findElement(alertMessageLocator);
    }

}
