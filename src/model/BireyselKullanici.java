package model;

import exception.BakiyeYetersizException;
import exception.SoketUygunDegilException;

/**
 * Sahsi araclari icin sarj istasyonu kullanan bireysel musterileri temsil eden alt sinif.
 * Kalitim Zinciri 2 (Seviye 2): Kullanici -> BireyselKullanici
 */
public class BireyselKullanici extends Kullanici {
    private String tcKimlikNo;
    private int sadakatPuani;
    private boolean abonelikAktifMi;
    private String favoriIstasyon;

    /**
     * Bireysel kullanici olusturan yapici metot.
     *
     * @param kullaniciId Kullanicinin benzersiz kimlik numarasi
     * @param adSoyad     Kullanicinin adi ve soyadi
     * @param bakiye      Baslangic bakiyesi (TL)
     * @param telefonNo   Iletisim telefon numarasi
     * @param tcKimlikNo  Kullanicinin TC kimlik numarasi
     */
    public BireyselKullanici(String kullaniciId, String adSoyad, double bakiye, String telefonNo, String tcKimlikNo) {
        super(kullaniciId, adSoyad, bakiye, telefonNo);
        setTcKimlikNo(tcKimlikNo);
        this.sadakatPuani = 0;
        this.abonelikAktifMi = false;
        this.favoriIstasyon = "Merkez Istasyon";
    }

    /**
     * TC Kimlik numarasini dondurur.
     *
     * @return TC Kimlik numarasi
     */
    public String getTcKimlikNo() {
        return tcKimlikNo;
    }

    /**
     * TC Kimlik numarasini dogrulayarak gunceller.
     *
     * @param tcKimlikNo Yeni TC Kimlik numarasi
     */
    public void setTcKimlikNo(String tcKimlikNo) {
        if (tcKimlikNo == null || tcKimlikNo.trim().length() != 11) {
            throw new SoketUygunDegilException("TC Kimlik numarasi 11 haneli olmalidir!");
        }
        this.tcKimlikNo = tcKimlikNo;
    }

    /**
     * Biriken sadakat puanini dondurur.
     *
     * @return Sadakat puani
     */
    public int getSadakatPuani() {
        return sadakatPuani;
    }

    /**
     * Sadakat puanini gunceller.
     *
     * @param sadakatPuani Yeni sadakat puani
     */
    public void setSadakatPuani(int sadakatPuani) {
        if (sadakatPuani < 0) {
            throw new SoketUygunDegilException("Sadakat puani negatif olamaz!");
        }
        this.sadakatPuani = sadakatPuani;
    }

    /**
     * Bireysel abonelik durumunu dondurur.
     *
     * @return Abonelik aktifse true, degilse false
     */
    public boolean isAbonelikAktifMi() {
        return abonelikAktifMi;
    }

    /**
     * Bireysel abonelik durumunu gunceller.
     *
     * @param abonelikAktifMi Yeni abonelik durumu
     */
    public void setAbonelikAktifMi(boolean abonelikAktifMi) {
        this.abonelikAktifMi = abonelikAktifMi;
    }

    /**
     * Favori sarj istasyonu adini dondurur.
     *
     * @return Favori istasyon adi
     */
    public String getFavoriIstasyon() {
        return favoriIstasyon;
    }

    /**
     * Favori sarj istasyonu adini gunceller.
     *
     * @param favoriIstasyon Yeni favori istasyon adi
     */
    public void setFavoriIstasyon(String favoriIstasyon) {
        if (favoriIstasyon == null || favoriIstasyon.trim().isEmpty()) {
            throw new SoketUygunDegilException("Favori istasyon bos olamaz!");
        }
        this.favoriIstasyon = favoriIstasyon;
    }

    @Override
    public void odemeYap(double tutar) throws BakiyeYetersizException {
        double odenecekTutar = abonelikAktifMi ? tutar * 0.90 : tutar;
        super.odemeYap(odenecekTutar);
        this.sadakatPuani += (int) (odenecekTutar / 10);
    }

    @Override
    public String toString() {
        return super.toString() + " | Tip: Bireysel | Puan: " + sadakatPuani + " | Abonelik: " + (abonelikAktifMi ? "Aktif" : "Standart");
    }
}