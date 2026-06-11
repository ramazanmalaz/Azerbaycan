package com.sites.pages;

import com.sites.utilities.Driver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;


public class OksitPage {

    public OksitPage() {
        PageFactory.initElements(Driver.get(), this);
    }


    @FindBy(xpath = "//button[.='Turu Bitir']")
    public  WebElement TuruBitir;

    @FindBy(xpath = "//a[@class='statusT']")
    public  WebElement BayiGirisi;
    //Bayi Girişi
    //Turu Bitir


    @FindBy(xpath = "//form[@class='userLoginC formC']//input[@name='kullanici_adi']")
    public  WebElement userNameOksit;
    //form[@class='userLoginC formC']//input[@name='kullanici_adi']

    @FindBy(xpath = "//div[@class='input-group mb-md']//input[@type='password']")
    public  WebElement userPassOksit;

    @FindBy(xpath = "//form[@class='userLoginC formC']//li[@class='ftext'][contains(text(),'Doğrulama kodu:')]")
    public  WebElement DogrulamaKodu;


}
