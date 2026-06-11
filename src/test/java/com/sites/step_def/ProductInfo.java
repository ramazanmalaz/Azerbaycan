package com.sites.step_def;

public class ProductInfo {
        private String barkod;
        private String label;
        private double buyingPrice;
        private int stockAmount;

        private String currency; // Manuel girilecek bayi/şube ismi

        public ProductInfo(String barkod, String label, double buyingPrice, int stockAmount, String currency) {
            this.barkod = barkod;
            this.label = label;
            this.buyingPrice = buyingPrice;
            this.stockAmount = stockAmount;
            this.currency = currency;
        }

        public String getBarkod() { return barkod; }
        public String getLabel() { return label; }
        public double getBuyingPrice() { return buyingPrice; }
        public int getStockAmount() { return stockAmount; }
        public String getcurrency() { return currency; }

}
