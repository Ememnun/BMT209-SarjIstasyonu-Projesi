package model;

import exception.BakiyeYetersizException;
import exception.SoketUygunDegilException;
import java.util.Objects;

/**
 * Sarj istasyonu sistemini kullanan musterilerin hesap ve bakiye bilgilerini
 * yoneten temel kullanici sinifi.
 */
public class Kullanici implements Comparable<Kullanici> {
    private String kullaniciId;
    private String adSoyad;
    private double bakiye;
    private String telefonNo;

    /**
     * Varsayilan telefon numarasi ile kullanici olusturan yapici metot.
     *
     * @param kullaniciId Kullanicinin benzersiz kimlik numarasi
     * @param adSoyad     Kullanicinin adi ve soyadi
     * @param bakiye      Baslangic bakiyesi (TL)
     */
    public Kullanici(String kullaniciId, String adSoyad, double bakiye) {
        this(kullaniciId, adSoyad, bakiye, "05000000000");
    }

    /**
     * Tum bilgileri belirterek kullanici olusturan yapici metot.
     *
     * @param kullaniciId Kullanicinin benzersiz kimlik numarasi
     * @param adSoyad     Kullanicinin adi ve soyadi
     * @param bakiye      Baslangic bakiyesi (TL)
     * @param telefonNo   Kullanicinin iletisim telefon numarasi
     */
    public Kullanici(String kullaniciId, String adSoyad, double bakiye, String telefonNo) {
        setKullaniciId(kullaniciId);
        setAdSoyad(adSoyad);
        setBakiye(bakiye);
        setTelefonNo(telefonNo);
    }

    /**
     * Kullanici kimlik numarasini dondurur.
     *
     * @return Kullanici ID
     */
    public String getKullaniciId() {
        return kullaniciId;
    }

    /**
     * Kullanici kimlik numarasini bosluk kontrolu yaparak gunceller.
     *
     * @param kullaniciId Yeni kullanici ID
     */
    public void setKullaniciId(String kullaniciId) {
        if (kullaniciId == null || kullaniciId.trim().isEmpty()) {
            throw new SoketUygunDegilException("Kullanici ID bos olamaz!");
        }
        this.kullaniciId = kullaniciId;
    }

    /**
     * Kullanicinin ad ve soyad bilgisini dondurur.
     *
     * @return Ad ve soyad
     */
    public String getAdSoyad() {
        return adSoyad;
    }

    /**
     * Kullanicinin ad ve soyad bilgisini dogrulayarak gunceller.
     *
     * @param adSoyad Yeni ad ve soyad
     */
    public void setAdSoyad(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().isEmpty()) {
            throw new SoketUygunDegilException("Ad soyad bos olamaz!");
        }
        this.adSoyad = adSoyad;
    }

    /**
     * Mevcut bakiyeyi dondurur.
     *
     * @return Bakiye (TL)
     */
    public double getBakiye() {
        return bakiye;
    }

    /**
     * Bakiyeyi negatiflik kontrolu yaparak gunceller.
     *
     * @param bakiye Yeni bakiye degeri (TL)
     */
    public void setBakiye(double bakiye) {
        if (bakiye < 0) {
            throw new SoketUygunDegilException("Bakiye negatif olamaz!");
        }
        this.bakiye = bakiye;
    }

    /**
     * Kullanicinin telefon numarasini dondurur.
     *
     * @return Telefon numarasi
     */
    public String getTelefonNo() {
        return telefonNo;
    }

    /**
     * Kullanicinin telefon numarasini bosluk kontrolu yaparak gunceller.
     *
     * @param telefonNo Yeni telefon numarasi
     */
    public void setTelefonNo(String telefonNo) {
        if (telefonNo == null || telefonNo.trim().isEmpty()) {
            throw new SoketUygunDegilException("Telefon numarasi bos olamaz!");
        }
        this.telefonNo = telefonNo;
    }

    /**
     * Kullanici hesabina belirtilen tutarda bakiye ekler.
     *
     * @param tutar Yuklenecek miktar (0'dan buyuk olmalidir)
     */
    public void bakiyeYukle(double tutar) {
        if (tutar <= 0) {
            throw new SoketUygunDegilException("Yuklenecek tutar 0'dan buyuk olmalidir!");
        }
        this.bakiye += tutar;
    }

    /**
     * Kullanici bakiyesinden sarj odemesi duser. Ucretsiz kupon (0.0 TL) islemlerine izin verir.
     *
     * @param tutar Odenecek tutar (negatif olamaz)
     * @throws BakiyeYetersizException Bakiye odeme tutarindan az ise firlatilir
     */
    public void odemeYap(double tutar) throws BakiyeYetersizException {
        if (tutar < 0) {
            throw new SoketUygunDegilException("Odeme tutari negatif olamaz!");
        }
        if (tutar > this.bakiye) {
            double eksik = tutar - this.bakiye;
            throw new BakiyeYetersizException("Yetersiz bakiye! Eksik tutar: " + eksik + " TL", eksik);
        }
        this.bakiye -= tutar;
    }

    @Override
    public int compareTo(Kullanici diger) {
        return Double.compare(this.bakiye, diger.bakiye);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Kullanici kullanici = (Kullanici) o;
        return Objects.equals(kullaniciId, kullanici.kullaniciId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kullaniciId);
    }

    @Override
    public String toString() {
        return "Kullanici ID: " + kullaniciId + " | Ad Soyad: " + adSoyad + " | Tel: " + telefonNo + " | Bakiye: " + bakiye + " TL";
    }
}