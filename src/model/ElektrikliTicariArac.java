package model;

import exception.SoketUygunDegilException;

public class ElektrikliTicariArac extends Arac {
    private double yukKapasitesi;

    public ElektrikliTicariArac(String plaka, double bataryaKapasitesi) {
        this(plaka, bataryaKapasitesi, 15.0, 1500.0);
    }

    public ElektrikliTicariArac(String plaka, double bataryaKapasitesi, double sarjYuzdesi, double yukKapasitesi) {
        super(plaka, bataryaKapasitesi, sarjYuzdesi);
        setYukKapasitesi(yukKapasitesi);
    }

    public double getYukKapasitesi() {
        return yukKapasitesi;
    }

    public void setYukKapasitesi(double yukKapasitesi) {
        if (yukKapasitesi < 0) {
            throw new SoketUygunDegilException("Yuk kapasitesi negatif olamaz!");
        }
        this.yukKapasitesi = yukKapasitesi;
    }

    @Override
    public void sarjEt() {
        double yeniYuzde = Math.min(100.0, getSarjYuzdesi() + 15.0);
        setSarjYuzdesi(yeniYuzde);
        System.out.println(getPlaka() + " (Ticari Arac) yuksek akimla sarj edildi. Guncel sarj: %" + getSarjYuzdesi());
    }

    @Override
    public void durumRaporuVer() {
        System.out.println("[Ticari Arac Raporu] " + toString() + " | Yuk Kapasitesi: " + yukKapasitesi + " kg");
    }

    @Override
    public int kalanSuresiHesapla() {
        return (int) ((100 - getSarjYuzdesi()) * 0.9);
    }
}