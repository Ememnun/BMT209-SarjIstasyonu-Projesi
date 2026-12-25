package model;

/**
 * Sistemdeki varliklarin durum raporu uretebilmesini, uygunluk kontrolu yapmasini
 * ve islem kaydi (log) tutmasini saglayan arayuz (interface).
 */
public interface Raporlanabilir {

    /**
     * Nesnenin mevcut durumunu iceren detayli rapor metnini dondurur.
     *
     * @return Detayli durum raporu
     */
    String detayliRaporVer();

    /**
     * Nesnenin islem yapmaya uygun olup olmadigini kontrol eder.
     *
     * @return Uygun ise true, degilse false
     */
    boolean uygunlukKontrolEt();

    /**
     * Nesneye ait guncel durum bilgisini konsola veya log sistemine kaydeder.
     */
    void logla();
}