package util;

import exception.SoketUygunDegilException;
import model.Arac;
import model.ElektrikliOtomobil;
import model.ElektrikliTicariArac;
import model.Kullanici;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class DosyaIslemleri {
    private static final String VERI_KLASORU = "data";
    private static final String ARAC_DOSYA_YOLU = VERI_KLASORU + File.separator + "araclar.txt";
    private static final String KULLANICI_DOSYA_YOLU = VERI_KLASORU + File.separator + "kullanicilar.txt";
    private static final String LOG_DOSYA_YOLU = VERI_KLASORU + File.separator + "islem_loglari.txt";
    private static final String SAYAC_DOSYA_YOLU = VERI_KLASORU + File.separator + "fatura_sayaci.txt";

    private DosyaIslemleri() {}

    static void klasorHazirla(){
        File veriKlasoru= new File(VERI_KLASORU);
        if(!veriKlasoru.exists()){
            veriKlasoru.mkdirs();
        }
    }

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

    public static void kullanicilariYaz(List<Kullanici> kullanicilar) throws IOException {
        klasorHazirla();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(KULLANICI_DOSYA_YOLU))) {
            for (Kullanici k : kullanicilar) {
                bw.write(k.getKullaniciId() + ";" + k.getAdSoyad() + ";" + k.getBakiye());
                bw.newLine();
            }
        }
    }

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
                if (p.length < 3) {
                    continue;
                }
                try {
                    String id = p[0].trim();
                    String adSoyad = p[1].trim();
                    double bakiye = Double.parseDouble(p[2].trim());
                    liste.add(new Kullanici(id, adSoyad, bakiye));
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


    public static void logEkle(String mesaj) {
        logEkle("BILGI", mesaj);
    }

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

    public static void faturaSayaciniKaydet() throws IOException {
        klasorHazirla();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(SAYAC_DOSYA_YOLU))) {
            bw.write(Long.toString(UcretHesaplayici.getSonFaturaNo()));
        }
    }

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