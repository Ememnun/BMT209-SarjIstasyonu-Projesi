package model;

/**
 * Bireysel kullanim amacli elektrikli otomobilleri temsil eden alt sinif.
 * Kalitim Zinciri (Seviye 3): Arac -> ElektrikliArac -> ElektrikliOtomobil
 */
public class ElektrikliOtomobil extends ElektrikliArac {
    private boolean hizliSarjDestegi;

    /**
     * Varsayilan %20 sarj ve hizli sarj destegi ile elektrikli otomobil olusturan yapici metot.
     *
     * @param plaka             Aracin plakasi
     * @param bataryaKapasitesi Batarya kapasitesi (kWh)
     */
    public ElektrikliOtomobil(String plaka, double bataryaKapasitesi) {
        this(plaka, bataryaKapasitesi, 20.0, true);
    }

    /**
     * Tum ozellikleri belirterek elektrikli otomobil olusturan yapici metot.
     *
     * @param plaka             Aracin plakasi
     * @param bataryaKapasitesi Batarya kapasitesi (kWh)
     * @param sarjYuzdesi       Mevcut sarj yuzdesi
     * @param hizliSarjDestegi  DC hizli sarj destegi olup olmadigi
     */
    public ElektrikliOtomobil(String plaka, double bataryaKapasitesi, double sarjYuzdesi, boolean hizliSarjDestegi) {
        super(plaka, bataryaKapasitesi, sarjYuzdesi, hizliSarjDestegi ? "CCS2" : "Type-2");
        this.hizliSarjDestegi = hizliSarjDestegi;
    }

    /**
     * Hizli sarj destegi durumunu dondurur.
     *
     * @return Hizli sarj destekliyorsa true, aksi halde false
     */
    public boolean isHizliSarjDestegi() {
        return hizliSarjDestegi;
    }

    /**
     * Hizli sarj destegi durumunu gunceller.
     *
     * @param hizliSarjDestegi Yeni hizli sarj destegi durumu
     */
    public void setHizliSarjDestegi(boolean hizliSarjDestegi) {
        this.hizliSarjDestegi = hizliSarjDestegi;
    }

    /**
     * Ust siniftaki protected enerji maliyeti metodunu kullanarak otomobil icin
     * sarj ucretini hesaplar.
     *
     * @param birimFiyatKw kWh basina elektrik birim fiyati (TL)
     * @return Hesaplanan sarj maliyeti (TL)
     */
    public double otomobilSarjMaliyetiHesapla(double birimFiyatKw) {
        double temelMaliyet = temelEnerjiMaliyetiHesapla(birimFiyatKw);
        return hizliSarjDestegi ? temelMaliyet * 1.10 : temelMaliyet;
    }

    @Override
    public double rejeneratifEnerjiHesapla(double mesafeKm) {
        return mesafeKm * 0.03;
    }

    @Override
    public void ekoModAktifEt() {
        setTuketimKwh100Km(14.5);
        System.out.println(getPlaka() + " icin Otomobil Eko Modu aktif edildi.");
    }

    @Override
    public void sarjEt() {
        double artis = hizliSarjDestegi ? 25.0 : 10.0;
        double yeniYuzde = Math.min(100.0, getSarjYuzdesi() + artis);
        setSarjYuzdesi(yeniYuzde);
        System.out.println(getPlaka() + " (Otomobil) sarj edildi. Guncel sarj: %" + getSarjYuzdesi());
    }

    @Override
    public void durumRaporuVer() {
        System.out.println("[Otomobil Raporu] " + toString());
    }

    @Override
    public int kalanSuresiHesapla() {
        double carpan = hizliSarjDestegi ? 0.4 : 0.8;
        return (int) ((100 - getSarjYuzdesi()) * carpan);
    }

    @Override
    public String toString() {
        return super.toString() + " | Tip: Otomobil | Hizli Sarj: " + (hizliSarjDestegi ? "Var" : "Yok");
    }
}