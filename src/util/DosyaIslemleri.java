package util;

import exception.SoketUygunDegilException;
import model.Arac;
import model.BireyselKullanici;
import model.ElektrikliOtomobil;
import model.ElektrikliTicariArac;
import model.Kullanici;
import model.KurumsalFiloKullanici;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Arac, kullanici, fatura sayaci ve seviyeli sistem loglarinin platform bagimsiz
 * goreli dosya yollarina (data/) kalici olarak yazilmasi ve program acilisinda
 * okunmasi islemlerini yuruten yardimci (utility) siniftir.
 *
 * @author Yiğit Efe KURAN
 */
public final class DosyaIslemleri {

    private static final String VERI_KLASORU = "data";
    private static final String ARAC_DOSYA_YOLU = VERI_KLASORU + File.separator + "araclar.txt";
    private static final String KULLANICI_DOSYA_YOLU = VERI_KLASORU + File.separator + "kullanicilar.txt";
    private static final String LOG_DOSYA_YOLU = VERI_KLASORU + File.separator + "islem_loglari.txt";
    private static final String SAYAC_DOSYA_YOLU = VERI_KLASORU + File.separator + "fatura_sayaci.txt";

    /** Utility sinifindan nesne uretilmesini engellemek icin private yapici. */
    private DosyaIslemleri() {
    }

    /** Veri klasoru mevcut degilse olusturur (paket ici yardimci metot). */
    static void klasorHazirla() {
        File veriKlasoru = new File(VERI_KLASORU);
        if (!veriKlasoru.exists()) {
            veriKlasoru.mkdirs();
        }
    }

