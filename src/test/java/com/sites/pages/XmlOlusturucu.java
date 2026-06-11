//package com.sites.pages;
//
//import jakarta.xml.bind.JAXBContext;
//import jakarta.xml.bind.Marshaller;
//
//import java.io.File;
//import java.util.ArrayList;
//
//public class XmlOlusturucu {
//
//    public static void yaz(Class<? extends StokListesiManager> stoklar, String dosyaAdi) throws Exception {
//        StokListesi liste = new StokListesi();
//        liste.setStokListesi(new ArrayList<>(stoklar.values()));
//
//        JAXBContext context = JAXBContext.newInstance(StokListesi.class);
//        Marshaller marshaller = context.createMarshaller();
//        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
//
//        marshaller.marshal(liste, new File(dosyaAdi));
//    }
//
//}
