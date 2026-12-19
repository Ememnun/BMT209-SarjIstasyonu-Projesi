package model;

import exception.BakiyeYetersizException;
import exception.SoketUygunDegilException;
import java.util.Objects;

public class Kullanici implements Comparable<Kullanici> {
    private String kullaniciId;
    private String adSoyad;
    private double bakiye;

    public Kullanici(String kullaniciId, String adSoyad, double bakiye) {
        setKullaniciId(kullaniciId);
        setAdSoyad(adSoyad);
        setBakiye(bakiye);
    }

    public String getKullaniciId() {
        return kullaniciId;
    }

    public void setKullaniciId(String kullaniciId) {
        if (kullaniciId == null || kullaniciId.trim().isEmpty()) {
            throw new SoketUygunDegilException("Kullanici ID bos olamaz!");
        }
        this.kullaniciId = kullaniciId;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().isEmpty()) {
            throw new SoketUygunDegilException("Ad soyad bos olamaz!");
        }
        this.adSoyad = adSoyad;
    }

    public double getBakiye() {
        return bakiye;
    }

    public void setBakiye(double bakiye) {
        if (bakiye < 0) {
            throw new SoketUygunDegilException("Bakiye negatif olamaz!");
        }
        this.bakiye = bakiye;
    }

    public void bakiyeYukle(double tutar) {
        if (tutar <= 0) {
            throw new SoketUygunDegilException("Yuklenecek tutar 0'dan buyuk olmalidir!");
        }
        this.bakiye += tutar;
    }

    public void odemeYap(double tutar) throws BakiyeYetersizException {
        if (tutar <= 0) {
            throw new SoketUygunDegilException("Odeme tutari 0'dan buyuk olmalidir!");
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
        return "Kullanici ID: " + kullaniciId + " | Ad Soyad: " + adSoyad + " | Bakiye: " + bakiye + " TL";
    }
}