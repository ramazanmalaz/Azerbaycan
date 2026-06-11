package com.sites.pages;

import com.sites.utilities.Driver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class VintedPage {

    public VintedPage() {
        PageFactory.initElements(Driver.get(), this);
    }


    @FindBy(xpath = "//a[@class='web_ui__Button__button web_ui__Button__outlined web_ui__Button__small web_ui__Button__primary web_ui__Button__truncated']")
    public WebElement LoginFirstButton;

    @FindBy(xpath = "//a[@class='web_ui__Button__button web_ui__Button__outlined web_ui__Button__default web_ui__Button__amplified web_ui__Button__truncated web_ui__Button__icon-left']")
    public WebElement ContinueWithEmailButton;

    @FindBy(xpath = "//button[.//span[text()='Weiter mit Apple']]")
    public WebElement ContinueWithAppleMailButton;

    @FindBy(xpath = "//input[@id='password_text_field']")
    public WebElement applePassInput;

    @FindBy(id = "account_name_text_field")
    public WebElement appleEmailInput;

    @FindBy(xpath = "//span[@class='signin-v2__buttons-wrapper__button-wrapper__button__text']")
    public WebElement appleGirsYapButton;

    @FindBy(xpath = "//button[@id='onetrust-reject-all-handler']")
    public WebElement cookiesRejectButton;

    @FindBy(xpath = "//a[@class='web_ui__Button__button web_ui__Button__filled web_ui__Button__small web_ui__Button__primary web_ui__Button__truncated']")
    public WebElement UrunEkleMainButton;

    @FindBy(xpath = "//button[@class='web_ui__Button__button web_ui__Button__outlined web_ui__Button__default web_ui__Button__primary web_ui__Button__inline web_ui__Button__truncated web_ui__Button__icon-left']")
    public WebElement FotoEkleButton;

    @FindBy(xpath = "//input[@id='title']")
    public WebElement TitleInput;

    @FindBy(xpath = "//span[normalize-space()='Devam']")
    public WebElement AppleDevamButton;


}
