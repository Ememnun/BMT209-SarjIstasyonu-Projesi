package model;

import exception.SoketUygunDegilException;

/**
 * Yuk tasimaciligi amacli kullanilan elektrikli ticari araclari temsil eden alt sinif.
 * Kalitim Zinciri (Seviye 3): Arac -> ElektrikliArac -> ElektrikliTicariArac
 */
public class ElektrikliTicariArac extends ElektrikliArac {
    private double yukKapasitesi;

    /**
     * Varsayilan %15 sarj ve 1500 kg yuk kapasitesi ile ticari arac olusturan yapici metot.
     *
     * @param plaka             Aracin plakasi
     * @param bataryaKapasitesi Batarya kapasitesi (kWh)
     */
    public ElektrikliTicariArac(String plaka, double bataryaKapasitesi) {
        this(plaka, bataryaKapasitesi, 15.0, 1500.0);
    }

    /**
     * Tum ozellikleri belirterek elektrikli ticari arac olusturan yapici metot.
     *
     * @param plaka             Aracin plakasi
     * @param bataryaKapasitesi Batarya kapasitesi (kWh)
     * @param sarjYuzdesi       Mevcut sarj yuzdesi
     * @param yukKapasitesi     Maksimum yuk tasima kapasitesi (kg)
     */
    public ElektrikliTicariArac(String plaka, double bataryaKapasitesi, double sarjYuzdesi, double yukKapasitesi) {
        super(plaka, bataryaKapasitesi, sarjYuzdesi, "CCS2-HighPower");
        setYukKapasitesi(yukKapasitesi);
    }

    /**
     * Aracin maksimum yuk kapasitesini (kg) dondurur.
     *
     * @return Yuk kapasitesi (kg)
     */
    public double getYukKapasitesi() {
        return yukKapasitesi;
    }

    /**
     * Aracin yuk kapasitesini negatiflik kontrolu yaparak gunceller.
     *
     * @param yukKapasitesi Yeni yuk kapasitesi (kg)
     */
    public void setYukKapasitesi(double yukKapasitesi) {
        if (yukKapasitesi < 0) {
            throw new SoketUygunDegilException("Yuk kapasitesi negatif olamaz!");
        }
        this.yukKapasitesi = yukKapasitesi;
    }

    /**
     * Ust siniftaki protected enerji maliyeti metodunu kullanarak ticari araclar
     * icin sarj ucretini hesaplar.
     *
     * @param birimFiyatKw kWh basina elektrik birim fiyati (TL)
     * @return Hesaplanan ticari sarj maliyeti (TL)
     */
    public double ticariSarjMaliyetiHesapla(double birimFiyatKw) {
        double temelMaliyet = temelEnerjiMaliyetiHesapla(birimFiyatKw);
        double ticariEkUcret = (yukKapasitesi > 2000) ? 50.0 : 20.0;
        return temelMaliyet + ticariEkUcret;
    }

    @Override
    public double rejeneratifEnerjiHesapla(double mesafeKm) {
        return mesafeKm * 0.05;
    }

    @Override
    public void ekoModAktifEt() {
        setTuketimKwh100Km(24.0);
        System.out.println(getPlaka() + " icin Ticari Yuk Dengeleme Modu aktif edildi.");
    }

    @Override
    public void sarjEt() {
        double yeniYuzde = Math.min(100.0, getSarjYuzdesi() + 15.0);
        setSarjYuzdesi(yeniYuzde);
        System.out.println(getPlaka() + " (Ticari Arac) yuksek akimla sarj edildi. Guncel sarj: %" + getSarjYuzdesi());
    }

    @Override
    public void durumRaporuVer() {
        System.out.println("[Ticari Arac Raporu] " + toString());
    }

    @Override
    public int kalanSuresiHesapla() {
        return (int) ((100 - getSarjYuzdesi()) * 0.9);
    }

    @Override
    public String toString() {
        return super.toString() + " | Tip: Ticari Arac | Yuk Kapasitesi: " + yukKapasitesi + " kg";
    }
}