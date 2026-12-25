package model;

import exception.SoketUygunDegilException;
import java.util.Objects;

/**
 * Elektrikli araclarin baglandigi sarj noktasini ve soket durumunu temsil eden model sinifi.
 */
public class SarjNoktasi {
    private String noktaId;
    private boolean doluMu;
    private Arac bagliArac;
    private double maksimumGucKw;

    /**
     * Varsayilan guc kapasitesi (50.0 kW) ile sarj noktasi olusturan yapici metot.
     *
     * @param noktaId Sarj noktasinin benzersiz kimlik numarasi
     */
    public SarjNoktasi(String noktaId) {
        this(noktaId, 50.0);
    }

    /**
     * Belirtilen guc kapasitesi ile sarj noktasi olusturan yapici metot.
     *
     * @param noktaId       Sarj noktasinin benzersiz kimlik numarasi
     * @param maksimumGucKw Soketin saglayabilecegi maksimum guc (kW)
     */
    public SarjNoktasi(String noktaId, double maksimumGucKw) {
        setNoktaId(noktaId);
        setMaksimumGucKw(maksimumGucKw);
        this.doluMu = false;
        this.bagliArac = null;
    }

    /**
     * Sarj noktasi kimligini dondurur.
     *
     * @return Sarj noktasi ID
     */
    public String getNoktaId() {
        return noktaId;
    }

    /**
     * Sarj noktasi kimligini dogrulayarak gunceller.
     *
     * @param noktaId Yeni sarj noktasi ID
     */
    public void setNoktaId(String noktaId) {
        if (noktaId == null || noktaId.trim().isEmpty()) {
            throw new SoketUygunDegilException("Sarj noktasi ID bos olamaz!");
        }
        this.noktaId = noktaId;
    }

    /**
     * Sarj noktasinin doluluk durumunu dondurur.
     *
     * @return Dolu ise true, bos ise false
     */
    public boolean isDoluMu() {
        return doluMu;
    }

    /**
     * Sarj noktasinin doluluk durumunu gunceller.
     *
     * @param doluMu Yeni doluluk durumu
     */
    public void setDoluMu(boolean doluMu) {
        this.doluMu = doluMu;
    }

    /**
     * Sarj noktasina bagli olan araci dondurur.
     *
     * @return Bagli arac nesnesi veya null
     */
    public Arac getBagliArac() {
        return bagliArac;
    }

    /**
     * Sarj noktasina bagli araci gunceller.
     *
     * @param bagliArac Baglanacak arac nesnesi
     */
    public void setBagliArac(Arac bagliArac) {
        this.bagliArac = bagliArac;
    }

    /**
     * Soketin maksimum guc kapasitesini (kW) dondurur.
     *
     * @return Maksimum guc (kW)
     */
    public double getMaksimumGucKw() {
        return maksimumGucKw;
    }

    /**
     * Soketin maksimum guc kapasitesini kontrol ederek gunceller.
     *
     * @param maksimumGucKw Yeni maksimum guc degeri
     */
    public void setMaksimumGucKw(double maksimumGucKw) {
        if (maksimumGucKw <= 0) {
            throw new SoketUygunDegilException("Maksimum guc kapasitesi 0 veya negatif olamaz!");
        }
        this.maksimumGucKw = maksimumGucKw;
    }

    /**
     * Belirtilen araci sarj noktasina baglar ve sarj islemini baslatir.
     *
     * @param arac Sarj edilecek arac
     */
    public void aracBagla(Arac arac) {
        if (doluMu) {
            throw new SoketUygunDegilException(noktaId + " numarali sarj noktasi su an dolu!");
        }
        if (arac == null) {
            throw new SoketUygunDegilException("Baglanacak arac gecersiz!");
        }
        this.bagliArac = arac;
        this.doluMu = true;
        arac.baslatSarj();
    }

    /**
     * Aktif sarj islemini durdurur ve soketi tekrar musait hale getirir.
     */
    public void soketiBosalt() {
        if (!doluMu) {
            throw new SoketUygunDegilException(noktaId + " numarali sarj noktasi zaten bos!");
        }
        if (bagliArac != null) {
            bagliArac.durdurSarj();
        }
        this.bagliArac = null;
        this.doluMu = false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SarjNoktasi that = (SarjNoktasi) o;
        return Objects.equals(noktaId, that.noktaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(noktaId);
    }

    @Override
    public String toString() {
        String aracBilgisi = (bagliArac != null) ? bagliArac.getPlaka() : "Yok";
        return "Sarj Noktasi: " + noktaId + " (" + maksimumGucKw + " kW) | Durum: " + (doluMu ? "Dolu" : "Bos") + " | Bagli Arac: " + aracBilgisi;
    }
}