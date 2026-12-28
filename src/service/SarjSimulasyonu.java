package service;

import model.Arac;
import util.DosyaIslemleri;

/**
 * Bir elektrikli aracin arka planda ortak trafo kapasitesini (300 kW)
 * synchronized kontrolle paylasarak adim adim sarj olmasini simule eden Runnable sinifidir.
 *
 * @author Yiğit Efe KURAN
 */
public class SarjSimulasyonu implements Runnable {

    private final Arac arac;
    private final String noktaId;
    private final int cekilenGucKw;
    private final int adimSayisi;

    /**
     * Yeni bir sarj simulasyon gorevi olusturur.
     *
     * @param arac         sarj edilecek arac
     * @param noktaId      kullanilacak soket ID
     * @param cekilenGucKw aracin cekecegi guc miktari (kW)
     * @param adimSayisi   simulasyon adim sayisi
     */
    public SarjSimulasyonu(Arac arac, String noktaId, int cekilenGucKw, int adimSayisi) {
        this.arac = arac;
        this.noktaId = noktaId;
        this.cekilenGucKw = cekilenGucKw;
        this.adimSayisi = adimSayisi;
    }

    /**
     * Ortak guc havuzundan synchronized olarak guc alir, Thread.sleep ile sarj adimlarini
     * yurutur ve islem sonunda finally bloguyla gucu mutlaka serbest birakir.
     */
    @Override
    public void run() {
        IstasyonYoneticisi yonetici = IstasyonYoneticisi.getInstance();
        boolean gucAlindi = false;
        int deneme = 0;

        try {
            while (!yonetici.gucAyir(cekilenGucKw)) {
                deneme++;
                if (deneme > 15) {
                    System.out.println("[" + arac.getPlaka() + "] Trafo kapasitesi bosalmadi, islem zaman asimina ugradi.");
                    DosyaIslemleri.logEkle("UYARI", arac.getPlaka() + " guc beklerken zaman asimina ugradi.");
                    return;
                }
                System.out.println("[" + arac.getPlaka() + "] Guc bekleniyor (" + cekilenGucKw + " kW) | Aktif: "
                        + yonetici.getKullanilanGucKw() + "/" + yonetici.getMaksGucKw() + " kW");
                Thread.sleep(500);
            }

            gucAlindi = true;
            yonetici.slotDurumuGuncelle(noktaId, true);
            arac.baslatSarj();
            DosyaIslemleri.logEkle("BILGI", "Simulasyon basladi: " + arac.getPlaka() + " (" + noktaId + ", " + cekilenGucKw + " kW)");

            for (int adim = 1; adim <= adimSayisi; adim++) {
                Thread.sleep(600);
                synchronized (arac) {
                    double yeniYuzde = Math.min(100.0, arac.getSarjYuzdesi() + 10.0);
                    arac.setSarjYuzdesi(yeniYuzde);
                    System.out.println("[" + Thread.currentThread().getName() + "] " + arac.getPlaka()
                            + " -> Adim " + adim + "/" + adimSayisi + " | Sarj: %" + arac.getSarjYuzdesi()
                            + " | Istasyon Gucu: " + yonetici.getKullanilanGucKw() + "/" + yonetici.getMaksGucKw() + " kW");
                    if (arac.getSarjYuzdesi() >= 100.0) {
                        break;
                    }
                }
            }

            arac.durdurSarj();
            DosyaIslemleri.logEkle("BILGI", "Simulasyon tamamlandi: " + arac.getPlaka() + " (%" + arac.getSarjYuzdesi() + ")");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("[" + arac.getPlaka() + "] Sarj simulasyonu kesintiye ugradi!");
            DosyaIslemleri.logEkle("UYARI", arac.getPlaka() + " sarj thread'i kesintiye ugradi.");
        } finally {
            if (gucAlindi) {
                yonetici.slotDurumuGuncelle(noktaId, false);
                yonetici.gucSerbestBirak(cekilenGucKw);
                System.out.println("[" + arac.getPlaka() + "] " + cekilenGucKw + " kW iade edildi. Kalan kullanim: "
                        + yonetici.getKullanilanGucKw() + "/" + yonetici.getMaksGucKw() + " kW");
            }
        }
    }
}
