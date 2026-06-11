package com.sites.step_def.TeknookXml;


/**
 * XML'de kullanmak istediğimiz alanları temsil eden basit bir POJO.
 * Her alanı String tutuyoruz; Excel'den okurken format derdi yaşamayalım diye.
 */
public class Product {

    public String stockCode;
    public String label;
    public String status;
    public String brand;
    public String brandId;
    public String barcode;
    public String mainCategory;
    public String category;
    public String subCategory;
    public String buyingPrice;   // master Excel'den: "Alış Fiyatı" veya "Buying Price"
    public String price1;        // tedarikçi fiyatı
    public String tax;
    public String currencyAbbr;
    public String stockAmount;
    public String stockType;
    public String warranty;
    public String picture1Path;
    public String picture2Path;
    public String picture3Path;
    public String picture4Path;
    public String dm3;
    public String details;
}