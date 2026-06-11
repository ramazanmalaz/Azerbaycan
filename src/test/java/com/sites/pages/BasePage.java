package com.sites.pages;


import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.*;
import com.amazonaws.services.s3.model.S3Object;
import com.amazonaws.util.IOUtils;
import com.sites.utilities.BrowserUtilities;
import com.sites.utilities.ConfigReader;
import com.sites.utilities.Driver;
import org.apache.commons.io.FileUtils;
import org.junit.Assert;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;

public class BasePage {

    public BasePage() {
        PageFactory.initElements(Driver.get(), this);
    }

    private AmazonS3 s3client;


    public void navigateUrl(String pageName) throws InterruptedException {
        Driver.get().get(pageName);
    }

    public void openHomePage(String pageName) throws InterruptedException {
        Driver.get().get(ConfigReader.get(pageName));
//        JavascriptExecutor js = (JavascriptExecutor) Driver.get();
//        js.executeScript("window.stop();");
//
//        BrowserUtilities.staticWait(4);
//        Driver.get().get(ConfigReader.get(pageName));
//
//        js.executeScript("location.reload()");
//
//
//        BrowserUtilities.staticWait(3);
//        js.executeScript("location.reload()");
//
//        BrowserUtilities.staticWait(3);
//        js.executeScript("location.reload()");
    }

    public void clickButton(WebElement buttonName) {
        BrowserUtilities.explicitlyWaitVisible(buttonName);
        buttonName.click();
    }

    public void enterValueWithJs(String value, WebElement webElementName ) {
       BrowserUtilities.explicitlyWaitClickable(webElementName);

        JavascriptExecutor js = (JavascriptExecutor) Driver.get();
        js.executeScript(
                "let input = document.getElementById('runningPricing-0-price');" +
                        "input.value = '" + value + "';" +
                        "input.dispatchEvent(new Event('input'));" +
                        "input.dispatchEvent(new Event('change'));"
        );
    }

    public void verifyPage(WebElement element) {
        BrowserUtilities.explicitlyWaitVisible(element);
        BrowserUtilities.explicitlyWaitVisibleHomepage( element);
        Assert.assertTrue(element.isDisplayed());
    }

    public void verifyPageDoesntAppear(WebElement element) {
        //BrowserUtils.explicitlyWaitVisible(element);
        Assert.assertFalse(element.isDisplayed());
    }

    public void hoverAndClickButton(WebElement elementHover, WebElement elementClick) {
        BrowserUtilities.explicitlyWaitVisible(elementHover);
        Actions action = new Actions(Driver.get());
        action.moveToElement(elementHover).perform();
        elementClick.click();
    }

    public void hover2AndClickButton(WebElement elementHover1, WebElement elementHover2, WebElement elementClick) {
        BrowserUtilities.explicitlyWaitVisibleHomepage(elementHover1);
        BrowserUtilities.explicitlyWaitVisible(elementHover1);
        Actions action1 = new Actions(Driver.get());
        action1.moveToElement(elementHover1).perform();
        BrowserUtilities.explicitlyWaitVisibleHomepage(elementHover2);

        BrowserUtilities.explicitlyWaitVisible(elementHover2);
        Actions action2 = new Actions(Driver.get());
        action2.moveToElement(elementHover2).perform();

        BrowserUtilities.explicitlyWaitVisibleHomepage(elementClick);
        BrowserUtilities.explicitlyWaitVisible(elementClick);
        elementClick.click();
    }

    public void hover3AndClickButton(WebElement elementHover1, WebElement elementHover2, WebElement elementHover3, WebElement elementClick) {
//        BrowserUtilities.explicitlyWaitVisible(elementHover1);
        Actions action1 = new Actions(Driver.get());
        action1.moveToElement(elementHover1).perform();

//        BrowserUtilities.explicitlyWaitVisible(elementHover2);
        Actions action2 = new Actions(Driver.get());
        action2.moveToElement(elementHover2).perform();

//        BrowserUtilities.explicitlyWaitVisible(elementHover3);
        Actions action3 = new Actions(Driver.get());
        action2.moveToElement(elementHover3).perform();

//        BrowserUtilities.explicitlyWaitVisible(elementClick);
        elementClick.click();
    }

    public void hoverAndClickButtonWithJS(WebElement elementHover, WebElement elementClick) {
        BrowserUtilities.explicitlyWaitVisible(elementHover);
        Actions action = new Actions(Driver.get());
        action.moveToElement(elementHover).perform();
        clickButtonWithJS(elementClick);
    }

    public void clickButtonWithJS(WebElement element) {
        BrowserUtilities.explicitlyWaitVisible(element);
        JavascriptExecutor executor = (JavascriptExecutor) Driver.get();
        executor.executeScript("arguments[0].click();", element);
    }

    public void verifyPagewithJS(WebElement element) {
        JavascriptExecutor executor = (JavascriptExecutor) Driver.get();
        executor.executeScript("arguments[0].click();", element);
    }

