package com.sites.step_def;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class SalePriceCalculator {

    // Para hesaplarında genelde 2 hane (kuruş) kullanılır
    private static final int MONEY_SCALE = 2;
    private static final RoundingMode MONEY_ROUND = RoundingMode.HALF_UP;

    // Ara hesaplarda daha hassas olmak için
    private static final MathContext MC = new MathContext(18, RoundingMode.HALF_UP);

    // --- Ayarlanabilir parametreler ---
    private final BigDecimal platformFee;   // f
    private final BigDecimal stopajRate;    // a
    private final BigDecimal vatRate;       // v
    private final BigDecimal profitMargin;  // m

    // Barkod -> komisyon oranı (r)
    private final Map<String, BigDecimal> commissionRateByBarcode = new HashMap<>();

    // Kargo eşikleri ve bedelleri (JSON yok, direkt sayı verilecek)
    private final BigDecimal cargoThreshold1; // örn 2500
    private final BigDecimal cargoThreshold2; // örn 5000
    private final BigDecimal cargoCost1;      // örn 100
    private final BigDecimal cargoCost2;      // örn 150
    private final BigDecimal cargoCost3;      // örn 150 (şimdilik)

    public SalePriceCalculator(
            double platformFee,
            double stopajRate,
            double vatRate,
            double profitMargin,
            double cargoThreshold1,
            double cargoThreshold2,
            double cargoCost1,
            double cargoCost2,
            double cargoCost3
    ) {
        // double alıyoruz ama BigDecimal’a güvenli çevirmek için valueOf kullanıyoruz
        this.platformFee = BigDecimal.valueOf(platformFee);
        this.stopajRate = BigDecimal.valueOf(stopajRate);
        this.vatRate = BigDecimal.valueOf(vatRate);
        this.profitMargin = BigDecimal.valueOf(profitMargin);

        this.cargoThreshold1 = BigDecimal.valueOf(cargoThreshold1);
        this.cargoThreshold2 = BigDecimal.valueOf(cargoThreshold2);
        this.cargoCost1 = BigDecimal.valueOf(cargoCost1);
        this.cargoCost2 = BigDecimal.valueOf(cargoCost2);
        this.cargoCost3 = BigDecimal.valueOf(cargoCost3);

        validateConfig();
    }

    // Barkod-komisyon oranını kodla ekle (Excel’deki sütun gibi düşün)
    public void putCommissionRate(String barcode, double commissionRate) {
        if (barcode == null || barcode.isBlank()) {
            throw new IllegalArgumentException("barcode boş olamaz");
        }
        BigDecimal r = BigDecimal.valueOf(commissionRate);
        if (r.compareTo(BigDecimal.ZERO) < 0 || r.compareTo(BigDecimal.ONE) >= 0) {
            throw new IllegalArgumentException("Komisyon oranı 0 ile 1 arasında olmalı. Girilen: " + commissionRate);
        }
        commissionRateByBarcode.put(barcode, r);
    }

    /**
     * Sadece alış fiyatı ve barkod ver; satış fiyatını hesapla.
     * Sonuç 2 hane (kuruş) döner.
     */
    public BigDecimal calculateSalePrice(String barcode, double purchasePrice) {
        BigDecimal p = BigDecimal.valueOf(purchasePrice);

        if (p.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Alış fiyatı > 0 olmalı. Girilen: " + purchasePrice);
        }

        BigDecimal r = commissionRateByBarcode.get(barcode);
        if (r == null) {
            throw new IllegalArgumentException("Bu barkod için komisyon oranı bulunamadı: " + barcode);
        }

        BigDecimal k = calculateCargoCost(p);

        // Formül:
        // s = (1-v) * (p+f+k) / ( (1-v)*(1-a-r) - m )
        BigDecimal one = BigDecimal.ONE;

        BigDecimal oneMinusV = one.subtract(vatRate, MC);                 // (1 - v)
        BigDecimal oneMinusAminusR = one.subtract(stopajRate, MC).subtract(r, MC); // (1 - a - r)

        BigDecimal numerator = oneMinusV.multiply(p.add(platformFee, MC).add(k, MC), MC);

        BigDecimal denominator = oneMinusV.multiply(oneMinusAminusR, MC).subtract(profitMargin, MC);

        // Kritik kontrol: payda <= 0 ise bu hedef marjla çözüm yok / anlamsız
        if (denominator.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "Satış fiyatı hesaplanamaz (payda <= 0). " +
                            "Komisyon/stopaj/KDV/marj kombinasyonunu kontrol et. Payda=" + denominator
            );
        }

        BigDecimal s = numerator.divide(denominator, MC);

        // Para formatı: 2 hane
        return s.setScale(MONEY_SCALE, MONEY_ROUND);
    }

    /**
     * İstersen kontrol için tüm kalemleri de hesaplar.
     * Bu sayede “kâr marjı gerçekten %10 mu?” test edebilirsin.
     */
    public Breakdown breakdown(String barcode, double purchasePrice) {
        BigDecimal p = BigDecimal.valueOf(purchasePrice);
        BigDecimal s = calculateSalePrice(barcode, purchasePrice);

        BigDecimal r = commissionRateByBarcode.get(barcode);
        BigDecimal k = calculateCargoCost(p);

        BigDecimal commission = r.multiply(s, MC);
        BigDecimal stopaj = stopajRate.multiply(s, MC);

        BigDecimal vatBase = s
                .subtract(p, MC)
                .subtract(commission, MC)
                .subtract(stopaj, MC)
                .subtract(platformFee, MC)
                .subtract(k, MC);

        BigDecimal vat = vatBase.multiply(vatRate, MC);

        BigDecimal profit = s
                .subtract(p, MC)
                .subtract(commission, MC)
                .subtract(stopaj, MC)
                .subtract(platformFee, MC)
                .subtract(k, MC)
                .subtract(vat, MC);

        BigDecimal margin = profit.divide(s, MC);

        // Hepsini para gibi 2 hane göstermek istersen scale uygula
        return new Breakdown(
                s.setScale(MONEY_SCALE, MONEY_ROUND),
                commission.setScale(MONEY_SCALE, MONEY_ROUND),
                stopaj.setScale(MONEY_SCALE, MONEY_ROUND),
                platformFee.setScale(MONEY_SCALE, MONEY_ROUND),
                k.setScale(MONEY_SCALE, MONEY_ROUND),
                vatBase.setScale(MONEY_SCALE, MONEY_ROUND),
                vat.setScale(MONEY_SCALE, MONEY_ROUND),
                profit.setScale(MONEY_SCALE, MONEY_ROUND),
                margin
        );
    }

    private BigDecimal calculateCargoCost(BigDecimal purchasePrice) {
        // <= 2500 => 100 (senin anlatımın böyleydi)
        if (purchasePrice.compareTo(cargoThreshold1) <= 0) {
            return cargoCost1;
        }
        // (2500, 5000] => 150 (istersen sınırları değiştirebilirsin)
        if (purchasePrice.compareTo(cargoThreshold2) <= 0) {
            return cargoCost2;
        }
        // > 5000
        return cargoCost3;
    }

    private void validateConfig() {
        // Oranların mantıklı olup olmadığını baştan kontrol edelim
        checkRate("stopajRate", stopajRate);
        checkRate("vatRate", vatRate);
        checkRate("profitMargin", profitMargin);

        if (platformFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("platformFee negatif olamaz");
        }

        if (cargoThreshold1.compareTo(BigDecimal.ZERO) <= 0 || cargoThreshold2.compareTo(cargoThreshold1) <= 0) {
            throw new IllegalArgumentException("Kargo eşikleri hatalı (threshold2 > threshold1 > 0 olmalı)");
        }
        if (cargoCost1.compareTo(BigDecimal.ZERO) < 0 ||
                cargoCost2.compareTo(BigDecimal.ZERO) < 0 ||
                cargoCost3.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Kargo bedelleri negatif olamaz");
        }
    }

    private void checkRate(String name, BigDecimal rate) {
        if (rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(BigDecimal.ONE) >= 0) {
            throw new IllegalArgumentException(name + " 0 ile 1 arasında olmalı. Girilen: " + rate);
        }
    }

    // Sonuç dökümü sınıfı
    public static class Breakdown {
        public final BigDecimal salePrice;
        public final BigDecimal commission;
        public final BigDecimal stopaj;
        public final BigDecimal platformFee;
        public final BigDecimal cargo;
        public final BigDecimal vatBase;
        public final BigDecimal vat;
        public final BigDecimal profit;
        public final BigDecimal profitMargin; // profit / sale

        public Breakdown(BigDecimal salePrice, BigDecimal commission, BigDecimal stopaj,
                         BigDecimal platformFee, BigDecimal cargo,
                         BigDecimal vatBase, BigDecimal vat,
                         BigDecimal profit, BigDecimal profitMargin) {
            this.salePrice = salePrice;
            this.commission = commission;
            this.stopaj = stopaj;
            this.platformFee = platformFee;
            this.cargo = cargo;
            this.vatBase = vatBase;
            this.vat = vat;
            this.profit = profit;
            this.profitMargin = profitMargin;
        }
    }

    // Örnek kullanım
    public static void main(String[] args) {
        SalePriceCalculator calc = new SalePriceCalculator(
                10.19, // platformFee
                0.01,  // stopajRate
                0.20,  // vatRate
                0.10,  // profitMargin (%10)
                2500,  // cargoThreshold1
                5000,  // cargoThreshold2
                100,   // cargoCost1
                150,   // cargoCost2
                250    // cargoCost3
        );

        // Barkod komisyon oranları (Excel’deki gibi)
        calc.putCommissionRate("6923172557322", 0.15);

        double purchase = 2400.00;

        BigDecimal sale = calc.calculateSalePrice("6923172557322", purchase);
        System.out.println("Satış Fiyatı: " + sale);

        Breakdown b = calc.breakdown("6923172557322", purchase);
        System.out.println("--- Döküm ---");
        System.out.println("Satış      : " + b.salePrice);
        System.out.println("Komisyon   : " + b.commission);
        System.out.println("Stopaj     : " + b.stopaj);
        System.out.println("Platform   : " + b.platformFee);
        System.out.println("Kargo      : " + b.cargo);
        System.out.println("KDV Matrah : " + b.vatBase);
        System.out.println("KDV        : " + b.vat);
        System.out.println("Kar        : " + b.profit);
        System.out.println("Kar Marjı  : " + b.profitMargin.multiply(BigDecimal.valueOf(100)) + "%");


    }

}
