package com.sites.pages;

import com.sites.utilities.Driver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;


public class KadiogluPage {

    public KadiogluPage() {
        PageFactory.initElements(Driver.get(), this);
    }


    @FindBy(xpath = "//input[@id='txt_client_code']")
    public  WebElement CariHesapKodio;

    @FindBy(xpath = "//input[@id='txt_user_name']")
    public  WebElement UserNameKadio;

    @FindBy(xpath = "//input[@id='txt_password']")
    public  WebElement PassKadio;
    //Bayi Girişi
    //Turu Bitir


    @FindBy(xpath = "//input[@id='btn_giris_yap']")
    public  WebElement GirisKaido;

    //Bugün Tekrar Gösterme

    @FindBy(xpath = "//button[@id='dontShowButton']")
    public  WebElement BugunTekrarGosterme;

    @FindBy(xpath = "//a[contains(text(),'Müşteri Hizmetleri')]")
    public  WebElement MusteriHizmetleri;

    @FindBy(xpath = "//ul[@class='sub-menu']//li//a[@href='xmlservices'][normalize-space()='XML Servisler']")
    public  WebElement xmlServiseAltBaslik;

    @FindBy(xpath = "//a[@href='yeni'][normalize-space()='Git']")
    public  WebElement XMLserviceGit;



    @FindBy(xpath = "//input[@id='maincontent_txt_ip2']")
    public  WebElement Ip2gir;

    @FindBy(xpath = "//input[@id='maincontent_btn_save']")
    public  WebElement KaydetGuncelleButton;

    @FindBy(xpath = "//div[@id='maincontent_p_info_no']")
    public  WebElement DegisiklikYapilamazMesaji;

    //

    @FindBy(xpath = "//input[@id='maincontent_txt_link']")
    public  WebElement xmlURL;

    @FindBy(xpath = "//div[@class='ql-editor textarea new-input-ui ql-blank']//p")
    public  WebElement GeminiText;

    @FindBy(xpath = "//button[.//mat-icon[@fonticon='send']]")
    public  WebElement GeminiSend;

    @FindBy(xpath = "//div[@class='ql-editor ql-blank textarea new-input-ui']//p")
    public  WebElement GeminiText2;

    @FindBy(xpath = "//div//message-content[@class='ng-star-inserted']")
    public List<WebElement> GeminiResponse;

    @FindBy(xpath = "//div[contains(@class, 'ql-editor') and contains(@class, 'textarea')]")
    public  WebElement GeminiText3;

}
