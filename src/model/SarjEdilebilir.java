package model;

/**
 * Sarj edilebilir ozellige sahip arac ve cihazlarin temel sarj islemlerini
 * tanimlayan arayuz (interface).
 */
public interface SarjEdilebilir {

    /**
     * Sarj islemini baslatir.
     */
    void baslatSarj();

    /**
     * Devam eden sarj islemini durdurur.
     */
    void durdurSarj();

    /**
     * Tam doluma ulasmak icin gereken tahmini kalan sureyi dakika cinsinden hesaplar.
     *
     * @return Kalan sarj suresi (dakika)
     */
    int kalanSuresiHesapla();
}