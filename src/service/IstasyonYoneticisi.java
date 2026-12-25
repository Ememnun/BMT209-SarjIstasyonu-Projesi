package service;

import exception.BakiyeYetersizException;
import exception.SoketUygunDegilException;
import model.*;
import util.DosyaIslemleri;
import util.TarihYardimcisi;
import util.UcretHesaplayici;
import util.VeriDeposu;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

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
                sarjNoktalari.add(new SarjNoktasi((i == 0 ? "A" : "B") + "-" + (j + 1)));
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

    public static synchronized IstasyonYoneticisi getInstance() {
        if (instance == null) {
            instance = new IstasyonYoneticisi();
        }
        return instance;
    }

    public class SarjOturumu {
        private final String faturaNo;
        private final String plaka;
        private final double harcananKwh;
        private final double tutar;
        private final String zaman;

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

    public synchronized String yeniKullaniciIdUret() {
        sonKullaniciNo++;
        return String.format("%07d", sonKullaniciNo);
    }

    public String getIstasyonAdi() {
        return istasyonAdi;
    }

    public int getMaksGucKw() {
        return maksGucKw;
    }

    public synchronized int getKullanilanGucKw() {
        return kullanilanGucKw;
    }

    public VeriDeposu<Arac> getAracDeposu() {
        return aracDeposu;
    }

    public VeriDeposu<Kullanici> getKullaniciDeposu() {
        return kullaniciDeposu;
    }

    public Set<SarjNoktasi> getSarjNoktalari() {
        return sarjNoktalari;
    }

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

    public Arac aracBul(String plaka) {
        if (plaka == null) {
            return null;
        }
        return plakaHaritasi.get(plaka.trim().toUpperCase());
    }

    public boolean aracGuncelle(String plaka, Arac yeniArac) {
        if (plaka == null || yeniArac == null) {
            return false;
        }
        String anahtar = plaka.trim().toUpperCase();
        if (!plakaHaritasi.containsKey(anahtar)) {
            return false;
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

    public boolean aracSil(String plaka) {
        if (plaka == null) {
            return false;
        }
        String anahtar = plaka.trim().toUpperCase();
        Arac silinen = plakaHaritasi.remove(anahtar);
        if (silinen == null) {
            return false;
        }
        aracDeposu.elemanSil(silinen);
        verileriKaydet();
        DosyaIslemleri.logEkle("Arac silindi: " + anahtar);
        return true;
    }

    public boolean kullaniciKaydet(Kullanici kullanici) {
        if (kullanici == null || kullaniciBul(kullanici.getKullaniciId()) != null) {
            return false;
        }
        kullaniciDeposu.elemanEkle(kullanici);
        verileriKaydet();
        DosyaIslemleri.logEkle("Kullanici kaydedildi: " + kullanici.getKullaniciId());
        return true;
    }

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
        int cekilecekKw = noktaId.trim().toUpperCase().startsWith("B") ? 60 : 22;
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

    public String sarjiBitirVeOde(String noktaId, String kullaniciId, double kwh) throws BakiyeYetersizException {
        SarjNoktasi soket = soketBul(noktaId);
        Kullanici kullanici = kullaniciBul(kullaniciId);
        if (soket == null || !soket.isDoluMu() || soket.getBagliArac() == null) {
            throw new SoketUygunDegilException("Bu sokette sarjda olan arac yok: " + noktaId);
        }
        if (kullanici == null) {
            throw new SoketUygunDegilException("Kullanici bulunamadi: " + kullaniciId);
        }

        Arac arac = soket.getBagliArac();
        char soketTipi = noktaId.trim().toUpperCase().startsWith("B") ? 'D' : 'A';
        int cekilenKw = (soketTipi == 'D') ? 60 : 22;
        double tutar = UcretHesaplayici.tutarHesapla(kwh, soketTipi);

        try {
            kullanici.odemeYap(tutar);
        } catch (BakiyeYetersizException e) {
            DosyaIslemleri.logEkle("HATA", "Yetersiz bakiye (" + kullaniciId + "): " + e.getMessage());
            throw e;
        }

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
        Integer puan = UcretHesaplayici.sadakatPuaniHesapla(tutar, tarifeKodu, (short) 2);

        SarjOturumu oturum = new SarjOturumu(faturaNo, arac.getPlaka(), kwh, tutar);
        String kayit = oturum + " | Puan: +" + puan + " | Kalan: " + kalanSure + " dk";
        sarjGecmisi.computeIfAbsent(arac.getPlaka().trim().toUpperCase(), k -> new ArrayList<>()).add(kayit);

        verileriKaydet();
        DosyaIslemleri.logEkle("BILGI", kayit);
        return kayit;
    }

    public String sarjIslemiYap(String plaka, String kullaniciId, String noktaId, double kwh) throws BakiyeYetersizException {
        soketeAracBagla(plaka, noktaId);
        try {
            return sarjiBitirVeOde(noktaId, kullaniciId, kwh);
        } catch (BakiyeYetersizException | RuntimeException e) {
            SarjNoktasi soket = soketBul(noktaId);
            if (soket != null && soket.isDoluMu()) {
                soket.soketiBosalt();
                slotDurumuGuncelle(noktaId, false);
                gucSerbestBirak(noktaId.trim().toUpperCase().startsWith("B") ? 60 : 22);
            }
            throw e;
        }
    }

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

    public void istasyonDurumunuGoster() {
        soketHaritasiniGoster();
        System.out.println("Kayitli Arac: " + aracDeposu.boyut()
                + " | Kayitli Kullanici: " + kullaniciDeposu.boyut()
                + " | Toplam Soket: " + sarjNoktalari.size());
    }

    synchronized boolean gucAyir(int istenenKw) {
        if (istenenKw <= 0 || kullanilanGucKw + istenenKw > maksGucKw) {
            return false;
        }
        kullanilanGucKw += istenenKw;
        return true;
    }

    synchronized void gucSerbestBirak(int kw) {
        if (kw > 0) {
            kullanilanGucKw = Math.max(0, kullanilanGucKw - kw);
        }
    }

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