package model;

import exception.SoketUygunDegilException;
import java.util.Objects;

public class SarjNoktasi {
    private String noktaId;
    private boolean doluMu;
    private Arac bagliArac;

    public SarjNoktasi(String noktaId) {
        setNoktaId(noktaId);
        this.doluMu = false;
        this.bagliArac = null;
    }

    public String getNoktaId() {
        return noktaId;
    }

    public void setNoktaId(String noktaId) {
        if (noktaId == null || noktaId.trim().isEmpty()) {
            throw new SoketUygunDegilException("Sarj noktasi ID bos olamaz!");
        }
        this.noktaId = noktaId;
    }

    public boolean isDoluMu() {
        return doluMu;
    }

    public void setDoluMu(boolean doluMu) {
        this.doluMu = doluMu;
    }

    public Arac getBagliArac() {
        return bagliArac;
    }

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
        return "Sarj Noktasi: " + noktaId + " | Durum: " + (doluMu ? "Dolu" : "Bos") + " | Bagli Arac: " + aracBilgisi;
    }
}