package model;

public class ElektrikliOtomobil extends Arac {
    private boolean hizliSarjDestegi;

    public ElektrikliOtomobil(String plaka, double bataryaKapasitesi) {
        this(plaka, bataryaKapasitesi, 20.0, true);
    }

    public ElektrikliOtomobil(String plaka, double bataryaKapasitesi, double sarjYuzdesi, boolean hizliSarjDestegi) {
        super(plaka, bataryaKapasitesi, sarjYuzdesi);
        this.hizliSarjDestegi = hizliSarjDestegi;
    }

    public boolean isHizliSarjDestegi() {
        return hizliSarjDestegi;
    }

    public void setHizliSarjDestegi(boolean hizliSarjDestegi) {
        this.hizliSarjDestegi = hizliSarjDestegi;
    }

    @Override
    public void sarjEt() {
        double artis = hizliSarjDestegi ? 25.0 : 10.0;
        double yeniYuzde = Math.min(100.0, getSarjYuzdesi() + artis);
        setSarjYuzdesi(yeniYuzde);
        System.out.println(getPlaka() + " (Otomobil) sarj edildi. Guncel sarj: %" + getSarjYuzdesi());
    }

    @Override
    public void durumRaporuVer() {
        System.out.println("[Otomobil Raporu] " + toString() + " | Hizli Sarj: " + (hizliSarjDestegi ? "Var" : "Yok"));
    }

    @Override
    public int kalanSuresiHesapla() {
        double carpan = hizliSarjDestegi ? 0.4 : 0.8;
        return (int) ((100 - getSarjYuzdesi()) * carpan);
    }
}