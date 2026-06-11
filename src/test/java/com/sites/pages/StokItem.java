package com.sites.pages;





import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

    @XmlType(propOrder = {
            "stokKodu", "stokAdi", "stokAdi2", "marka",
            "miktar", "fiyat", "skFiyat", "kurKodu"
    })
    public class StokItem {
        private String stokKodu;
        private String stokAdi;
        private String stokAdi2;
        private String marka;
        private int miktar;
        private double fiyat;
        private double skFiyat;
        private String kurKodu;

        public StokItem() {} // JAXB için zorunlu

        public StokItem(String stokKodu, String stokAdi, String stokAdi2, String marka,
                        int miktar, double fiyat, double skFiyat, String kurKodu) {
            this.stokKodu = stokKodu;
            this.stokAdi = stokAdi;
            this.stokAdi2 = stokAdi2;
            this.marka = marka;
            this.miktar = miktar;
            this.fiyat = fiyat;
            this.skFiyat = skFiyat;
            this.kurKodu = kurKodu;
        }

        @XmlElement
        public String getStokKodu() { return stokKodu; }
        public void setStokKodu(String stokKodu) { this.stokKodu = stokKodu; }

        @XmlElement
        public String getStokAdi() { return stokAdi; }
        public void setStokAdi(String stokAdi) { this.stokAdi = stokAdi; }

        @XmlElement
        public String getStokAdi2() { return stokAdi2; }
        public void setStokAdi2(String stokAdi2) { this.stokAdi2 = stokAdi2; }

        @XmlElement
        public String getMarka() { return marka; }
        public void setMarka(String marka) { this.marka = marka; }

        @XmlElement
        public int getMiktar() { return miktar; }
        public void setMiktar(int miktar) { this.miktar = miktar; }

        @XmlElement
        public double getFiyat() { return fiyat; }
        public void setFiyat(double fiyat) { this.fiyat = fiyat; }

        @XmlElement
        public double getSkFiyat() { return skFiyat; }
        public void setSkFiyat(double skFiyat) { this.skFiyat = skFiyat; }

        @XmlElement
        public String getKurKodu() { return kurKodu; }
        public void setKurKodu(String kurKodu) { this.kurKodu = kurKodu; }
    }


