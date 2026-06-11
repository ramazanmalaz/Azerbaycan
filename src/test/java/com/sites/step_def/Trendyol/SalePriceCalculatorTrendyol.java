package com.sites.step_def.Trendyol;


import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

public class SalePriceCalculatorTrendyol {

    // Para: 2 hane
    private static final int MONEY_SCALE = 2;
    private static final RoundingMode MONEY_ROUND = RoundingMode.HALF_UP;

    // Ara hesaplarda hassasiyet
    private static final MathContext MC = new MathContext(18, RoundingMode.HALF_UP);

    // Barkod -> komisyon oranı (örn 0.15)
    private final Map<String, BigDecimal> commissionRateByBarcode = new HashMap<>();

    // Sabitler (ileride değiştirilebilir)
    private final BigDecimal serviceFeeInclusive; // Hizmet bedeli (KDV dahil) örn 10.19
    private final BigDecimal vatRate;             // KDV oranı örn 0.20
    private final BigDecimal stopajRate;          // Stopaj oranı örn 0.01 (KDV hariç satışın %1'i)

    // Kargo kademeleri (değiştirilebilir)
    private final BigDecimal cargoThreshold1; // 2500
    private final BigDecimal cargoThreshold2; // 5000
    private final BigDecimal cargoCost1;      // 100
    private final BigDecimal cargoCost2;      // 150
    private final BigDecimal cargoCost3;      // 150 (şimdilik)

    // Hedef kar oranı (siteye göre: Kar / Alış)
    private final BigDecimal targetProfitRateOnPurchase; // örn 0.10

    public SalePriceCalculatorTrendyol(
            double serviceFeeInclusive,
            double vatRate,
            double stopajRate,
            double targetProfitRateOnPurchase,
            double cargoThreshold1,
            double cargoThreshold2,
            double cargoCost1,
            double cargoCost2,
            double cargoCost3
    ) {
        this.serviceFeeInclusive = BigDecimal.valueOf(serviceFeeInclusive);
        this.vatRate = BigDecimal.valueOf(vatRate);
        this.stopajRate = BigDecimal.valueOf(stopajRate);
        this.targetProfitRateOnPurchase = BigDecimal.valueOf(targetProfitRateOnPurchase);

        this.cargoThreshold1 = BigDecimal.valueOf(cargoThreshold1);
        this.cargoThreshold2 = BigDecimal.valueOf(cargoThreshold2);
        this.cargoCost1 = BigDecimal.valueOf(cargoCost1);
        this.cargoCost2 = BigDecimal.valueOf(cargoCost2);
        this.cargoCost3 = BigDecimal.valueOf(cargoCost3);

        validateConfig();
    }

    // Excel’deki barkod->komisyon oranı sütunu gibi
    public void putCommissionRate(String barcode, double commissionRate) {
        if (barcode == null || barcode.isBlank()) throw new IllegalArgumentException("Barkod boş olamaz");
        BigDecimal r = BigDecimal.valueOf(commissionRate);
        if (r.compareTo(BigDecimal.ZERO) < 0 || r.compareTo(BigDecimal.ONE) >= 0)
            throw new IllegalArgumentException("Komisyon oranı 0-1 arası olmalı. Girilen=" + commissionRate);

        commissionRateByBarcode.put(barcode, r);
    }

