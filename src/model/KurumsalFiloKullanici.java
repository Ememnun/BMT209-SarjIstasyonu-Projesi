package model;

import exception.BakiyeYetersizException;
import exception.SoketUygunDegilException;

/**
 * Sirket filosu icin toplu sarj hizmeti alan kurumsal musterileri temsil eden alt sinif.
 * Kalitim Zinciri 2 (Seviye 2): Kullanici -> KurumsalFiloKullanici
 */
public class KurumsalFiloKullanici extends Kullanici {
    private String sirketAdi;
    private String vergiNo;
    private int filoAracSayisi;
    private double kurumsalIndirimOrani;

    /**
     * Kurumsal filo kullanicisi olusturan yapici metot.
     *
     * @param kullaniciId          Kullanicinin benzersiz kimlik numarasi
     * @param adSoyad              Yetkili kisinin adi ve soyadi
     * @param bakiye               Kurumsal hesap bakiyesi (TL)
     * @param telefonNo            Yetkili iletisim telefonu
     * @param sirketAdi            Sirket unvani
     * @param vergiNo              Sirket vergi numarasi
     * @param filoAracSayisi       Filodaki toplam arac sayisi
     * @param kurumsalIndirimOrani Kurumsal indirim orani (0.0 - 0.50 arasi)
     */
    public KurumsalFiloKullanici(String kullaniciId, String adSoyad, double bakiye, String telefonNo,
                                 String sirketAdi, String vergiNo, int filoAracSayisi, double kurumsalIndirimOrani) {
        super(kullaniciId, adSoyad, bakiye, telefonNo);
        setSirketAdi(sirketAdi);
        setVergiNo(vergiNo);
        setFiloAracSayisi(filoAracSayisi);
        setKurumsalIndirimOrani(kurumsalIndirimOrani);
    }

    /**
     * Sirket adini dondurur.
     *
     * @return Sirket adi
     */
    public String getSirketAdi() {
        return sirketAdi;
    }

    /**
     * Sirket adini bosluk kontrolu yaparak gunceller.
     *
     * @param sirketAdi Yeni sirket adi
     */
    public void setSirketAdi(String sirketAdi) {
        if (sirketAdi == null || sirketAdi.trim().isEmpty()) {
            throw new SoketUygunDegilException("Sirket adi bos olamaz!");
        }
        this.sirketAdi = sirketAdi;
    }

    /**
     * Sirket vergi numarasini dondurur.
     *
     * @return Vergi numarasi
     */
    public String getVergiNo() {
        return vergiNo;
    }

    /**
     * Sirket vergi numarasini dogrulayarak gunceller.
     *
     * @param vergiNo Yeni vergi numarasi
     */
    public void setVergiNo(String vergiNo) {
        if (vergiNo == null || vergiNo.trim().isEmpty()) {
            throw new SoketUygunDegilException("Vergi numarasi bos olamaz!");
        }
        this.vergiNo = vergiNo;
    }

    /**
     * Filodaki arac sayisini dondurur.
     *
     * @return Filo arac sayisi
     */
    public int getFiloAracSayisi() {
        return filoAracSayisi;
    }

    /**
     * Filodaki arac sayisini gunceller.
     *
     * @param filoAracSayisi Yeni filo arac sayisi
     */
    public void setFiloAracSayisi(int filoAracSayisi) {
        if (filoAracSayisi <= 0) {
            throw new SoketUygunDegilException("Filo arac sayisi en az 1 olmalidir!");
        }
        this.filoAracSayisi = filoAracSayisi;
    }

    /**
     * Kurumsal indirim oranini dondurur.
     *
     * @return Indirim orani
     */
    public double getKurumsalIndirimOrani() {
        return kurumsalIndirimOrani;
    }

    /**
     * Kurumsal indirim oranini sinir deger kontrolu yaparak gunceller.
     *
     * @param kurumsalIndirimOrani Yeni indirim orani (0.0 - 0.50)
     */
    public void setKurumsalIndirimOrani(double kurumsalIndirimOrani) {
        if (kurumsalIndirimOrani < 0 || kurumsalIndirimOrani > 0.50) {
            throw new SoketUygunDegilException("Kurumsal indirim orani %0 ile %50 arasinda olmalidir!");
        }
        this.kurumsalIndirimOrani = kurumsalIndirimOrani;
    }

    @Override
    public void odemeYap(double tutar) throws BakiyeYetersizException {
        double indirimliTutar = tutar * (1.0 - kurumsalIndirimOrani);
        super.odemeYap(indirimliTutar);
    }

    @Override
    public String toString() {
        return super.toString() + " | Tip: Kurumsal Filo (" + sirketAdi + " - " + filoAracSayisi + " Arac)";
    }
}