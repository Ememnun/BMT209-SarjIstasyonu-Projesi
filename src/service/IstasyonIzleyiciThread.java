package service;

import util.DosyaIslemleri;
import util.TarihYardimcisi;

public class IstasyonIzleyiciThread extends Thread {
    private volatile boolean aktif;
    private final int aralikMs;

    public IstasyonIzleyiciThread(int aralikMs) {
        super("Istasyon-Izleyici");
        this.aralikMs = aralikMs;
        this.aktif = true;
    }

    public void izlemeyiDurdur() {
        this.aktif = false;
        this.interrupt();
    }

    @Override
    public void run() {
        IstasyonYoneticisi yonetici = IstasyonYoneticisi.getInstance();
        int tur = 0;
        while (aktif && tur < 20) {
            tur++;
            System.out.println("[IZLEYICI - " + TarihYardimcisi.simdikiZaman() + "] Anlik Guc: "
                    + yonetici.getKullanilanGucKw() + " / " + yonetici.getMaksGucKw() + " kW");
            try {
                Thread.sleep(aralikMs);
            } catch (InterruptedException e) {
                if (!aktif) {
                    break;
                }
                Thread.currentThread().interrupt();
                break;
            }
        }
        yonetici.verileriKaydet();
        DosyaIslemleri.logEkle("BILGI", "Izleyici thread sonlandi ve guncel veriler dosyaya kaydedildi.");
    }
}