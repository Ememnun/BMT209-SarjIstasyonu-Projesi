package model;

import exception.SoketUygunDegilException;

/**
 * Elektrikli motor teknolojisine sahip araclar icin batarya sagligi, soket tipi
 * ve enerji verimliligi gibi ortak ozellikleri tanimlayan ikinci soyut (abstract) sinif.
 * Kalitim Zinciri (Seviye 2): Arac -> ElektrikliArac -> ElektrikliOtomobil / ElektrikliTicariArac
 */
public abstract class ElektrikliArac extends Arac {
    private String soketTipi;
    private double bataryaSagligiYuzde;
    private double tuketimKwh100Km;
    private int maksimumSarjHiziKw;

    /**
     * Elektrikli arac nesnesi olusturan yapici metot.
     *
     * @param plaka             Aracin plakasi
     * @param bataryaKapasitesi Batarya kapasitesi (kWh)
     * @param sarjYuzdesi       Mevcut sarj yuzdesi
     * @param soketTipi         Desteklenen sarj soketi tipi (CCS2, Type-2 vb.)
     */
    public ElektrikliArac(String plaka, double bataryaKapasitesi, double sarjYuzdesi, String soketTipi) {
        super(plaka, bataryaKapasitesi, sarjYuzdesi);
        setSoketTipi(soketTipi);
        this.bataryaSagligiYuzde = 98.0;
        this.tuketimKwh100Km = 18.5;
        this.maksimumSarjHiziKw = 150;
    }

    /**
     * Alt siniflarin kendi batarya yapisina gore rejeneratif frenleme enerjisi
     * hesaplayacagi soyut metot.
     *
     * @param mesafeKm Kat edilen mesafe (km)
     * @return Geri kazanilan enerji miktari (kWh)
     */
    public abstract double rejeneratifEnerjiHesapla(double mesafeKm);

    /**
     * Alt siniflarin kendi arac sinifina ozel menzil optimizasyonu uygulayacagi soyut metot.
     */
    public abstract void ekoModAktifEt();

    /**
     * Mevcut sarj yuzdesi ve tuketim degerine gore tahmini kalan menzili hesaplayan somut metot.
     *
     * @return Tahmini kalan menzil (km)
     */
    public double tahminiMenzilHesapla() {
        double mevcutKwh = (getBataryaKapasitesi() * getSarjYuzdesi()) / 100.0;
        return (mevcutKwh / tuketimKwh100Km) * 100.0;
    }

    /**
     * Batarya sagligi durumunu kontrol ederek bakim gerekip gerekmedigini bildiren somut metot.
     *
     * @return Batarya sagligi %80 ve uzerindeyse true, degilse false
     */
    public boolean bataryaSaglikliMi() {
        return bataryaSagligiYuzde >= 80.0;
    }

    /**
     * Desteklenen soket tipini dondurur.
     *
     * @return Soket tipi
     */
    public String getSoketTipi() {
        return soketTipi;
    }

    /**
     * Desteklenen soket tipini bosluk kontrolu yaparak gunceller.
     *
     * @param soketTipi Yeni soket tipi
     */
    public void setSoketTipi(String soketTipi) {
        if (soketTipi == null || soketTipi.trim().isEmpty()) {
            throw new SoketUygunDegilException("Soket tipi bos olamaz!");
        }
        this.soketTipi = soketTipi;
    }

    /**
     * Batarya saglik yuzdesini dondurur.
     *
     * @return Batarya saglik yuzdesi
     */
    public double getBataryaSagligiYuzde() {
        return bataryaSagligiYuzde;
    }

    /**
     * Batarya saglik yuzdesini 0-100 araliginda gunceller.
     *
     * @param bataryaSagligiYuzde Yeni batarya saglik yuzdesi
     */
    public void setBataryaSagligiYuzde(double bataryaSagligiYuzde) {
        if (bataryaSagligiYuzde < 0 || bataryaSagligiYuzde > 100) {
            throw new SoketUygunDegilException("Batarya sagligi 0 ile 100 arasinda olmalidir!");
        }
        this.bataryaSagligiYuzde = bataryaSagligiYuzde;
    }

    /**
     * 100 km basina enerji tuketimini (kWh) dondurur.
     *
     * @return Enerji tuketimi (kWh/100km)
     */
    public double getTuketimKwh100Km() {
        return tuketimKwh100Km;
    }

    /**
     * 100 km basina enerji tuketimini gunceller.
     *
     * @param tuketimKwh100Km Yeni tuketim degeri
     */
    public void setTuketimKwh100Km(double tuketimKwh100Km) {
        if (tuketimKwh100Km <= 0) {
            throw new SoketUygunDegilException("Enerji tuketimi pozitif olmalidir!");
        }
        this.tuketimKwh100Km = tuketimKwh100Km;
    }

    /**
     * Aracin destekledigi maksimum sarj hizini (kW) dondurur.
     *
     * @return Maksimum sarj hizi (kW)
     */
    public int getMaksimumSarjHiziKw() {
        return maksimumSarjHiziKw;
    }

    /**
     * Maksimum sarj hizini gunceller.
     *
     * @param maksimumSarjHiziKw Yeni maksimum sarj hizi (kW)
     */
    public void setMaksimumSarjHiziKw(int maksimumSarjHiziKw) {
        if (maksimumSarjHiziKw <= 0) {
            throw new SoketUygunDegilException("Maksimum sarj hizi pozitif olmalidir!");
        }
        this.maksimumSarjHiziKw = maksimumSarjHiziKw;
    }

    @Override
    public String toString() {
        return super.toString() + " | Soket: " + soketTipi + " | Saglik: %" + bataryaSagligiYuzde;
    }
}