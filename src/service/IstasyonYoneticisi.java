package service;

import exception.BakiyeYetersizException;
import exception.SoketUygunDegilException;
import model.Arac;
import model.Kullanici;
import model.Raporlanabilir;
import model.SarjEdilebilir;
import model.SarjNoktasi;
import util.DosyaIslemleri;
import util.TarihYardimcisi;
import util.UcretHesaplayici;
import util.VeriDeposu;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Istasyondaki araclari, kullanicilari, soket durumunu, guc havuzunu ve
 * dosya kayitlarini yoneten servis sinifi.
 *
 * @author Yiğit Efe KURAN
 */
public class IstasyonYoneticisi {

    private static IstasyonYoneticisi instance;

    private final String istasyonAdi;
    private final int maksGucKw;
    private int kullanilanGucKw;
    private VeriDeposu<Arac> aracDeposu;
    private VeriDeposu<Kullanici> kullaniciDeposu;
    private Set<SarjNoktasi> sarjNoktalari;
    private Map<String, Arac> plakaHaritasi;
    private Map<String, List<String>> sarjGecmisi;
    private String[] blokAdlari;
    private boolean[][] slotMatrisi;
    private int sonKullaniciNo;

    /**
     * Soketleri hazirlar ve baslangicta kayitli dosyalari yukler.
     */
    private IstasyonYoneticisi() {
        this.istasyonAdi = "EVS Sarj Istasyonu";
        this.maksGucKw = 300;
        this.kullanilanGucKw = 0;
        this.aracDeposu = new VeriDeposu<>();
        this.kullaniciDeposu = new VeriDeposu<>();
        this.sarjNoktalari = new HashSet<>();
        this.plakaHaritasi = new HashMap<>();
        this.sarjGecmisi = new HashMap<>();
        this.blokAdlari = new String[]{"A-Blok (AC)", "B-Blok (DC)"};
        this.slotMatrisi = new boolean[2][5];
        this.sonKullaniciNo = 0;

        for (int i = 0; i < slotMatrisi.length; i++) {
            for (int j = 0; j < slotMatrisi[i].length; j++) {
                sarjNoktalari.add(new SarjNoktasi((i == 0 ? "A" : "B") + "-" + (j + 1), i==0?22.0:60.0));
            }
        }

        DosyaIslemleri.faturaSayaciniYukle();

        for (Arac arac : DosyaIslemleri.araclariOku()) {
            aracDeposu.elemanEkle(arac);
            plakaHaritasi.put(arac.getPlaka().trim().toUpperCase(), arac);
        }

        for (Kullanici kullanici : DosyaIslemleri.kullanicilariOku()) {
            kullaniciDeposu.elemanEkle(kullanici);
            String temizId = kullanici.getKullaniciId().replaceAll("\\D", "");
            if (!temizId.isEmpty()) {
                try {
                    int no = Integer.parseInt(temizId);
                    if (no > this.sonKullaniciNo) {
                        this.sonKullaniciNo = no;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    /**
     * IstasyonYoneticisi'nin tekil ornegini dondurur.
     *
     * @return IstasyonYoneticisi ornegi
     */
    public static synchronized IstasyonYoneticisi getInstance() {
        if (instance == null) {
            instance = new IstasyonYoneticisi();
        }
        return instance;
    }

    /**
     * Tamamlanan bir sarj oturumunun fatura ve ozet bilgilerini tutar.
     */
    public class SarjOturumu {
        private final String faturaNo;
        private final String plaka;
        private final double harcananKwh;
        private final double tutar;
        private final String zaman;

        /**
         * Yeni bir sarj oturumu kaydi olusturur.
         *
         * @param faturaNo    uretilen fatura numarasi
         * @param plaka       sarj edilen aracin plakasi
         * @param harcananKwh yuklenen enerji miktari (kWh)
         * @param tutar       tahsil edilen tutar (TL)
         */
        public SarjOturumu(String faturaNo, String plaka, double harcananKwh, double tutar) {
            this.faturaNo = faturaNo;
            this.plaka = plaka;
            this.harcananKwh = harcananKwh;
            this.tutar = tutar;
            this.zaman = TarihYardimcisi.simdikiZaman();
        }

        @Override
        public String toString() {
            return "[" + zaman + "] Fatura: " + faturaNo + " | Plaka: " + plaka
                    + " | " + harcananKwh + " kWh | " + tutar + " TL (" + istasyonAdi + ")";
        }
    }

    /**
     * Sirali ve sifir dolgulanan 7 haneli yeni kullanici kimligi (orn. 0000001) uretir.
     *
     * @return yeni benzersiz kullanici ID
     */
    public synchronized String yeniKullaniciIdUret() {
        sonKullaniciNo++;
        return String.format("%07d", sonKullaniciNo);
    }

    /** Istasyon adini dondurur. */
    public String getIstasyonAdi() {
        return istasyonAdi;
    }

    /** Istasyonun maksimum trafo gucunu (kW) dondurur. */
    public int getMaksGucKw() {
        return maksGucKw;
    }

    /** Istasyonda anlik kullanilan toplam gucu (kW) dondurur. */
    public synchronized int getKullanilanGucKw() {
        return kullanilanGucKw;
    }

    /** Arac deposunu dondurur. */
    public VeriDeposu<Arac> getAracDeposu() {
        return aracDeposu;
    }

    /** Kullanici deposunu dondurur. */
    public VeriDeposu<Kullanici> getKullaniciDeposu() {
        return kullaniciDeposu;
    }

    /** Tum sarj noktalarinin bulundugu seti dondurur. */
    public Set<SarjNoktasi> getSarjNoktalari() {
        return sarjNoktalari;
    }

    /** Plaka bazli sarj gecmisi haritasini dondurur. */
    public Map<String, List<String>> getSarjGecmisi() {
        return sarjGecmisi;
    }

    /**
     * Tum arac, kullanici ve fatura sayaci verilerini kalici dosyalara yazar.
     */
    public synchronized void verileriKaydet() {
        try {
            DosyaIslemleri.araclariYaz(aracDeposu.tumunuGetir());
            DosyaIslemleri.kullanicilariYaz(kullaniciDeposu.tumunuGetir());
            DosyaIslemleri.faturaSayaciniKaydet();
        } catch (IOException e) {
            System.err.println("Veri kaydetme hatasi: " + e.getMessage());
            DosyaIslemleri.logEkle("HATA", "Veri kaydetme basarisiz: " + e.getMessage());
        }
    }

    /**
     * Yeni araci depoya ve plaka haritasina ekler, dosyalari gunceller.
     *
     * @param arac kaydedilecek arac nesnesi
     * @return kayit basariliysa true, plaka zaten varsa false
     */
    public boolean aracKaydet(Arac arac) {
        if (arac == null) {
            return false;
        }
        String anahtar = arac.getPlaka().trim().toUpperCase();
        if (plakaHaritasi.containsKey(anahtar)) {
            return false;
        }
        aracDeposu.elemanEkle(arac);
        plakaHaritasi.put(anahtar, arac);
        verileriKaydet();
        DosyaIslemleri.logEkle("Arac kaydedildi: " + arac.getPlaka());
        return true;
    }

    /**
     * Plakaya gore kayitli araci arar.
     *
     * @param plaka aranacak arac plakasi
     * @return bulunan arac nesnesi veya null
     */
    public Arac aracBul(String plaka) {
        if (plaka == null) {
            return null;
        }
        return plakaHaritasi.get(plaka.trim().toUpperCase());
    }

    /**
     * Mevcut plaka kaydini yeni arac nesnesiyle gunceller.
     *
     * @param plaka    guncellenecek aracin plakasi
     * @param yeniArac guncel arac nesnesi
     * @return guncelleme basariliysa true
     */
    public boolean aracGuncelle(String plaka, Arac yeniArac) {
        if (plaka == null || yeniArac == null) {
            return false;
        }
        String anahtar = plaka.trim().toUpperCase();
        if (!plakaHaritasi.containsKey(anahtar)) {
            return false;
        }
        Arac mevcut = plakaHaritasi.get(anahtar);
        if (mevcut.isSarjdaMi()) {
            throw new SoketUygunDegilException("Sarjda olan arac guncellenemez; once sarji bitirin!");
        }
        Arac eskiArac = plakaHaritasi.replace(anahtar, yeniArac);
        List<Arac> liste = aracDeposu.tumunuGetir();
        int index = liste.indexOf(eskiArac);
        if (index >= 0) {
            liste.set(index, yeniArac);
        }
        verileriKaydet();
        DosyaIslemleri.logEkle("Arac guncellendi: " + anahtar);
        return true;
    }

    /**
     * Belirtilen plakali araci sistemden siler ve dosyalari gunceller.
     *
     * @param plaka silinecek arac plakasi
     * @return arac bulunup silindiyse true
     */
    public boolean aracSil(String plaka) {
        if (plaka == null) {
            return false;
        }
        String anahtar = plaka.trim().toUpperCase();
        Arac silinen = plakaHaritasi.remove(anahtar);
        if (silinen == null) {
            return false;
        }
        for (SarjNoktasi sn : sarjNoktalari) {
            if (sn.isDoluMu() && silinen.equals(sn.getBagliArac())) {
                sn.soketiBosalt();
                slotDurumuGuncelle(sn.getNoktaId(), false);
                gucSerbestBirak((int) sn.getMaksimumGucKw());
            }
        }
        aracDeposu.elemanSil(silinen);
        verileriKaydet();
        DosyaIslemleri.logEkle("Arac silindi: " + anahtar);
        return true;
    }

    /**
     * Yeni kullaniciyi depoya ekler ve dosyaya kaydeder.
     *
     * @param kullanici kaydedilecek kullanici nesnesi
     * @return kayit basariliysa true
     */
    public boolean kullaniciKaydet(Kullanici kullanici) {
        if (kullanici == null || kullaniciBul(kullanici.getKullaniciId()) != null) {
            return false;
        }
        kullaniciDeposu.elemanEkle(kullanici);
        verileriKaydet();
        DosyaIslemleri.logEkle("Kullanici kaydedildi: " + kullanici.getKullaniciId());
        return true;
    }

    /**
     * Kullanici ID'sine gore kayitli kullaniciyi bulur.
     *
     * @param kullaniciId aranacak kullanici ID
     * @return bulunan kullanici veya null
     */
    public Kullanici kullaniciBul(String kullaniciId) {
        if (kullaniciId == null) {
            return null;
        }
        for (Kullanici k : kullaniciDeposu.tumunuGetir()) {
            if (k.getKullaniciId().equalsIgnoreCase(kullaniciId.trim())) {
                return k;
            }
        }
        return null;
    }

    /**
     * Belirtilen ID'ye sahip kullaniciyi sistemden siler ve dosyalari gunceller.
     *
     * @param kullaniciId silinecek kullanicinin kimlik numarasi
     * @return kullanici bulunup silindiyse true
     */
    public boolean kullaniciSil(String kullaniciId) {
        Kullanici silinen = kullaniciBul(kullaniciId);
        if (silinen == null) {
            return false;
        }
        kullaniciDeposu.elemanSil(silinen);
        verileriKaydet();
        DosyaIslemleri.logEkle("Kullanici silindi: " + silinen.getKullaniciId() + " (" + silinen.getAdSoyad() + ")");
        return true;
    }

    /**
     * Soket ID'sine gore (orn. A-1, B-3) sarj noktasini bulur.
     *
     * @param noktaId soket kimligi
     * @return bulunan SarjNoktasi veya null
     */
    public SarjNoktasi soketBul(String noktaId) {
        if (noktaId == null) {
            return null;
        }
        for (SarjNoktasi sn : sarjNoktalari) {
            if (sn.getNoktaId().equalsIgnoreCase(noktaId.trim())) {
                return sn;
            }
        }
        return null;
    }

    /**
     * Istasyonun anlik guc kullanimini ve soket doluluk haritasini konsola yazdirir.
     */
    public void soketHaritasiniGoster() {
        System.out.println("\n=== " + istasyonAdi + " - Soket Haritasi ===");
        System.out.println("Anlik Guc Kullanimi: " + getKullanilanGucKw() + " / " + maksGucKw + " kW");
        System.out.println("Sonraki Planli Bakim: " + TarihYardimcisi.tarihHesapla(LocalDate.now(), 30));
        for (int i = 0; i < blokAdlari.length; i++) {
            System.out.print(blokAdlari[i] + " : ");
            for (int j = 0; j < slotMatrisi[i].length; j++) {
                String kod = (i == 0 ? "A" : "B") + "-" + (j + 1);
                SarjNoktasi sn = soketBul(kod);
                String durum;
                if (slotMatrisi[i][j] && sn != null && sn.getBagliArac() != null) {
                    durum = "[DOLU:" + sn.getBagliArac().getPlaka() + "]";
                } else {
                    durum = slotMatrisi[i][j] ? "[DOLU]" : "[BOS ]";
                }
                System.out.print(kod + " " + durum + "  ");
            }
            System.out.println();
        }
    }

    /**
     * Secilen araci belirtilen bos sokete baglar ve trafo havuzundan guc ayirir.
     *
     * @param plaka   baglanacak arac plakasi
     * @param noktaId hedef soket kimligi
     */
    public void soketeAracBagla(String plaka, String noktaId) {
        Arac arac = aracBul(plaka);
        SarjNoktasi soket = soketBul(noktaId);
        if (arac == null) {
            throw new SoketUygunDegilException("Arac bulunamadi: " + plaka);
        }
        if (soket == null) {
            throw new SoketUygunDegilException("Sarj noktasi bulunamadi: " + noktaId);
        }
        if (arac.isSarjdaMi()) {
            throw new SoketUygunDegilException(arac.getPlaka() + " zaten baska bir sokette sarjda!");
        }
        if (arac.getSarjYuzdesi() >= 100.0) {
            throw new SoketUygunDegilException(arac.getPlaka() + " bataryasi zaten %100 dolu!");
        }
        int cekilecekKw = (int)soket.getMaksimumGucKw();
        if (!gucAyir(cekilecekKw)) {
            throw new SoketUygunDegilException("Istasyon trafo kapasitesi yetersiz (" + getKullanilanGucKw() + "/" + maksGucKw + " kW)!");
        }
        try {
            soket.aracBagla(arac);
            slotDurumuGuncelle(noktaId, true);
            DosyaIslemleri.logEkle("BILGI", arac.getPlaka() + " -> " + soket.getNoktaId() + " soketine baglandi (" + cekilecekKw + " kW).");
        } catch (RuntimeException e) {
            gucSerbestBirak(cekilecekKw);
            throw e;
        }
    }

    /**
     * Kuponsuz olarak soketteki sarji sonlandirir ve odemeyi tamamlar.
     *
     * @param noktaId     dolu soket ID
     * @param kullaniciId odeme yapacak kullanici ID
     * @param kwh         yuklenen enerji miktari (kWh)
     * @return olusturulan fatura ve oturum ozeti
     * @throws BakiyeYetersizException kullanici bakiyesi yetersizse
     */
    public String sarjiBitirVeOde(String noktaId, String kullaniciId, double kwh) throws BakiyeYetersizException {
        return sarjiBitirVeOde(noktaId, kullaniciId, kwh, null);
    }

    /**
     * Soketteki sarji sonlandirir, varsa kupon indirimiyle odemeyi alir ve kayitlari gunceller.
     *
     * @param noktaId     dolu soket ID
     * @param kullaniciId odeme yapacak kullanici ID
     * @param kwh         yuklenen enerji miktari (kWh)
     * @param kuponKodu   opsiyonel indirim kuponu kodu (bos/null olabilir)
     * @return olusturulan fatura ve oturum ozeti
     * @throws BakiyeYetersizException kullanici bakiyesi yetersizse
     */
    public String sarjiBitirVeOde(String noktaId, String kullaniciId, double kwh, String kuponKodu)
            throws BakiyeYetersizException {
        SarjNoktasi soket = soketBul(noktaId);
        Kullanici kullanici = kullaniciBul(kullaniciId);
        if (soket == null || !soket.isDoluMu() || soket.getBagliArac() == null) {
            throw new SoketUygunDegilException("Bu sokette sarjda olan arac yok: " + noktaId);
        }
        if (kullanici == null) {
            throw new SoketUygunDegilException("Kullanici bulunamadi: " + kullaniciId);
        }

        Arac arac = soket.getBagliArac();
        double bosKapasite = arac.getBataryaKapasitesi() * (100.0 - arac.getSarjYuzdesi()) / 100.0;
        if (kwh <= 0 || kwh > bosKapasite + 0.01) {
            throw new IllegalArgumentException(String.format("Yuklenecek enerji 0 ile %.1f kWh arasinda olmalidir!", bosKapasite));
        }
        char soketTipi = noktaId.trim().toUpperCase().startsWith("B") ? 'D' : 'A';
        int cekilenKw = (int) soket.getMaksimumGucKw();

        double kuponOrani = UcretHesaplayici.kuponIndirimOraniGetir(kuponKodu);
        double tutar;
        if (kuponOrani >= 1.0) {
            tutar = UcretHesaplayici.tutarHesapla(kwh, 0.0);
        } else {
            double standartTutar = UcretHesaplayici.tutarHesapla(kwh, soketTipi);
            tutar = (kuponOrani > 0.0)
                    ? Math.round(UcretHesaplayici.indirimUygula(standartTutar, kuponOrani) * 100.0) / 100.0
                    : standartTutar;
        }

        double oncekiBakiye = kullanici.getBakiye();
        try {
            kullanici.odemeYap(tutar);
            kullanici.setBakiye(Math.round(kullanici.getBakiye()*100.0/100.0));
        } catch (BakiyeYetersizException e) {
            DosyaIslemleri.logEkle("HATA", "Yetersiz bakiye (" + kullaniciId + "): " + e.getMessage());
            throw e;
        }
        double tahsilEdilen = Math.round((oncekiBakiye - kullanici.getBakiye()) * 100.0) / 100.0;

        double ekYuzde = (kwh / arac.getBataryaKapasitesi()) * 100.0;
        arac.setSarjYuzdesi(Math.min(100.0, arac.getSarjYuzdesi() + ekYuzde));

        SarjEdilebilir sarjAraci = arac;
        Raporlanabilir raporAraci = arac;
        int kalanSure = sarjAraci.kalanSuresiHesapla();
        raporAraci.logla();

        soket.soketiBosalt();
        slotDurumuGuncelle(noktaId, false);
        gucSerbestBirak(cekilenKw);

        String faturaNo = UcretHesaplayici.yeniFaturaNoUret();
        byte tarifeKodu = (byte) (soketTipi == 'D' ? 2 : 1);
        Integer puan = UcretHesaplayici.sadakatPuaniHesapla(tahsilEdilen, tarifeKodu, (short) 2);

        SarjOturumu oturum = new SarjOturumu(faturaNo, arac.getPlaka(), kwh, tahsilEdilen);
        String kuponNotu = (kuponOrani > 0.0)
                ? " | Kupon: " + kuponKodu.trim().toUpperCase() + " (%" + (int) (kuponOrani * 100) + ")"
                : "";
        String kayit = oturum + kuponNotu + " | Puan: +" + puan + " | Kalan: " + kalanSure + " dk";
        sarjGecmisi.computeIfAbsent(arac.getPlaka().trim().toUpperCase(), k -> new ArrayList<>()).add(kayit);

        verileriKaydet();
        DosyaIslemleri.logEkle("BILGI", kayit);
        return kayit;
    }

    /**
     * Tek adimda bagla-sarj et-ode islemi gerceklestirir.
     *
     * @param plaka       arac plakasi
     * @param kullaniciId kullanici ID
     * @param noktaId     soket ID
     * @param kwh         enerji miktari (kWh)
     * @return oturum ozeti
     * @throws BakiyeYetersizException bakiye yetersizse
     */
    public String sarjIslemiYap(String plaka, String kullaniciId, String noktaId, double kwh)
            throws BakiyeYetersizException {
        soketeAracBagla(plaka, noktaId);
        try {
            return sarjiBitirVeOde(noktaId, kullaniciId, kwh, null);
        } catch (BakiyeYetersizException | RuntimeException e) {
            SarjNoktasi soket = soketBul(noktaId);
            if (soket != null && soket.isDoluMu()) {
                soket.soketiBosalt();
                slotDurumuGuncelle(noktaId, false);
                gucSerbestBirak((int) soket.getMaksimumGucKw());
            }
            throw e;
        }
    }

    /**
     * Plaka bazli sarj gecmisini konsola yazdirir.
     */
    public void gecmisiGoster() {
        if (sarjGecmisi.isEmpty()) {
            System.out.println("Henuz kayitli sarj oturumu yok.");
            return;
        }
        System.out.println("\n=== Sarj Gecmisi (Plaka -> Islemler) ===");
        for (Map.Entry<String, List<String>> giris : sarjGecmisi.entrySet()) {
            System.out.println("Plaka: " + giris.getKey());
            for (String kayit : giris.getValue()) {
                System.out.println("  - " + kayit);
            }
        }
    }

    /**
     * Soket haritasini ve istasyon genel ozet sayilarini ekrana yazdirir.
     */
    public void istasyonDurumunuGoster() {
        soketHaritasiniGoster();
        System.out.println("Kayitli Arac: " + aracDeposu.boyut()
                + " | Kayitli Kullanici: " + kullaniciDeposu.boyut()
                + " | Toplam Soket: " + sarjNoktalari.size());
    }

    /**
     * Ortak trafo kapasitesinden guc ayirir.
     *
     * @param istenenKw ayrilmak istenen guc (kW)
     * @return yeterli kapasite varsa true, aksi halde false
     */
    synchronized boolean gucAyir(int istenenKw) {
        if (istenenKw <= 0 || kullanilanGucKw + istenenKw > maksGucKw) {
            return false;
        }
        kullanilanGucKw += istenenKw;
        return true;
    }

    /**
     * Kullanilan gucu ortak trafo havuzuna iade eder.
     *
     * @param kw iade edilecek guc (kW)
     */
    synchronized void gucSerbestBirak(int kw) {
        if (kw > 0) {
            kullanilanGucKw = Math.max(0, kullanilanGucKw - kw);
        }
    }

    /**
     * Ilgili soketin doluluk durumunu gunceller.
     *
     * @param noktaId soket kodu (orn. A-1)
     * @param doluMu  yeni doluluk durumu
     */
    synchronized void slotDurumuGuncelle(String noktaId, boolean doluMu) {
        if (noktaId == null || !noktaId.contains("-")) {
            return;
        }
        String[] p = noktaId.trim().toUpperCase().split("-");
        int blok = p[0].equals("B") ? 1 : 0;
        try {
            int soketIndex = Integer.parseInt(p[1]) - 1;
            if (blok >= 0 && blok < slotMatrisi.length && soketIndex >= 0 && soketIndex < slotMatrisi[blok].length) {
                slotMatrisi[blok][soketIndex] = doluMu;
            }
        } catch (NumberFormatException ignored) {
        }
    }
}
