package com.sites.utilities;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Entities;

import com.itextpdf.text.pdf.BaseFont;
import org.xhtmlrenderer.layout.SharedContext;
import org.xhtmlrenderer.pdf.ITextFontResolver;
import org.xhtmlrenderer.pdf.ITextRenderer;
import java.io.OutputStream;
import java.nio.file.FileSystems;

import org.junit.Assert;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.*;

import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public class BrowserUtilities {

    public static void forward() {
        Driver.get().navigate().forward();
    }

    public static void back() {
        Driver.get().navigate().back();
    }

    public static void explicitlyWaitVisible(WebElement element) {
        WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(45));
        wait.until(ExpectedConditions.visibilityOf(element));
    }
    public static void explicitlyWaitVisible60sn(WebElement element) {
        WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(60));
        wait.until(ExpectedConditions.visibilityOf(element));
    }


    public static void explicitlyWaitVisible2Minute(WebElement element) {
        WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(120));
        wait.until(ExpectedConditions.visibilityOf(element));
    }

    public static String getElementValue(WebElement element) {
        String value = element.getAttribute("value");

        // Eğer value boşsa, elementin text'ini döndür
        if (value == null || value.isEmpty()) {
            value = element.getText();
        }

        return value;
    }

    public static void explicitlyWaitClickable(WebElement element) {
        WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(40));
        wait.until(ExpectedConditions.elementToBeClickable(element));
    }
    public static void doubleClckMethod(WebElement element) {
        Actions actions = new Actions(Driver.get());
        actions.doubleClick(element).perform();
    }

