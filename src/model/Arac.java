package model;

import exception.SoketUygunDegilException;

/**
 * Sistemdeki tum arac turleri icin ortak ozellikleri ve temel sarj/raporlama
 * davranislarini tanimlayan soyut (abstract) ust sinif.
 */
public abstract class Arac implements SarjEdilebilir, Raporlanabilir {
    private String plaka;
    private double bataryaKapasitesi;
    private double sarjYuzdesi;
    private boolean sarjdaMi;

    /**
     * Arac nesnesi olusturan yapici metot.
     *
     * @param plaka             Aracin plakasi
     * @param bataryaKapasitesi Batarya kapasitesi (kWh)
     * @param sarjYuzdesi       Mevcut sarj yuzdesi (0-100)
     */
    public Arac(String plaka, double bataryaKapasitesi, double sarjYuzdesi) {
        setPlaka(plaka);
        setBataryaKapasitesi(bataryaKapasitesi);
        setSarjYuzdesi(sarjYuzdesi);
        this.sarjdaMi = false;
    }

    /**
     * Alt siniflarin kendi sarj algoritmalarina gore uygulayacagi soyut sarj metodu.
     */
    public abstract void sarjEt();

    /**
     * Alt siniflarin kendi arac tipine ozel durum raporu uretecegi soyut metot.
     */
    public abstract void durumRaporuVer();

    /**
     * Yalnizca alt siniflarin erisebildigi, gereken enerji miktarini (kWh) ve
     * birim fiyati kullanarak temel enerji maliyetini hesaplayan protected yardimci metot.
     *
     * @param birimFiyatKw kWh basina elektrik birim ucreti (TL)
     * @return Tam dolum icin gereken temel enerji maliyeti (TL)
     */
    protected double temelEnerjiMaliyetiHesapla(double birimFiyatKw) {
        double eksikYuzde = 100.0 - this.sarjYuzdesi;
        double gerekenKwh = (this.bataryaKapasitesi * eksikYuzde) / 100.0;
        return gerekenKwh * birimFiyatKw;
    }

    /**
     * Arac plakasini dondurur.
     *
     * @return Arac plakasi
     */
    public String getPlaka() {
        return plaka;
    }

    /**
     * Arac plakasini bosluk kontrolu yaparak gunceller.
     *
     * @param plaka Yeni arac plakasi
     */
    public void setPlaka(String plaka) {
        if (plaka == null || plaka.trim().isEmpty()) {
            throw new SoketUygunDegilException("Plaka bos olamaz!");
        }
        this.plaka = plaka;
    }

    /**
     * Batarya kapasitesini (kWh) dondurur.
     *
     * @return Batarya kapasitesi
     */
    public double getBataryaKapasitesi() {
        return bataryaKapasitesi;
    }

    /**
     * Batarya kapasitesini sinir deger kontrolu yaparak gunceller.
     *
     * @param kapasite Yeni batarya kapasitesi (0-1000 kWh)
     */
    public void setBataryaKapasitesi(double kapasite) {
        if (kapasite <= 0 || kapasite > 1000) {
            throw new SoketUygunDegilException("Batarya kapasitesi 0 ile 1000 kWh arasinda olmalidir!");
        }
        this.bataryaKapasitesi = kapasite;
    }

    /**
     * Mevcut sarj yuzdesini dondurur.
     *
     * @return Sarj yuzdesi
     */
    public double getSarjYuzdesi() {
        return sarjYuzdesi;
    }

    /**
     * Sarj yuzdesini 0-100 araliginda dogrulayarak gunceller.
     *
     * @param sarjYuzdesi Yeni sarj yuzdesi
     */
    public void setSarjYuzdesi(double sarjYuzdesi) {
        if (sarjYuzdesi < 0 || sarjYuzdesi > 100) {
            throw new SoketUygunDegilException("Sarj yuzdesi 0 ile 100 arasinda olmalidir!");
        }
        this.sarjYuzdesi = sarjYuzdesi;
    }

    /**
     * Aracin su an sarj olup olmadigini dondurur.
     *
     * @return Sarjda ise true, degilse false
     */
    public boolean isSarjdaMi() {
        return sarjdaMi;
    }

    /**
     * Aracin sarj durumunu gunceller.
     *
     * @param sarjdaMi Yeni sarj durumu
     */
    public void setSarjdaMi(boolean sarjdaMi) {
        this.sarjdaMi = sarjdaMi;
    }

    @Override
    public void baslatSarj() {
        this.sarjdaMi = true;
        System.out.println(plaka + " plakali aracin sarji baslatildi.");
    }

    @Override
    public void durdurSarj() {
        this.sarjdaMi = false;
        System.out.println(plaka + " plakali aracin sarji durduruldu.");
    }

    @Override
    public int kalanSuresiHesapla() {
        return (int) ((100 - sarjYuzdesi) * 0.6);
    }

    @Override
    public String detayliRaporVer() {
        return toString() + " | Durum: " + (sarjdaMi ? "Sarjda" : "Beklemede");
    }

    @Override
    public boolean uygunlukKontrolEt() {
        return !sarjdaMi && sarjYuzdesi < 100;
    }

    @Override
    public void logla() {
        System.out.println("[LOG] " + detayliRaporVer());
    }

    @Override
    public String toString() {
        return "Plaka: " + plaka + " | Kapasite: " + bataryaKapasitesi + " kWh | Sarj: %" + sarjYuzdesi;
    }
}