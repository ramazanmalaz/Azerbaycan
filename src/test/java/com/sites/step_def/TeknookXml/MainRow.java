package com.sites.step_def.TeknookXml;



/**
 * EnDusukFiyatlar_TamListe (2).xlsx içindeki her satırı temsil eder.
 * Yani "hangi barkod, hangi tedarikçiden, hangi alış fiyatıyla gelecek" bilgisini taşır.
 */
public class MainRow {

    private final String stockCode;     // "Stock Code" kolonu (normalize edilmiş: baştaki '.' atılmış)
    private final String label;         // "Label"
    private final String sourceFile;    // "Source File" (ör: Kadioglu_..., Oksit_...)
    private final String buyingPrice;   // "Alış Fiyatı" (veya gerekirse "Buying Price")
    private final String stockAmount;   // "Stock Amount"

    public MainRow(String stockCode,
                   String label,
                   String sourceFile,
                   String buyingPrice,
                   String stockAmount) {
        this.stockCode = stockCode;
        this.label = label;
        this.sourceFile = sourceFile;
        this.buyingPrice = buyingPrice;
        this.stockAmount = stockAmount;
    }

    public String getStockCode() {
        return stockCode;
    }

    public String getLabel() {
        return label;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    public String getBuyingPrice() {
        return buyingPrice;
    }

    public String getStockAmount() {
        return stockAmount;
    }
}