    public void verifyPageInTheNewTab(WebElement element) {
        BrowserUtilities.switchToTab(1);
        BrowserUtilities.explicitlyWaitVisible(element);
        BrowserUtilities.explicitlyWaitVisibleHomepage( element);
        BrowserUtilities.staticWait(3);
        verifyPage(element);
        Driver.get().close();
        BrowserUtilities.switchToTab(0);
    }

    public void navigatePage(String string1, String string2, String string3) {

        WebElement element1;
        WebElement element2;
        WebElement element3;

        if (string1.equals("Compliance Solutions")) {
            element1 = Driver.get().findElement(By.xpath("//li[@id='menu-item-4183']/../..//span[text()='" + string1 + "']"));
            element2 = Driver.get().findElement(By.xpath("//ul[@id='menu-main-menu-eng']//span[contains(text(),'" + string2 + "')]"));
            element3 = Driver.get().findElement(By.xpath("//li[@id='menu-item-4765']//span[contains(text(),'" + string3 + "')]"));
            hover2AndClickButton(element1, element2, element3);

        } else if (string1.equals("Our Solutions")) {
            element1 = Driver.get().findElement(By.xpath("//li[@id='menu-item-4766']//span[@class='menu-text'][normalize-space()='" + string1 + "']"));
            element2 = Driver.get().findElement(By.xpath("//li[@id='menu-item-4766']//span[contains(text(),'" + string2 + "')]"));
            element3 = Driver.get().findElement(By.xpath("//li[@id='menu-item-4766']//span[text()='" + string3 + "']"));
            hover2AndClickButton(element1, element2, element3);

        } else if (string1.equals("Our Services")) {
            if (string3.equals("SAP Implementation Solutions")) {
                element1 = Driver.get().findElement(By.xpath("//li[@id='menu-item-9482']//span[@class='menu-text'][normalize-space()='" + string1 + "']"));
                element2 = Driver.get().findElement(By.xpath("(//span[contains(text(),'" + string2 + "')])[1]"));
                element3 = Driver.get().findElement(By.xpath("(//span[contains(text(),'" + string3 + "')])[1]"));
            } else {
                element1 = Driver.get().findElement(By.xpath("//ul[@id='menu-main-menu-eng-1']//span[@class='menu-text'][normalize-space()='" + string1 + "']"));
                element2 = Driver.get().findElement(By.xpath("//ul[@id='menu-main-menu-eng-1']//span[contains(text(),'" + string2 + "')]"));
                if (string3.equals("SAP Integration Solutions")) {
                    element3 = Driver.get().findElement(By.xpath("//ul[@id='menu-main-menu-eng-1']//li[contains(@class,'menu-item menu-item-type-post_type menu-item-object-page current-menu-item page_item page-item-9286 current_page_item current-menu-ancestor current-menu-parent current_page_parent current_page_ancestor menu-item-has-children menu-item-9482 fusion-dropdown-menu')]//span[contains(text(),'SAP Integration Solutions')]"));
                } else {
                    element3 = Driver.get().findElement(By.xpath("//ul[@id='menu-main-menu-eng-1']//span[contains(text(),'" + string3 + "')]"));
                }
            }
            hover2AndClickButton(element1, element2, element3);
        }

    }

    public void navigatePage(String string1, String string2, String string3, String string4) {

        WebElement element1 = Driver.get().findElement(By.xpath("//li[@id='menu-item-4183']/../..//span[text()='" + string1 + "']"));

        WebElement element2 = Driver.get().findElement(By.xpath("//ul[@id='menu-main-menu-eng']//span[contains(text(),'" + string2 + "')]"));

        WebElement element3 = Driver.get().findElement(By.xpath("//li[@id='menu-item-4765']//span[contains(text(),'" + string3 + "')]"));

        WebElement element4 = Driver.get().findElement(By.xpath("//li[@id='menu-item-4765']//span[contains(text(),'" + string3 + "')]/..//..//span[contains(text(),'" + string4 + "')]"));

        hover3AndClickButton(element1, element2, element3, element4);

    }

    public void navigatePage(String string1, String string2) {

        WebElement element1;
        WebElement element2;

        if (string1.equals("Our Services")) {
            element1 = Driver.get().findElement(By.xpath("//ul[@id='menu-main-menu-eng-1']//span[@class='menu-text'][normalize-space()='" + string1 + "']"));
            element2 = Driver.get().findElement(By.xpath("//ul[@id='menu-main-menu-eng-1']//span[contains(text(),'" + string2 + "')]"));

            hoverAndClickButton(element1, element2);
        }
    }

    public void clickButtonUnderSide(WebElement element) {
        BrowserUtilities.scrollToElement(element);
        BrowserUtilities.explicitlyWaitVisible(element);
        element.click();
    }