    /**
     * Arac listesini alt sinif turlerini (OTOMOBIL/TICARI) koruyarak
     * BufferedWriter + FileWriter ve try-with-resources ile dosyaya yazar.
     *
     * @param aracListesi kaydedilecek araclar listesi
     * @throws IOException dosya yazma hatasi olustugunda
     */
    public static void araclariYaz(List<Arac> aracListesi) throws IOException {
        klasorHazirla();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARAC_DOSYA_YOLU))) {
            for (Arac arac : aracListesi) {
                if (arac instanceof ElektrikliOtomobil) {
                    ElektrikliOtomobil oto = (ElektrikliOtomobil) arac;
                    bw.write("OTOMOBIL;" + oto.getPlaka() + ";" + oto.getBataryaKapasitesi()
                            + ";" + oto.getSarjYuzdesi() + ";" + oto.isHizliSarjDestegi());
                    bw.newLine();
                } else if (arac instanceof ElektrikliTicariArac) {
                    ElektrikliTicariArac ticari = (ElektrikliTicariArac) arac;
                    bw.write("TICARI;" + ticari.getPlaka() + ";" + ticari.getBataryaKapasitesi()
                            + ";" + ticari.getSarjYuzdesi() + ";" + ticari.getYukKapasitesi());
                    bw.newLine();
                }
            }
        }
    }

    /**
     * Arac verilerini BufferedReader + FileReader ve try-with-resources ile okur.
     * Bozuk satirlar coklu catch ile atlanir.
     *
     * @return dosyadan yuklenen araclar listesi
     */
    public static List<Arac> araclariOku() {
        List<Arac> liste = new ArrayList<>();
        File dosya = new File(ARAC_DOSYA_YOLU);
        if (!dosya.exists()) {
            return liste;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }
                try {
                    String[] bilgiler = satir.split(";");
                    if (bilgiler.length < 5) {
                        continue;
                    }
                    String tur = bilgiler[0].trim();
                    String plaka = bilgiler[1].trim();
                    double kapasite = Double.parseDouble(bilgiler[2].trim());
                    double yuzde = Double.parseDouble(bilgiler[3].trim());

                    if (tur.equalsIgnoreCase("OTOMOBIL")) {
                        boolean hizliSarj = Boolean.parseBoolean(bilgiler[4].trim());
                        liste.add(new ElektrikliOtomobil(plaka, kapasite, yuzde, hizliSarj));
                    } else if (tur.equalsIgnoreCase("TICARI")) {
                        double yuk = Double.parseDouble(bilgiler[4].trim());
                        liste.add(new ElektrikliTicariArac(plaka, kapasite, yuzde, yuk));
                    }
                } catch (NumberFormatException | SoketUygunDegilException e) {
                    System.err.println("Bozuk arac satiri atlandi: " + satir + " (" + e.getMessage() + ")");
                } catch (Exception e) {
                    System.err.println("Beklenmeyen arac okuma hatasi: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Arac dosyasi okunamadi: " + e.getMessage());
        }
        return liste;
    }

    /**
     * Kullanici listesini alt sinif turlerini (BIREYSEL/KURUMSAL/GENEL) koruyarak dosyaya yazar.
     *
     * @param kullanicilar kaydedilecek kullanicilar listesi
     * @throws IOException dosya yazma hatasi olustugunda
     */
    public static void kullanicilariYaz(List<Kullanici> kullanicilar) throws IOException {
        klasorHazirla();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(KULLANICI_DOSYA_YOLU))) {
            for (Kullanici k : kullanicilar) {
                if (k instanceof BireyselKullanici) {
                    BireyselKullanici bk = (BireyselKullanici) k;
                    bw.write("BIREYSEL;" + bk.getKullaniciId() + ";" + bk.getAdSoyad() + ";"
                            + bk.getBakiye() + ";" + bk.getTelefonNo() + ";" + bk.getTcKimlikNo()
                            + ";" + bk.getSadakatPuani() + ";" + bk.isAbonelikAktifMi());
                } else if (k instanceof KurumsalFiloKullanici) {
                    KurumsalFiloKullanici kk = (KurumsalFiloKullanici) k;
                    bw.write("KURUMSAL;" + kk.getKullaniciId() + ";" + kk.getAdSoyad() + ";"
                            + kk.getBakiye() + ";" + kk.getTelefonNo() + ";" + kk.getSirketAdi()
                            + ";" + kk.getVergiNo() + ";" + kk.getFiloAracSayisi() + ";" + kk.getKurumsalIndirimOrani());
                } else {
                    bw.write("GENEL;" + k.getKullaniciId() + ";" + k.getAdSoyad() + ";"
                            + k.getBakiye() + ";" + k.getTelefonNo());
                }
                bw.newLine();
            }
        }
    }

    /**
     * Kullanici kayitlarini Scanner(File) ve hasNextLine() kontrolleriyle
     * (NoSuchElementException onlemiyle) okuyup finally blogunda kaynagi kapatir.
     *
     * @return dosyadan yuklenen kullanicilar listesi
     */
    public static List<Kullanici> kullanicilariOku() {
        List<Kullanici> liste = new ArrayList<>();
        File dosya = new File(KULLANICI_DOSYA_YOLU);
        if (!dosya.exists()) {
            return liste;
        }
        Scanner scanner = null;
        try {
            scanner = new Scanner(dosya, "UTF-8");
            while (scanner.hasNextLine()) {
                String satir = scanner.nextLine().trim();
                if (satir.isEmpty()) {
                    continue;
                }
                String[] p = satir.split(";");
                try {
                    if (p.length >= 8 && p[0].trim().equalsIgnoreCase("BIREYSEL")) {
                        BireyselKullanici bk = new BireyselKullanici(
                                p[1].trim(), p[2].trim(), Double.parseDouble(p[3].trim()),
                                p[4].trim(), p[5].trim());
                        bk.setSadakatPuani(Integer.parseInt(p[6].trim()));
                        bk.setAbonelikAktifMi(Boolean.parseBoolean(p[7].trim()));
                        liste.add(bk);
                    } else if (p.length >= 9 && p[0].trim().equalsIgnoreCase("KURUMSAL")) {
                        KurumsalFiloKullanici kk = new KurumsalFiloKullanici(
                                p[1].trim(), p[2].trim(), Double.parseDouble(p[3].trim()),
                                p[4].trim(), p[5].trim(), p[6].trim(),
                                Integer.parseInt(p[7].trim()), Double.parseDouble(p[8].trim()));
                        liste.add(kk);
                    } else if (p.length >= 5 && p[0].trim().equalsIgnoreCase("GENEL")) {
                        liste.add(new Kullanici(p[1].trim(), p[2].trim(),
                                Double.parseDouble(p[3].trim()), p[4].trim()));
                    } else if (p.length >= 3) {
                        liste.add(new Kullanici(p[0].trim(), p[1].trim(), Double.parseDouble(p[2].trim())));
                    }
                } catch (NumberFormatException | SoketUygunDegilException e) {
                    System.err.println("Bozuk kullanici satiri atlandi: " + satir);
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Kullanici dosyasi bulunamadi: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Kullanici okuma hatasi: " + e.getMessage());
        } finally {
            if (scanner != null) {
                scanner.close();
            }
        }
        return liste;
    }

    /**
     * Varsayilan BILGI seviyesiyle zaman damgali islem logu ekler.
     *
     * @param mesaj loglanacak islem mesaji
     */
    public static void logEkle(String mesaj) {
        logEkle("BILGI", mesaj);
    }

    /**
     * Belirtilen seviyeyle (BILGI, UYARI, HATA) zaman damgali log satiri ekler (append modu).
     *
     * @param seviye log seviyesi etiketi
     * @param mesaj  loglanacak mesaj
     */
    public static void logEkle(String seviye, String mesaj) {
        klasorHazirla();
        String etiket = (seviye == null || seviye.trim().isEmpty()) ? "BILGI" : seviye.trim().toUpperCase();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LOG_DOSYA_YOLU, true))) {
            bw.write("[" + TarihYardimcisi.simdikiZaman() + "] [" + etiket + "] " + mesaj);
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Log yazma hatasi: " + e.getMessage());
        }
    }

    /**
     * Guncel fatura sayacini dosyaya kalici olarak kaydeder.
     *
     * @throws IOException dosya yazma hatasi olustugunda
     */
    public static void faturaSayaciniKaydet() throws IOException {
        klasorHazirla();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SAYAC_DOSYA_YOLU))) {
            bw.write(Long.toString(UcretHesaplayici.getSonFaturaNo()));
        }
    }

    /**
     * Program acilisinda son fatura sayacini dosyadan okuyup UcretHesaplayici'ya aktarir.
     */
    public static void faturaSayaciniYukle() {
        File dosya = new File(SAYAC_DOSYA_YOLU);
        if (!dosya.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(dosya)) {
            if (scanner.hasNextLong()) {
                UcretHesaplayici.sonFaturaGuncelle(scanner.nextLong());
            }
        } catch (IOException e) {
            System.err.println("Fatura sayaci okunamadi: " + e.getMessage());
        }
    }
}
