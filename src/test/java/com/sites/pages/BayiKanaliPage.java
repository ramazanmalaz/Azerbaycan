package com.sites.pages;

import com.sites.utilities.Driver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

import java.util.List;


public class BayiKanaliPage {

    public BayiKanaliPage() {
        PageFactory.initElements(Driver.get(), this);
    }

    @FindBy(xpath = "//input[@id='txtInternetCRMNumber']")
    public WebElement CariBayiKanali;

    @FindBy(xpath = "//input[@id='txtUserName']")
    public  WebElement UserNameBayiKanali;

    @FindBy(xpath = "//input[@id='txtPassword']")
    public  WebElement PassBayiKanali;
    //Bayi Girişi
    //Turu Bitir
    @FindBy(xpath = "//textarea[@id='APjFqb']")
    public WebElement googleSearch;

    @FindBy(xpath = "//div[.='Tümünü reddet']")
    public WebElement CerezReddet;

    @FindBy(xpath = "//div[@class='recaptcha-checkbox-border']")
    public WebElement recap;


    @FindBy(xpath = "//button[@id='onetrust-accept-btn-handler']")
    public WebElement CerezButton;

    @FindBy(xpath = "//div[@class='initialComponent-hk7c_9tvgJ8ELzRuGJwC']//i[@class='initialComponent-bdTax_effr8Ktqndy2xA']")
    public WebElement HepsiSearchBar;

    @FindBy(xpath = "//input[@placeholder='Site içinde ara']")
    public WebElement HepsiSearchBarTextArea;


    @FindBy(xpath = "//li[@id='i0']")
    public WebElement FirstUrun;

    @FindBy(xpath = "//div[@id='Description']//div[4]//div[3]//span")
    public WebElement StokKodu;

    @FindBy(xpath = "//input[@id='btnLogin']")
    public  WebElement GirisBayiKanali;

    @FindBy(xpath = "//a[@id='aHeaderGroup2s']")
    public WebElement AnaGrupSec;

    ////ul[@id='Group2ListUl']//li

    @FindBy(xpath = "//ul[@id='Group2ListUl']//li")
    public List<WebElement> GrupBasliklari;

    @FindBy(xpath = "//img[@src='/template/images/ExeleKaydetBtn.png']")
    public WebElement ExcelIndirButton;




}
