package service;

import util.DosyaIslemleri;
import util.TarihYardimcisi;

/**
 * Arka planda istasyonun anlik guc kullanimini belirli araliklarla izleyen ve
 * sonlanirken guncel verileri diske kaydeden Thread alt sinifidir.
 *
 * @author Yiğit Efe KURAN
 */
public class IstasyonIzleyiciThread extends Thread {

    private volatile boolean aktif;
    private final int aralikMs;

    /**
     * Belirtilen izleme araligi ile yeni bir izleyici thread olusturur.
     *
     * @param aralikMs her durum raporu arasindaki bekleme suresi (milisaniye)
     */
    public IstasyonIzleyiciThread(int aralikMs) {
        super("Istasyon-Izleyici");
        this.aralikMs = aralikMs;
        this.aktif = true;
    }

    /**
     * Izleyici thread'in guvenli bicimde sonlanmasini tetikler.
     */
    public void izlemeyiDurdur() {
        this.aktif = false;
        this.interrupt();
    }

    /**
     * Periyodik olarak anlik trafo guc kullanimini raporlar ve kapanista verileri kaydeder.
     */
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