    public void verifyPageLowerSide(WebElement element) {
        BrowserUtilities.scrollToElement(element);
        BrowserUtilities.explicitlyWaitVisible(element);
        Assert.assertTrue(element.isDisplayed());
    }

    public void verifyURLInTheNewTab(String url) {
        BrowserUtilities.switchToTab(1);
        System.out.println(BrowserUtilities.getURL());
        Assert.assertEquals(url, BrowserUtilities.getURL());
        Driver.get().close();
        BrowserUtilities.switchToTab(0);
    }

    public void scrollUpToTopOfPage() {
        WebElement element = Driver.get().findElement(By.tagName("header"));

        JavascriptExecutor js = (JavascriptExecutor) Driver.get();
        js.executeScript("arguments[0].scrollIntoView();", element);
    }


    public void selectDropDown(WebElement element, String VisibleText){

        Select options=new Select(element);
        options.selectByVisibleText(VisibleText);

    }

    public byte[] downloadFileFromS3Bucket(String s3key) throws IOException {
        S3Object object = s3client.getObject(new GetObjectRequest("azerbaijan-private", s3key));
        S3ObjectInputStream inputStream = object.getObjectContent();
        byte[] content = new byte[0];
        content = IOUtils.toByteArray(inputStream);
            object.close();
        return content;
    }
    public void initializeAmazon() {
        AWSCredentials credentials = new BasicAWSCredentials(ConfigReader.get("AwsAccessKey"), ConfigReader.get("AwsSecretKey"));

        this.s3client = AmazonS3ClientBuilder
                .standard()
                .withRegion("eu-central-1")
                .withForceGlobalBucketAccessEnabled(true)
                .withCredentials(new AWSStaticCredentialsProvider(credentials))
                .build();
    }



    public String downloadFile(String s3key) throws IOException {

        BrowserUtilities.staticWait(3);
        initializeAmazon();

        String path=System.getProperty("user.dir") + File.separator+"src"+File.separator+"test"+File.separator+"resources"
                +File.separator+"files"+File.separator+s3key;

        File destFile = new File(path);

        FileUtils.writeByteArrayToFile(destFile, downloadFileFromS3Bucket(s3key)); //indirilecek
        System.out.println("indirilen dosya yolu : "+path);
        return path;
    }

    public String uploadToS3(InputStream data, Long length) {
        MessageDigest salt;
        initializeAmazon();
        try {
            salt = MessageDigest.getInstance("SHA-256");
            salt.update(UUID.randomUUID().toString().getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("message digest error for s3 key generate!");
        }

        String s3key = bytesToHex(salt.digest());
        ObjectMetadata objectMetadata = new ObjectMetadata();
        objectMetadata.setContentLength(length);
        s3client.putObject(new PutObjectRequest("azerbaijan-private", s3key, data, objectMetadata));
        return s3key;
    }

    public String uploadCommedSheetToS3(InputStream data, Long length, String s3keyDataName) {

        initializeAmazon();


        if(s3keyDataName.contains("\\"))
        {
            String[] parts = s3keyDataName.split("\\\\");
            s3keyDataName=parts[parts.length-1];
        }
            String s3key = s3keyDataName;


        if (s3key.contains("/")) {
            String[] parts = s3key.split("/");
            s3key = parts[parts.length - 1];
        }
        s3key = s3keyDataName;



        System.out.println("---------------------------------------------------------");
        System.out.println("---------------------------------------------------------");
        System.out.println(s3key);
        System.out.println("---------------------------------------------------------");
        ObjectMetadata objectMetadata = new ObjectMetadata();
        objectMetadata.setContentLength(length);
        s3client.putObject(new PutObjectRequest("azerbaijan-private", s3key, data, objectMetadata));
        return s3key;


    }




    public String uploadToScreenShootS3(InputStream data, Long length) {
        MessageDigest salt;
        initializeAmazon();
        try {
            salt = MessageDigest.getInstance("SHA-256");
            salt.update(UUID.randomUUID().toString().getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("message digest error for s3 key generate!");
        }

        String s3key = bytesToHex(salt.digest());
        s3key = s3key+".png";
        ObjectMetadata objectMetadata = new ObjectMetadata();
        objectMetadata.setContentLength(length);
        s3client.putObject(new PutObjectRequest("azerbaijan-private", s3key, data, objectMetadata));
        return s3key;
    }


    public String uploadToScreenShootIncominInvoice(InputStream data, Long length, String registrationName) {
        MessageDigest salt;
        initializeAmazon();


        String s3key = registrationName;
        s3key = s3key+".png";
        ObjectMetadata objectMetadata = new ObjectMetadata();
        objectMetadata.setContentLength(length);
        s3client.putObject(new PutObjectRequest("azerbaijan-private", s3key, data, objectMetadata));
        return s3key;
    }
    private static String bytesToHex(byte[] hashInBytes) {

        StringBuilder sb = new StringBuilder();
        for (byte b : hashInBytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();

    }
    //deneme adımı silinecek

}
