package model;

import exception.SoketUygunDegilException;

public abstract class Arac implements SarjEdilebilir, Raporlanabilir {
    private String plaka;
    private double bataryaKapasitesi;
    private double sarjYuzdesi;
    private boolean sarjdaMi;

    public Arac(String plaka, double bataryaKapasitesi, double sarjYuzdesi) {
        setPlaka(plaka);
        setBataryaKapasitesi(bataryaKapasitesi);
        setSarjYuzdesi(sarjYuzdesi);
        this.sarjdaMi = false;
    }

    public abstract void sarjEt();
    public abstract void durumRaporuVer();

    public String getPlaka() {
        return plaka;
    }

    public void setPlaka(String plaka) {
        if (plaka == null || plaka.trim().isEmpty()) {
            throw new SoketUygunDegilException("Plaka bos olamaz!");
        }
        this.plaka = plaka;
    }

    public double getBataryaKapasitesi() {
        return bataryaKapasitesi;
    }

    public void setBataryaKapasitesi(double kapasite) {
        if (kapasite <= 0 || kapasite > 1000) {
            throw new SoketUygunDegilException("Batarya kapasitesi 0 ile 1000 kWh arasinda olmalidir!");
        }
        this.bataryaKapasitesi = kapasite;
    }

    public double getSarjYuzdesi() {
        return sarjYuzdesi;
    }

    public void setSarjYuzdesi(double sarjYuzdesi) {
        if (sarjYuzdesi < 0 || sarjYuzdesi > 100) {
            throw new SoketUygunDegilException("Sarj yuzdesi 0 ile 100 arasinda olmalidir!");
        }
        this.sarjYuzdesi = sarjYuzdesi;
    }

    public boolean isSarjdaMi() {
        return sarjdaMi;
    }

    public void setSarjdaMi(boolean sarjdaMi) {
        this.sarjdaMi = sarjdaMi;
    }

    @Override
    public void baslatSarj() {
        this.sarjdaMi = true;
        System.out.println(plaka + " plakali aracin sarji baslatildi.");
    }

    @Override
    public void durdurSarj() {
        this.sarjdaMi = false;
        System.out.println(plaka + " plakali aracin sarji durduruldu.");
    }

    @Override
    public int kalanSuresiHesapla() {
        return (int) ((100 - sarjYuzdesi) * 0.6);
    }

    @Override
    public String detayliRaporVer() {
        return toString() + " | Durum: " + (sarjdaMi ? "Sarjda" : "Beklemede");
    }

    @Override
    public boolean uygunlukKontrolEt() {
        return !sarjdaMi && sarjYuzdesi < 100;
    }

    @Override
    public void logla() {
        System.out.println("[LOG] " + detayliRaporVer());
    }

    @Override
    public String toString() {
        return "Plaka: " + plaka + " | Kapasite: " + bataryaKapasitesi + " kWh | Sarj: %" + sarjYuzdesi;
    }
}