//    public static void explicitlyWaitVisible2Minute(WebElement element) {
//        WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(120));
//        wait.until(ExpectedConditions.visibilityOf(element));
//    }



    public static void actionClickMethod(WebElement element) {
        Actions actions = new Actions(Driver.get());
        actions.click(element).perform();
    }

    public static void loadingPageNone( WebElement element){
        WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(60));
        wait.until(ExpectedConditions.attributeToBe(element, "style", "display: none;"));

    }


    public static String getURL() {
        return Driver.get().getCurrentUrl();
    }

    public static void fluentWait(WebElement element) {
        Wait<WebDriver> wait = new FluentWait<>(Driver.get())
                .withTimeout(Duration.ofSeconds(15))
                .pollingEvery(Duration.ofSeconds(3))
                .withMessage("Ignore Exception")
                .ignoring(NoSuchElementException.class);

        String locator = element.toString();
        locator = locator.substring(locator.indexOf("xpath") + 7, locator.lastIndexOf("]"));

        WebElement waitedElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(locator)));
    }

    public static void checkUrl(String checkingString) {
        Assert.assertTrue(getURL().toLowerCase().contains(checkingString));
    }

    public static void checkUrlInNewTab(String checkingString) {
        switchToTab(1);
        checkUrl(checkingString);
        Driver.get().close();
        switchToTab(0);
    }

    public static void scrollToElement(WebElement element) {
        ((JavascriptExecutor) Driver.get()).executeScript("arguments[0].scrollIntoView(true);", element);
        JavascriptExecutor jse = (JavascriptExecutor) Driver.get();
        jse.executeScript("window.scrollBy(0,-100)");



    }

    public static void clickButtonWithJS(WebElement element) {
        JavascriptExecutor executor = (JavascriptExecutor) Driver.get();
        executor.executeScript("arguments[0].click();", element);
    }

    public static void scrollAndClickButtonWithJS(WebElement element) {
        ((JavascriptExecutor) Driver.get()).executeScript("arguments[0].scrollIntoView(true);", element);
        ((JavascriptExecutor) Driver.get()).executeScript("arguments[0].click();", element);
    }

    public static void hover(WebElement element) {
        Actions action = new Actions(Driver.get());
        action.moveToElement(element).pause(200).build().perform();
    }

    public static void waitForNewWindow() {
        try {
            WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(4));
//            wait.until(ExpectedConditions.numberOfWindowsToBe(2));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void switchToTab(int index) {
        try {
//            waitForNewWindow();
            Set<String> windowHandles = Driver.get().getWindowHandles();
            ArrayList<String> allTabs = new ArrayList<>(windowHandles);
            Driver.get().switchTo().window(allTabs.get(index));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void switchToNextTab() {
        Driver.get().switchTo().newWindow(WindowType.TAB);
    }

    public static void switchToNextWindow() {
        Driver.get().switchTo().newWindow(WindowType.WINDOW);
    }

    public static void staticWait(int seconds) {
        try {
            seconds=seconds*1000;
            Thread.sleep(seconds);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static void explicitlyWaitVisibleHomepage(WebElement element) {
        WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(300));
        wait.until(ExpectedConditions.visibilityOf(element));
    }


    public static void enterText(WebElement element, String text) {
        element.clear();
        element.sendKeys(text);
    }

    public static void selectByValue(WebElement element, String value) {
        Select select = new Select(element);
        select.selectByValue(value);
    }


    public static void refresh() {
        Driver.get().navigate().refresh();
    }

    public static void scrollUntilDisplayWithJS(WebElement element) {
        ((JavascriptExecutor) Driver.get()).executeScript("arguments[0].scrollIntoView(true);", element);

    }

    public static void switchIframe(int number) {
        Driver.get().switchTo().frame(number);
    }

    public static void switchHome() {
        Driver.get().switchTo().defaultContent();
    }

    public static void switchIframe(String name) {
        Driver.get().switchTo().frame(name);
    }

    public static void switchIframe(WebElement element) {
        Driver.get().switchTo().frame(element);
    }


    public static void switchMainPageFromIframe() {
        Driver.get().switchTo().defaultContent();

    }

    public static void alertAcceptMethod() {
        Alert alert = Driver.get().switchTo().alert();
        alert.accept();
    }


    public static void clickAndSwitchWindow(WebElement element){
        String mainWindowHandle = Driver.get().getWindowHandle();

        // Ana sayfadaki bir elemente tıkla ve yeni sekme açılmasını bekle

       BrowserUtilities.clickButtonWithJS(element);

        WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(10)); // 10 saniyeye kadar bekleyecek
        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        // Tüm sekmelerin tanımlanması
        Set<String> allWindowHandles = Driver.get().getWindowHandles();

        // Yeni sekmenin handle'ını bul
        String newTabHandle = "";
        for (String handle : allWindowHandles) {
            if (!handle.equals(mainWindowHandle)) {
                newTabHandle = handle;
            }
        }
        Driver.get().switchTo().window(newTabHandle);
        // Yeni sekme üzerine geç

    }

    public static void switchToWindowclosedOld(String WindowHandle) throws InterruptedException {
        Thread.sleep(1);
        Driver.get().close();
        Thread.sleep(1);
        Driver.get().switchTo().window(WindowHandle);
    }

    public static boolean isElementClickable(WebElement element) {
        try {
            // Elementin tıklanabilir olmasını bekleyen bir WebDriverWait oluştur
            WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(10));
            wait.until(ExpectedConditions.elementToBeClickable(element));

            // Eğer element tıklanabilirse true döndür
            return true;
        } catch (Exception e) {
            // Eğer beklenen süre içinde tıklanabilir olmazsa veya bulunamazsa false döndür
            return false;
        }
    }





    public static boolean savepdf(String name) throws AWTException, InterruptedException {
        // İçerideki belgeyi PDF olarak kaydetme (örnek)

        Boolean testNewStepCheck=false;

        String filename = name+".pdf";

        String downloadDirectory = System.getProperty("user.dir")+File.separator+"src"+File.separator+"test"+
                File.separator+"resources"+File.separator+"files"+File.separator+"GelenFaturaPDF"+File.separator+filename;

        String filename1="abc";


        JavascriptExecutor jsExecutor = (JavascriptExecutor) Driver.get();
//        jsExecutor.executeScript("document.title = arguments[0]; filename1");


        File file = new File(downloadDirectory);

        System.out.println(" Dosya sistemde mevcut mu : "+file.exists());

        // Check if both the directory and the file already exist
        if (!file.exists()) {

            // Create a new Robot instance
            Robot robot = new Robot();
//            jsExecutor.executeScript("document.title = arguments[0];", filename1);

//            JavascriptExecutor jsExecutor = (JavascriptExecutor) Driver.get();
            jsExecutor.executeScript("window.print();");


            robot.keyPress(KeyEvent.VK_ENTER);
            robot.keyRelease(KeyEvent.VK_ENTER);
            //  Metni copy paste yap
            try {
                TimeUnit.SECONDS.sleep(1);
                // Set the text to be copied to the clipboard

                //Required for Clipboard Class
                StringSelection stringSelection = new StringSelection(downloadDirectory);
                Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                clipboard.setContents(stringSelection, null);

                // Use the Robot to paste the text
                robot.keyPress(KeyEvent.VK_CONTROL);
                robot.keyPress(KeyEvent.VK_V);
                robot.keyRelease(KeyEvent.VK_V);
                robot.keyRelease(KeyEvent.VK_CONTROL);

            } catch (Exception e) {
                e.printStackTrace();
                TimeUnit.SECONDS.sleep(1);
            }

            TimeUnit.SECONDS.sleep(1);
            robot.keyPress(KeyEvent.VK_ENTER);
            robot.keyRelease(KeyEvent.VK_ENTER);
            TimeUnit.SECONDS.sleep(1);
            System.err.println("Dosya indirildi");
        }else {
            testNewStepCheck=true;
            System.err.println("Dosya daha once indirilmis. Sistemde Mevcut");
        }
        return testNewStepCheck;
    }




    public static boolean checkDownloadPdf(String name){
        Boolean testNewStepCheck=false;

        String filename = name+".pdf";

        String downloadDirectory = System.getProperty("user.dir")+File.separator+"src"+File.separator+"test"+
                File.separator+"resources"+File.separator+"files"+File.separator+"GelenFaturaPDF"+File.separator+filename;






        File file = new File(downloadDirectory);

        System.out.println(" Dosya sistemde mevcut mu : "+file.exists());

        return file.exists();
    }



    public static void waitUntilPageLoaded() {
        WebDriverWait wait = new WebDriverWait(Driver.get(), Duration.ofSeconds(30));

        ExpectedCondition<Boolean> pageLoadCondition = new ExpectedCondition<Boolean>() {
            public Boolean apply(WebDriver driver) {
                return ((JavascriptExecutor) Driver.get()).executeScript("return document.readyState").equals("complete");
            }
        };

        wait.until(pageLoadCondition);
    }



    public static void testStep(String Path){
        String htmlContent = Driver.get().findElement(By.tagName("html")).getAttribute("innerHTML");
        htmlContent = htmlContent.replace("<div class=\"mt-3\" style=\"height: 4px; border-top: 1px solid black\"></div>", "<br><br><br><br><br><br><br><br><br><div class=\"mt-3\" style=\"height: 4px; border-top: 1px solid black\"></div>");
     // Sayfa kenar boşluklarını ayarlayan CSS stil etiketi ekle
        htmlContent = "<style type=\"text/css\"> @page { size: auto; margin: 20mm; } </style>" + htmlContent;

//        System.out.println(htmlContent);

        Document doc = Jsoup.parse(htmlContent);

        doc.outputSettings().syntax(Document.OutputSettings.Syntax.xml);
        doc.outputSettings().escapeMode(Entities.EscapeMode.xhtml);

        String pdfFilePath = Path;
        try (OutputStream os = new FileOutputStream(pdfFilePath)) {
            ITextRenderer renderer = new ITextRenderer();

            renderer.setDocumentFromString(doc.html());

            // Enable font embedding
            ITextFontResolver fontResolver = renderer.getFontResolver();
            String path = "src/test/resources/files/" + "times.ttf";
            fontResolver.addFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            SharedContext cntxt = renderer.getSharedContext();
            cntxt.setPrint(true);
            cntxt.setInteractive(false);
            String baseUrl = FileSystems.getDefault().getPath("/home/demo/Documents/html2pdf")
                    .toUri().toURL().toString();
            renderer.setDocumentFromString(doc.html(), baseUrl);
            renderer.layout();
            renderer.createPDF(os);
            System.out.println("pdf convert html process done");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


//    public static void testStep2(String Path){
//
//        String htmlContent = Driver.get().findElement(By.tagName("html")).getAttribute("innerHTML");
//        htmlContent = htmlContent.replace("<div class=\"mt-3\" style=\"height: 4px; border-top: 1px solid black\"></div>", "<br><br><br><br><br><br><br><br><br><div class=\"mt-3\" style=\"height: 4px; border-top: 1px solid black\"></div>");
//
//        System.out.println(htmlContent);
//
//        Document doc = Jsoup.parse(htmlContent);
//
//        doc.outputSettings().syntax(Document.OutputSettings.Syntax.xml);
//        doc.outputSettings().escapeMode(Entities.EscapeMode.xhtml);
//
//        String pdfFilePath = Path;
//        try (OutputStream os = new FileOutputStream(pdfFilePath)) {
//            ITextRenderer renderer = new ITextRenderer();
//
//            renderer.setDocumentFromString(doc.html());
//
//            // Enable font embedding
//            ITextFontResolver fontResolver = renderer.getFontResolver();
//            fontResolver.addFont("times.ttf", BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
//            SharedContext cntxt = renderer.getSharedContext();
//
//            cntxt.
//                    setMargins(1, 1, 1, 1); // Fix: Use setMargins instead of setMargin
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }


}