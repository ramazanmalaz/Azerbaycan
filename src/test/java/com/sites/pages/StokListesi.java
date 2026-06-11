package com.sites.pages;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.util.List;

@XmlRootElement(name = "stoklar")
public class StokListesi {

    private List<StokItem> stokListesi;

    @XmlElement(name = "stok")
    public List<StokItem> getStokListesi() {
        return stokListesi;
    }

    public void setStokListesi(List<StokItem> stokListesi) {
        this.stokListesi = stokListesi;
    }
}