    /**
     * ✅ İSTEDİĞİN: Alış fiyatını ver -> barkoda göre komisyon oranıyla -> satış fiyatını bul.
     * Bu hesap Trendyol hesaplayıcıdaki doğrulanmış mantığa göre yapılır:
     *
     * - Komisyon = r * satış (satış KDV dahil)
     * - Stopaj = %1 * (satışın KDV hariç kısmı) = stopajRate * (satış / (1+KDV))
     * - Ödenecek KDV = KDVpay(satış) - [KDVpay(alış)+KDVpay(kargo)+KDVpay(komisyon)+KDVpay(hizmet)]
     * - Kar = satış - alış - komisyon - hizmet - kargo - stopaj - ödenecekKDV
     * - Hedef: Kar = (hedefOran) * alış   (site “Kar Oranı” böyle)
     */
    public BigDecimal calculateSalePrice(String barcode, double purchasePriceInclusive) {
        BigDecimal p = BigDecimal.valueOf(purchasePriceInclusive);
        if (p.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Alış fiyatı > 0 olmalı");

        BigDecimal r = commissionRateByBarcode.get(barcode);
        if (r == null) throw new IllegalArgumentException("Bu barkod için komisyon oranı yok: " + barcode);

        BigDecimal k = calculateCargoCost(p);

        BigDecimal one = BigDecimal.ONE;

        // alpha = KDV/(1+KDV)  => KDV dahil tutarın içindeki KDV pay katsayısı
        BigDecimal alpha = vatRate.divide(one.add(vatRate, MC), MC);
        BigDecimal oneMinusAlpha = one.subtract(alpha, MC);

        // beta = stopajRate/(1+KDV) çünkü stopaj: stopajRate * (satış/(1+KDV))
        BigDecimal beta = stopajRate.divide(one.add(vatRate, MC), MC);

        // Profit hedefi: marj * alış
        BigDecimal profitTarget = targetProfitRateOnPurchase.multiply(p, MC);

        // Formül:
        // s = [ profitTarget + (p+f+k)*(1-alpha) ] / [ (1-r)*(1-alpha) - beta ]
        BigDecimal numerator = profitTarget
                .add(p.add(serviceFeeInclusive, MC).add(k, MC).multiply(oneMinusAlpha, MC), MC);

        BigDecimal denominator = (one.subtract(r, MC).multiply(oneMinusAlpha, MC))
                .subtract(beta, MC);

        if (denominator.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("Satış fiyatı hesaplanamaz (payda<=0). Komisyon/KDV/stopaj/marj uyumsuz.");
        }

        BigDecimal s = numerator.divide(denominator, MC);
        return s.setScale(MONEY_SCALE, MONEY_ROUND);
    }

    // Kargo kademesi (değiştirilebilir)
    private BigDecimal calculateCargoCost(BigDecimal purchasePrice) {
        if (purchasePrice.compareTo(cargoThreshold1) <= 0) return cargoCost1;
        if (purchasePrice.compareTo(cargoThreshold2) <= 0) return cargoCost2;
        return cargoCost3;
    }

    /**
     * Debug: İstersen hesaplanan satış fiyatının Trendyol ekranı gibi kalemlerini döker.
     * (Test etmek için çok işe yarar.)
     */
    public Breakdown breakdown(String barcode, double purchasePriceInclusive, double salePriceInclusive) {
        BigDecimal p = BigDecimal.valueOf(purchasePriceInclusive);
        BigDecimal s = BigDecimal.valueOf(salePriceInclusive);

        BigDecimal r = commissionRateByBarcode.get(barcode);
        if (r == null) throw new IllegalArgumentException("Komisyon oranı yok: " + barcode);

        BigDecimal k = calculateCargoCost(p);

        BigDecimal one = BigDecimal.ONE;
        BigDecimal alpha = vatRate.divide(one.add(vatRate, MC), MC);

        BigDecimal commission = s.multiply(r, MC);

        // KDV payları (site mantığı)
        BigDecimal vatFromSale = s.multiply(alpha, MC);
        BigDecimal vatFromPurchase = p.multiply(alpha, MC);
        BigDecimal vatFromCargo = k.multiply(alpha, MC);
        BigDecimal vatFromCommission = commission.multiply(alpha, MC);
        BigDecimal vatFromService = serviceFeeInclusive.multiply(alpha, MC);

        BigDecimal payableVat = vatFromSale
                .subtract(vatFromPurchase, MC)
                .subtract(vatFromCargo, MC)
                .subtract(vatFromCommission, MC)
                .subtract(vatFromService, MC);

        // Stopaj = %1 * (satışın KDV hariç kısmı)
        BigDecimal stopaj = stopajRate.multiply(s.divide(one.add(vatRate, MC), MC), MC);

        BigDecimal profit = s
                .subtract(p, MC)
                .subtract(commission, MC)
                .subtract(serviceFeeInclusive, MC)
                .subtract(k, MC)
                .subtract(stopaj, MC)
                .subtract(payableVat, MC);

        BigDecimal profitRate = profit.divide(p, MC);

        return new Breakdown(
                s.setScale(MONEY_SCALE, MONEY_ROUND),
                commission.setScale(MONEY_SCALE, MONEY_ROUND),
                serviceFeeInclusive.setScale(MONEY_SCALE, MONEY_ROUND),
                stopaj.setScale(MONEY_SCALE, MONEY_ROUND),
                payableVat.setScale(MONEY_SCALE, MONEY_ROUND),
                profit.setScale(MONEY_SCALE, MONEY_ROUND),
                profitRate
        );
    }

    public static class Breakdown {
        public final BigDecimal sale;
        public final BigDecimal commission;
        public final BigDecimal serviceFee;
        public final BigDecimal stopaj;
        public final BigDecimal payableVat;
        public final BigDecimal profit;
        public final BigDecimal profitRateOnPurchase; // kar/alış

        public Breakdown(BigDecimal sale, BigDecimal commission, BigDecimal serviceFee,
                         BigDecimal stopaj, BigDecimal payableVat, BigDecimal profit,
                         BigDecimal profitRateOnPurchase) {
            this.sale = sale;
            this.commission = commission;
            this.serviceFee = serviceFee;
            this.stopaj = stopaj;
            this.payableVat = payableVat;
            this.profit = profit;
            this.profitRateOnPurchase = profitRateOnPurchase;
        }
    }

    private void validateConfig() {
        checkRate("vatRate", vatRate);
        checkRate("stopajRate", stopajRate);
        checkRate("targetProfitRateOnPurchase", targetProfitRateOnPurchase);

        if (serviceFeeInclusive.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Hizmet bedeli negatif olamaz");

        if (cargoThreshold1.compareTo(BigDecimal.ZERO) <= 0 || cargoThreshold2.compareTo(cargoThreshold1) <= 0)
            throw new IllegalArgumentException("Kargo eşikleri hatalı");

        if (cargoCost1.compareTo(BigDecimal.ZERO) < 0 || cargoCost2.compareTo(BigDecimal.ZERO) < 0 || cargoCost3.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Kargo bedelleri negatif olamaz");
    }

    private void checkRate(String name, BigDecimal rate) {
        if (rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(BigDecimal.ONE) >= 0)
            throw new IllegalArgumentException(name + " 0-1 arası olmalı. Girilen=" + rate);
    }

    // --- Hızlı doğrulama (gönderdiğin 1552 örneğine çok yakın sonuç verir) ---
    public static void main(String[] args) {
        // Sitedeki sabitler:
        // Hizmet=10.19, KDV=0.20, Stopaj=0.01 (KDV hariç satışın %1'i), hedef kar oranı=0.10 (kar/alış)
        SalePriceCalculatorTrendyol calc = new SalePriceCalculatorTrendyol(
                10.19,
                0.20,
                0.01,
                0.05,
                2500, 5000,
                100, 150, 250
        );

        // Görselde komisyon %15
        calc.putCommissionRate("BARKOD1", 0.15);

        BigDecimal sale = calc.calculateSalePrice("BARKOD1", 200.00);
        System.out.println("Hesaplanan Satış: " + sale);

        Breakdown b = calc.breakdown("BARKOD1", 200.00, sale.doubleValue());
        System.out.println("Komisyon: " + b.commission);
        System.out.println("Hizmet  : " + b.serviceFee);
        System.out.println("Stopaj  : " + b.stopaj);
        System.out.println("KDV     : " + b.payableVat);
        System.out.println("Kar     : " + b.profit);
        System.out.println("Kar/Alış: " + b.profitRateOnPurchase.multiply(BigDecimal.valueOf(100)) + "%");
    }
}



