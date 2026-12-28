package app;

import exception.BakiyeYetersizException;
import exception.SoketUygunDegilException;
import model.Arac;
import model.BireyselKullanici;
import model.ElektrikliOtomobil;
import model.ElektrikliTicariArac;
import model.Kullanici;
import model.KurumsalFiloKullanici;
import model.SarjNoktasi;
import service.IstasyonIzleyiciThread;
import service.IstasyonYoneticisi;
import service.SarjSimulasyonu;
import util.AracSarjComparator;
import util.DosyaIslemleri;
import util.KullaniciAdComparator;
import util.TarihYardimcisi;
import util.UcretHesaplayici;
import util.VeriDeposu;
import util.PlakaYardimcisi;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;

/**
 * Elektrikli arac sarj istasyonu uygulamasinin giris noktasi ve konsol arayuzu.
 *
 * @author Yiğit Efe KURAN
 */
public class Main {

    private static final String RESET = "\u001B[0m";
    private static final String MAVI = "\u001B[34m";
    private static final String YESIL = "\u001B[32m";
    private static final String SARI = "\u001B[33m";
    private static final String KIRMIZI = "\u001B[31m";
    private static final String CYAN = "\u001B[36m";

    /**
     * Uygulama giris noktasi: --gui argumani verilirse grafik arayuzu,
     * aksi halde konsol menusunu baslatir.
     *
     * @param args komut satiri argumanlari (--gui veya --console)
     */
    public static void main(String[] args) {
        boolean guiModu = false;
        if (args != null) {
            for (String arg : args) {
                if (arg.equalsIgnoreCase("--gui") || arg.equalsIgnoreCase("-g")) {
                    guiModu = true;
                    break;
                }
            }
        }

        if (guiModu) {
            IstasyonGui.baslat(true);
            return;
        }

        konsolMenusuBaslat();
    }

    /**
     * Ana konsol menu dongusunu baslatir ve kullanici secimlerini yonetir.
     */
    public static void konsolMenusuBaslat() {
        IstasyonYoneticisi yonetici = IstasyonYoneticisi.getInstance();
        Scanner scanner = new Scanner(System.in);
        int secim;

        System.out.println(MAVI + "\n====================================================" + RESET);
        System.out.println(CYAN + "  " + yonetici.getIstasyonAdi() + " Yonetim Paneli" + RESET);
        System.out.println("  Acilis Zamani: " + TarihYardimcisi.simdikiZaman());
        System.out.println(MAVI + "====================================================" + RESET);

        try {
            do {
                menuYazdir();
                secim = tamSayiOku(scanner, "Seciminiz (0-10): ");

                switch (secim) {
                    case 1:
                        aracKaydetMenusu(scanner, yonetici);
                        break;
                    case 2:
                        kullaniciIslemleriMenusu(scanner, yonetici);
                        break;
                    case 3:
                        aracListeleVeSiralaMenusu(scanner, yonetici);
                        break;
                    case 4:
                        kullaniciListeleVeSiralaMenusu(scanner, yonetici);
                        break;
                    case 5:
                        yonetici.istasyonDurumunuGoster();
                        break;
                    case 6:
                        tekilSarjMenusu(scanner, yonetici);
                        break;
                    case 7:
                        esZamanliSimulasyonMenusu(yonetici);
                        break;
                    case 8:
                        plakaYonetimiVeGecmisMenusu(scanner, yonetici);
                        break;
                    case 9:
                        tarifeVeKampanyaMenusu(scanner);
                        break;
                    case 10:
                        IstasyonGui.baslat(false);
                        System.out.println(CYAN + "Grafik arayuz (Swing GUI) penceresi acildi." + RESET);
                        break;
                    case 0:
                        yonetici.verileriKaydet();
                        System.out.println(YESIL + "Tum veriler kaydedildi. Iyi gunler!" + RESET);
                        break;
                    default:
                        System.out.println(SARI + "Gecersiz secim! Lutfen 0 ile 10 arasinda bir sayi girin." + RESET);
                }

                if (secim != 0) {
                    devamIcinBekle(scanner);
                }
            } while (secim != 0);
        } finally {
            scanner.close();
        }
    }

    /** Ana menu seceneklerini renkli olarak konsola yazdirir. */
    public static void menuYazdir() {
        System.out.println(MAVI + "\n---------------- ANA MENU ----------------" + RESET);
        System.out.println("1. Arac Kaydi (Otomobil / Ticari)");
        System.out.println("2. Kullanici Islemleri (Ekle / Bakiye Yukle / Sil)");
        System.out.println("3. Arac Listesi & Filo Analizi (Sirala / Acil Sarj)");
        System.out.println("4. Kullanici Listesi (Bakiyeye / Ada Gore Sirala)");
        System.out.println("5. Istasyon Durumu & Soket Haritasi (Canli Doluluk)");
        System.out.println("6. Sarj & Soket Yonetimi (Bagla / Bitir & Kuponlu Ode)");
        System.out.println("7. Es Zamanli Sarj Simulasyonu (Coklu Arac Testi)");
        System.out.println("8. Plaka & Gecmis Yonetimi (Ara / Guncelle / Sil / Gecmis)");
        System.out.println("9. Tarife & Kampanya Hesaplayici (Gece Indirimi / Kuponlar)");
        System.out.println(CYAN + "10. Grafik Arayuzu Ac (Swing GUI)" + RESET);
        System.out.println(KIRMIZI + "0. Kaydet ve Cikis" + RESET);
        System.out.println(MAVI + "------------------------------------------" + RESET);
    }

    /** Yeni elektrikli otomobil veya ticari arac kayit akisini yonetir. */
    private static void aracKaydetMenusu(Scanner scanner, IstasyonYoneticisi yonetici) {
        System.out.println("\n--- Yeni Arac Kaydi ---");
        int tur = tamSayiOku(scanner, "Arac Turu (1: Otomobil, 2: Ticari Arac, 0: Iptal): ");
        if (tur == 0) {
            System.out.println(SARI + "Ana menuye donuldu." + RESET);
            return;
        }
        if (tur != 1 && tur != 2) {
            System.out.println(SARI + "Gecersiz arac turu! Sadece 1 veya 2 secilebilir." + RESET);
            return;
        }

        System.out.print("Plaka (orn. 38 KAY 38 | Iptal icin 0): ");
        String hamPlaka = scanner.nextLine().trim().toUpperCase().replaceAll("\\s+", " ");
        if (hamPlaka.equals("0")) {
            System.out.println(SARI + "Islem iptal edildi." + RESET);
            return;
        }
        if (hamPlaka.isEmpty()) {
            System.out.println(SARI + "Plaka bos birakilamaz." + RESET);
            return;
        }
        if (yonetici.aracBul(hamPlaka) != null) {
            System.out.println(SARI + "Bu plaka zaten kayitli!" + RESET);
            return;
        }

        double kapasite = ondalikliSayiOku(scanner, "Batarya Kapasitesi (kWh, 1-1000): ");
        double yuzde = ondalikliSayiOku(scanner, "Mevcut Sarj Yuzdesi (0-100): ");

        try {
            Arac yeniArac;
            if (tur == 1) {
                System.out.print("Hizli sarj destegi var mi? (E/H): ");
                String cevap = scanner.nextLine().trim();
                boolean hizliMi = !cevap.isEmpty() && Character.toUpperCase(cevap.charAt(0)) == 'E';
                yeniArac = new ElektrikliOtomobil(hamPlaka, kapasite, yuzde, hizliMi);
            } else {
                double yuk = ondalikliSayiOku(scanner, "Yuk Kapasitesi (kg): ");
                yeniArac = new ElektrikliTicariArac(hamPlaka, kapasite, yuzde, yuk);
            }

            yonetici.aracKaydet(yeniArac);
            System.out.println(YESIL + "Arac basariyla kaydedildi: " + yeniArac + RESET);
        } catch (SoketUygunDegilException | IllegalArgumentException e) {
            System.out.println(KIRMIZI + "Dogrulama Hatasi: " + e.getMessage() + RESET);
            DosyaIslemleri.logEkle("HATA", "Arac kayit dogrulama hatasi: " + e.getMessage());
        } catch (Exception e) {
            System.out.println(KIRMIZI + "Beklenmeyen kayit hatasi: " + e.getMessage() + RESET);
        }
    }

    /** Bireysel veya kurumsal kullanici kaydi, bakiye yukleme ve silme akisini yonetir. */
    private static void kullaniciIslemleriMenusu(Scanner scanner, IstasyonYoneticisi yonetici) {
        System.out.println("\n--- Kullanici Islemleri ---");
        int alt = tamSayiOku(scanner, "1: Yeni Kullanici Ekle | 2: Bakiye Yukle | 3: Kullanici Sil | 0: Ana Menuye Don -> ");
        if (alt == 0) {
            return;
        }
        try {
            if (alt == 1) {
                int tip = tamSayiOku(scanner, "Kullanici Turu (1: Bireysel, 2: Kurumsal Filo, 0: Iptal): ");
                if (tip == 0) {
                    return;
                }
                if (tip != 1 && tip != 2) {
                    System.out.println(SARI + "Gecersiz kullanici turu." + RESET);
                    return;
                }
                System.out.print("Ad Soyad (Iptal icin 0): ");
                String adSoyad = scanner.nextLine().trim();
                if (adSoyad.equals("0")) {
                    System.out.println(SARI + "Islem iptal edildi." + RESET);
                    return;
                }
                System.out.print("Telefon No (orn. 05551112233): ");
                String tel = scanner.nextLine().trim();
                double bakiye = ondalikliSayiOku(scanner, "Baslangic Bakiyesi (TL): ");
                String yeniId = yonetici.yeniKullaniciIdUret();

                Kullanici k;
                if (tip == 1) {
                    System.out.print("TC Kimlik No (11 hane): ");
                    String tc = scanner.nextLine().trim();
                    BireyselKullanici bk = new BireyselKullanici(yeniId, adSoyad, bakiye, tel, tc);
                    System.out.print("Bireysel abonelik aktif edilsin mi? (%10 indirim) (E/H): ");
                    String ab = scanner.nextLine().trim();
                    bk.setAbonelikAktifMi(!ab.isEmpty() && Character.toUpperCase(ab.charAt(0)) == 'E');
                    k = bk;
                } else {
                    System.out.print("Sirket Adi: ");
                    String sirket = scanner.nextLine().trim();
                    System.out.print("Vergi No: ");
                    String vergiNo = scanner.nextLine().trim();
                    int filoSayisi = tamSayiOku(scanner, "Filo Arac Sayisi: ");
                    double oran = ondalikliSayiOku(scanner, "Kurumsal Indirim Orani (0.0 - 0.50, orn. 0.15): ");
                    k = new KurumsalFiloKullanici(yeniId, adSoyad, bakiye, tel, sirket, vergiNo, filoSayisi, oran);
                }

                yonetici.kullaniciKaydet(k);
                System.out.println(YESIL + "Kullanici eklendi! Kullanici ID'niz: " + yeniId + " | " + k + RESET);
            } else if (alt == 2) {
                List<Kullanici> liste = yonetici.getKullaniciDeposu().tumunuGetir();
                if (liste.isEmpty()) {
                    System.out.println(SARI + "Sistemde kayitli kullanici yok." + RESET);
                    return;
                }
                System.out.println("\nKayitli Kullanicilar:");
                for (int i = 0; i < liste.size(); i++) {
                    System.out.println((i + 1) + ". " + liste.get(i));
                }
                int sec = tamSayiOku(scanner, "Kullanici numarasi secin (0: Iptal): ");
                if (sec == 0) {
                    return;
                }
                if (sec < 1 || sec > liste.size()) {
                    System.out.println(SARI + "Gecersiz kullanici numarasi." + RESET);
                    return;
                }
                Kullanici k = liste.get(sec - 1);
                double tutar = ondalikliSayiOku(scanner, "Yuklenecek Tutar (TL, 0: Iptal): ");
                if (tutar == 0) {
                    return;
                }
                k.bakiyeYukle(tutar);
                yonetici.verileriKaydet();
                DosyaIslemleri.logEkle("BILGI", "Bakiye yuklendi (" + k.getKullaniciId() + "): +" + tutar + " TL");
                System.out.println(YESIL + "Guncel bakiye: " + k.getBakiye() + " TL" + RESET);
            } else if (alt == 3) {
                List<Kullanici> liste = yonetici.getKullaniciDeposu().tumunuGetir();
                if (liste.isEmpty()) {
                    System.out.println(SARI + "Sistemde kayitli kullanici yok." + RESET);
                    return;
                }
                System.out.println("\nKayitli Kullanicilar:");
                for (int i = 0; i < liste.size(); i++) {
                    System.out.println((i + 1) + ". " + liste.get(i));
                }
                int sec = tamSayiOku(scanner, "Silinecek kullanici numarasi (0: Iptal): ");
                if (sec == 0) {
                    return;
                }
                if (sec < 1 || sec > liste.size()) {
                    System.out.println(SARI + "Gecersiz kullanici numarasi." + RESET);
                    return;
                }
                Kullanici silinecek = liste.get(sec - 1);
                if (yonetici.kullaniciSil(silinecek.getKullaniciId())) {
                    System.out.println(YESIL + "Kullanici silindi: " + silinecek.getAdSoyad()
                            + " (ID: " + silinecek.getKullaniciId() + ")" + RESET);
                }
            } else {
                System.out.println(SARI + "Gecersiz alt secim." + RESET);
            }
        } catch (SoketUygunDegilException e) {
            System.out.println(KIRMIZI + "Islem Hatasi: " + e.getMessage() + RESET);
            DosyaIslemleri.logEkle("HATA", "Kullanici islem hatasi: " + e.getMessage());
        }
    }

    /** Araclari sarj veya kapasiteye gore siralar ve filo ozetini gosterir. */
    private static void aracListeleVeSiralaMenusu(Scanner scanner, IstasyonYoneticisi yonetici) {
        List<Arac> araclar = yonetici.getAracDeposu().tumunuGetir();
        if (araclar.isEmpty()) {
            System.out.println(SARI + "Sistemde kayitli arac yok." + RESET);
            return;
        }
        System.out.println("\n1: Sarj Yuzdesine Gore Sirala");
        System.out.println("2: Batarya Kapasitesine Gore Sirala");
        System.out.println("3: %30 Alti Acil Sarj Gerekenler & Filo Ortalamasi");
        System.out.println("0: Ana Menuye Don");
        int secim = tamSayiOku(scanner, "Seciminiz (0-3): ");
        if (secim == 0) {
            return;
        }

        if (secim == 1 || secim == 2) {
            int yon = tamSayiOku(scanner, "1: Artan | 2: Azalan | 0: Iptal -> ");
            if (yon == 0) {
                return;
            }
            if (yon != 1 && yon != 2) {
                System.out.println(SARI + "Gecersiz siralama yonu." + RESET);
                return;
            }

            if (secim == 1) {
                Comparator<Arac> cmp = new AracSarjComparator();
                yonetici.getAracDeposu().karsilastiriciIleSirala(yon == 2 ? cmp.reversed() : cmp);
                for (Arac a : araclar) {
                    a.durumRaporuVer();
                }
            } else {
                Comparator<Arac> cmp = new Comparator<Arac>() {
                    @Override
                    public int compare(Arac a1, Arac a2) {
                        return Double.compare(a1.getBataryaKapasitesi(), a2.getBataryaKapasitesi());
                    }
                };
                yonetici.getAracDeposu().karsilastiriciIleSirala(yon == 2 ? cmp.reversed() : cmp);
                Arac[] dizi = araclar.toArray(new Arac[0]);
                VeriDeposu.genelYazdir(dizi);
            }
        } else if (secim == 3) {
            List<Arac> acilAraclar = araclar.stream()
                    .filter(a -> a.getSarjYuzdesi() < 30.0)
                    .collect(Collectors.toList());
            double ortalamaSarj = araclar.stream()
                    .mapToDouble(Arac::getSarjYuzdesi)
                    .average()
                    .orElse(0.0);
            System.out.printf(CYAN + "Filo Ortalama Sarj: %%%.2f | Acil Sarj Gereken Arac Sayisi: %d%n" + RESET,
                    ortalamaSarj, acilAraclar.size());
            acilAraclar.forEach(Arac::durumRaporuVer);
        } else {
            System.out.println(SARI + "Gecersiz secim." + RESET);
        }
    }

    /** Kullanicilari bakiye veya ada gore siralayip toplam bakiyeyi raporlar. */
    private static void kullaniciListeleVeSiralaMenusu(Scanner scanner, IstasyonYoneticisi yonetici) {
        List<Kullanici> liste = yonetici.getKullaniciDeposu().tumunuGetir();
        if (liste.isEmpty()) {
            System.out.println(SARI + "Sistemde kayitli kullanici yok." + RESET);
            return;
        }
        int secim = tamSayiOku(scanner, "1: Bakiyeye Gore Sirala | 2: Ada Gore Sirala | 0: Iptal -> ");
        if (secim == 0) {
            return;
        }
        if (secim != 1 && secim != 2) {
            System.out.println(SARI + "Gecersiz secim." + RESET);
            return;
        }
        int yon = tamSayiOku(scanner, secim == 1
                ? "1: Artan | 2: Azalan | 0: Iptal -> "
                : "1: A-Z (Artan) | 2: Z-A (Azalan) | 0: Iptal -> ");
        if (yon == 0) {
            return;
        }
        if (yon != 1 && yon != 2) {
            System.out.println(SARI + "Gecersiz siralama yonu." + RESET);
            return;
        }

        if (secim == 1) {
            VeriDeposu.dogalSirala(liste);
            if (yon == 2) {
                Collections.reverse(liste);
            }
        } else {
            Comparator<Kullanici> cmp = new KullaniciAdComparator();
            yonetici.getKullaniciDeposu().karsilastiriciIleSirala(yon == 2 ? cmp.reversed() : cmp);
        }

        VeriDeposu.listeYazdir(liste);
        List<Double> bakiyeler = new ArrayList<>();
        for (Kullanici k : liste) {
            bakiyeler.add(k.getBakiye());
        }
        System.out.printf(CYAN + "Tum Kullanicilarin Toplam Bakiyesi: %.2f TL%n" + RESET,
                VeriDeposu.toplamHesapla(bakiyeler));
    }

    /** Iki asamali sokete arac baglama ve kupon destekli odeme/bitirme akisini yonetir. */
    private static void tekilSarjMenusu(Scanner scanner, IstasyonYoneticisi yonetici) {
        System.out.println("\n--- Sarj & Soket Yonetimi ---");
        int alt = tamSayiOku(scanner, "1: Araci Sokete Bagla | 2: Sarji Bitir & Ode | 0: Ana Menuye Don -> ");
        if (alt == 0) {
            return;
        }

        if (alt == 1) {
            List<Arac> araclar = yonetici.getAracDeposu().tumunuGetir();
            if (araclar.isEmpty()) {
                System.out.println(SARI + "Once en az bir arac kaydedin." + RESET);
                return;
            }
            System.out.println("\nKayitli Araclar:");
            for (int i = 0; i < araclar.size(); i++) {
                Arac a = araclar.get(i);
                System.out.println((i + 1) + ". " + a + (a.isSarjdaMi() ? SARI + " [SARJDA]" + RESET : ""));
            }
            int aracSecim = tamSayiOku(scanner, "Arac numarasi secin (0: Iptal): ");
            if (aracSecim == 0) {
                return;
            }
            if (aracSecim < 1 || aracSecim > araclar.size()) {
                System.out.println(SARI + "Gecersiz arac numarasi." + RESET);
                return;
            }
            Arac secilenArac = araclar.get(aracSecim - 1);

            yonetici.soketHaritasiniGoster();
            System.out.print("Baglanacak Bos Soket ID (orn. A-1 veya B-2 | 0: Iptal): ");
            String noktaId = scanner.nextLine().trim().toUpperCase();
            if (noktaId.equals("0")) {
                return;
            }

            try {
                yonetici.soketeAracBagla(secilenArac.getPlaka(), noktaId);
                System.out.println(YESIL + secilenArac.getPlaka() + " basariyla " + noktaId
                        + " soketine baglandi. (Durumu 5. menuden gorebilirsiniz)" + RESET);
            } catch (SoketUygunDegilException e) {
                System.out.println(KIRMIZI + "Soket Hatasi: " + e.getMessage() + RESET);
            }
        } else if (alt == 2) {
            List<SarjNoktasi> doluSoketler = new ArrayList<>();
            for (SarjNoktasi sn : yonetici.getSarjNoktalari()) {
                if (sn.isDoluMu()) {
                    doluSoketler.add(sn);
                }
            }
            if (doluSoketler.isEmpty()) {
                System.out.println(SARI + "Su an sarjda olan arac yok." + RESET);
                return;
            }
            System.out.println("\nAktif (Dolu) Soketler:");
            for (int i = 0; i < doluSoketler.size(); i++) {
                System.out.println((i + 1) + ". " + doluSoketler.get(i));
            }
            int soketSecim = tamSayiOku(scanner, "Bitirilecek soket numarasi (0: Iptal): ");
            if (soketSecim == 0) {
                return;
            }
            if (soketSecim < 1 || soketSecim > doluSoketler.size()) {
                System.out.println(SARI + "Gecersiz soket secimi." + RESET);
                return;
            }
            SarjNoktasi secilenSoket = doluSoketler.get(soketSecim - 1);
            Arac arac = secilenSoket.getBagliArac();

            List<Kullanici> kullanicilar = yonetici.getKullaniciDeposu().tumunuGetir();
            if (kullanicilar.isEmpty()) {
                System.out.println(SARI + "Odeme icin once bir kullanici kaydedin." + RESET);
                return;
            }
            System.out.println("\nOdeme Yapacak Kullanici:");
            for (int i = 0; i < kullanicilar.size(); i++) {
                System.out.println((i + 1) + ". " + kullanicilar.get(i));
            }
            int kulSecim = tamSayiOku(scanner, "Kullanici numarasi (0: Iptal): ");
            if (kulSecim == 0) {
                return;
            }
            if (kulSecim < 1 || kulSecim > kullanicilar.size()) {
                System.out.println(SARI + "Gecersiz kullanici secimi." + RESET);
                return;
            }
            Kullanici secilenKul = kullanicilar.get(kulSecim - 1);

            double bosKapasite = arac.getBataryaKapasitesi() * (100.0 - arac.getSarjYuzdesi()) / 100.0;
            System.out.printf("%nEnerji Secimi (Maks %.1f kWh):%n", bosKapasite);
            System.out.println("1. Hizli Dolum (+15 kWh)");
            System.out.println("2. Orta Dolum  (+30 kWh)");
            System.out.printf("3. Tam Doldur  (%.1f kWh -> %%100)%n", bosKapasite);
            System.out.println("4. Ozel kWh Gir");
            System.out.println("0. Iptal");
            int paket = tamSayiOku(scanner, "Seciminiz (0-4): ");
            if (paket == 0) {
                return;
            }

            double kwh;
            if (paket == 1) {
                kwh = Math.min(15.0, bosKapasite);
            } else if (paket == 2) {
                kwh = Math.min(30.0, bosKapasite);
            } else if (paket == 3) {
                kwh = bosKapasite;
            } else if (paket == 4) {
                kwh = ondalikliSayiOku(scanner, "Yuklenecek Enerji (kWh): ");
            } else {
                System.out.println(SARI + "Gecersiz paket secimi." + RESET);
                return;
            }

            if (kwh <= 0 || kwh > bosKapasite + 0.01) {
                System.out.println(SARI + "Gecersiz enerji miktari!" + RESET);
                return;
            }

            System.out.print("Indirim kuponunuz var mi? (Kupon kodu girin veya bos birakip Enter): ");
            String kuponKodu;
            while (true) {
                System.out.print("Indirim kuponunuz var mi? (Kod girin | Kuponsuz icin Enter | Iptal icin 0): ");
                kuponKodu = scanner.nextLine().trim();
                if (kuponKodu.equals("0")) {
                    System.out.println(SARI + "Odeme iptal edildi." + RESET);
                    return;
                }
                try {
                    UcretHesaplayici.kuponIndirimOraniGetir(kuponKodu);
                    break;
                } catch (IllegalArgumentException e) {
                    System.out.println(KIRMIZI + "Kupon Hatasi: " + e.getMessage() + " Tekrar deneyin." + RESET);
                }
            }

            try {
                String sonuc = yonetici.sarjiBitirVeOde(
                        secilenSoket.getNoktaId(), secilenKul.getKullaniciId(), kwh, kuponKodu);
                System.out.println(YESIL + "Sarj Tamamlandi -> " + sonuc + RESET);
            } catch (BakiyeYetersizException e) {
                System.out.println(KIRMIZI + "Odeme Basarisiz: " + e.getMessage()
                        + " (Eksik: " + e.getEksikTutar() + " TL)" + RESET);
            } catch (SoketUygunDegilException | IllegalArgumentException e) {
                System.out.println(KIRMIZI + "Islem Hatasi: " + e.getMessage() + RESET);
            } catch (Exception e) {
                System.out.println(KIRMIZI + "Genel Hata: " + e.getMessage() + RESET);
            }
        } else {
            System.out.println(SARI + "Gecersiz secim." + RESET);
        }
    }

    /** Uc arac ve bir izleyici thread ile es zamanli sarj simulasyonunu calistirir. */
    private static void esZamanliSimulasyonMenusu(IstasyonYoneticisi yonetici) {
        System.out.println(CYAN + "\n=== Es Zamanli Sarj Simulasyonu (3x120 kW / 300 kW Istasyon Kapasitesi) ===" + RESET);
        List<Arac> hedefler = new ArrayList<>(yonetici.getAracDeposu().tumunuGetir());

        while (hedefler.size() < 3) {
            int sira = hedefler.size() + 1;
            hedefler.add(new ElektrikliOtomobil("38 SIM 0" + sira, 80.0, 20.0 * sira, true));
        }

        String[] soketler = {"B-1", "B-2", "B-3"};
        Thread[] threadler = new Thread[3];
        IstasyonIzleyiciThread izleyici = new IstasyonIzleyiciThread(800);
        izleyici.start();

        for (int i = 0; i < 3; i++) {
            SarjSimulasyonu gorev = new SarjSimulasyonu(hedefler.get(i), soketler[i], 120, 3);
            threadler[i] = new Thread(gorev, "Sarj-Unit-" + (i + 1));
            threadler[i].start();
        }

        try {
            for (int i = 0; i < threadler.length; i++) {
                threadler[i].join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println(KIRMIZI + "Simulasyon beklemesi kesildi!" + RESET);
        } finally {
            izleyici.izlemeyiDurdur();
            try {
                izleyici.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println(YESIL + "Es zamanli sarj simulasyonu basariyla tamamlandi." + RESET);
    }

    /** Plaka arama/analiz, arac guncelleme, silme ve sarj gecmisi alt menusunu yonetir. */
    private static void plakaYonetimiVeGecmisMenusu(Scanner scanner, IstasyonYoneticisi yonetici) {
        System.out.println("\n1: Plaka Ara & Il Kodu Analizi | 2: Arac Guncelle | 3: Arac Sil | 4: Sarj Gecmisi | 0: Iptal");
        int alt = tamSayiOku(scanner, "Alt Secim: ");
        if (alt == 0) {
            return;
        }

        if (alt == 1) {
            System.out.print("Aranacak metin/plaka (0: Iptal): ");
            String aranan = scanner.nextLine().trim().toLowerCase();
            if (aranan.equals("0")) {
                return;
            }
            boolean bulundu = false;
            for (Arac a : yonetici.getAracDeposu().tumunuGetir()) {
                String plakaKucuk = a.getPlaka().toLowerCase();
                if (!plakaKucuk.contains(aranan)) {
                    continue;
                }
                bulundu = true;
                String ilKodu = PlakaYardimcisi.ilKoduBul(a.getPlaka());
                String ilAdi = PlakaYardimcisi.ilAdiBul(a.getPlaka());
                int ilkBosluk = a.getPlaka().indexOf(' ');
                System.out.println(YESIL + "Bulundu -> " + a + " | Il: " + ilKodu + " - " + ilAdi
                        + (ilkBosluk > 0 ? " | Standart Format" : "") + RESET);
            }
            if (!bulundu) {
                System.out.println(SARI + "Eslesen arac bulunamadi." + RESET);
            }
        } else if (alt == 2) {
            System.out.print("Guncellenecek aracin plakasi (0: Iptal): ");
            String plaka = scanner.nextLine().trim();
            if (plaka.equals("0")) {
                return;
            }
            Arac mevcut = yonetici.aracBul(plaka);
            if (mevcut == null) {
                System.out.println(SARI + "Arac bulunamadi." + RESET);
                return;
            }
            double yeniYuzde = ondalikliSayiOku(scanner, "Yeni Sarj Yuzdesi (0-100): ");
            try {
                Arac guncel = (mevcut instanceof ElektrikliOtomobil)
                        ? new ElektrikliOtomobil(mevcut.getPlaka(), mevcut.getBataryaKapasitesi(),
                        yeniYuzde, ((ElektrikliOtomobil) mevcut).isHizliSarjDestegi())
                        : new ElektrikliTicariArac(mevcut.getPlaka(), mevcut.getBataryaKapasitesi(),
                        yeniYuzde, ((ElektrikliTicariArac) mevcut).getYukKapasitesi());
                yonetici.aracGuncelle(plaka, guncel);
                System.out.println(YESIL + "Arac guncellendi: " + guncel + RESET);
            } catch (SoketUygunDegilException e) {
                System.out.println(KIRMIZI + "Guncelleme Hatasi: " + e.getMessage() + RESET);
            }
        } else if (alt == 3) {
            System.out.print("Silinecek aracin plakasi (0: Iptal): ");
            String plaka = scanner.nextLine().trim();
            if (plaka.equals("0")) {
                return;
            }
            System.out.println(yonetici.aracSil(plaka)
                    ? YESIL + "Arac silindi." + RESET
                    : SARI + "Arac bulunamadi." + RESET);
        } else if (alt == 4) {
            yonetici.gecmisiGoster();
        } else {
            System.out.println(SARI + "Gecersiz secim." + RESET);
        }
    }

    /** Gece tarifesi, aktif/suresi dolmus kuponlar ve ornek ucret hesaplamalarini gosterir. */
    private static void tarifeVeKampanyaMenusu(Scanner scanner) {
        System.out.println("\n--- Tarife & Kampanya Hesaplayici ---");
        boolean geceMi = TarihYardimcisi.geceTarifesiMi(LocalDateTime.now());

        System.out.println("Anlik Zaman: " + TarihYardimcisi.simdikiZaman());
        System.out.println("Gece Indirimi (22:00-06:00): " + (geceMi ? YESIL + "AKTIF (%15)" : SARI + "PASIF") + RESET);

        System.out.println("\nTanimli Kupon / Kampanya Kodlari:");
        Map<String, LocalDate> bitisler = UcretHesaplayici.getKuponBitisTarihleri();
        for (Map.Entry<String, Double> giris : UcretHesaplayici.getKuponOranlari().entrySet()) {
            LocalDate bitis = bitisler.get(giris.getKey());
            boolean gecerli = TarihYardimcisi.kampanyaGecerliMi(bitis);
            System.out.println("  - " + giris.getKey() + " : %" + (int) (giris.getValue() * 100)
                    + " indirim | Son Tarih: " + bitis + " -> "
                    + (gecerli ? YESIL + "GECERLI" : KIRMIZI + "SURESI DOLDU") + RESET);
        }

        double kwh;
        int alt = tamSayiOku(scanner, "\n1: Tahmini Ucret Hesapla | 2: Yeni Kupon Tanimla | 0: Ana Menuye Don -> ");
        if (alt == 0) {
            return;
        }
        if (alt == 1) {
            kwh = ondalikliSayiOku(scanner, "Tahmini enerji (kWh, 0: Iptal): ");
            if (kwh == 0) {
                return;
            }
            System.out.println("AC Standart Tutar : " + UcretHesaplayici.tutarHesapla(kwh, 'A') + " TL");
            System.out.println("DC Hizli Tutar    : " + UcretHesaplayici.tutarHesapla(kwh, 'D') + " TL");
            System.out.println("DC Gece Tarifesi  : " + UcretHesaplayici.tutarHesapla(kwh, 'D', true) + " TL");
            System.out.println("Ucretsiz Kupon (0): " + UcretHesaplayici.tutarHesapla(kwh, 0.0) + " TL");
        } else if (alt == 2) {
            System.out.print("Yeni Kupon Kodu (orn. BAHAR20 | 0: Iptal): ");
            String kod = scanner.nextLine().trim().toUpperCase();
            if (kod.equals("0")) {
                return;
            }
            double yuzde = ondalikliSayiOku(scanner, "Indirim Yuzdesi (1-100, orn. 20): ");
            int gun = tamSayiOku(scanner, "Gecerlilik Suresi (Gun, orn. 10): ");
            try {
                UcretHesaplayici.kuponTanimla(kod, yuzde / 100.0, gun);
                DosyaIslemleri.logEkle("BILGI", "Yeni kupon tanimlandi: " + kod + " (%" + (int) yuzde + ", " + gun + " gun)");
                System.out.println(YESIL + "Kupon basariyla tanimlandi: " + kod + " (%" + (int) yuzde
                        + " indirim, Son Tarih: " + TarihYardimcisi.tarihHesapla(LocalDate.now(), gun) + ")" + RESET);
            } catch (IllegalArgumentException e) {
                System.out.println(KIRMIZI + "Kupon Hatasi: " + e.getMessage() + RESET);
            }
        } else {
            System.out.println(SARI + "Gecersiz secim." + RESET);
        }
    }

    /** Kullanici ekran ciktisini okuyabilsin diye Enter tusuna basana kadar bekler. */
    private static void devamIcinBekle(Scanner scanner) {
        System.out.print(CYAN + "\nAna menuye donmek icin Enter'a basin..." + RESET);
        scanner.nextLine();
    }

    /** Hatali girislerde cokmeden kullanicidan gecerli tam sayi okur. */
    private static int tamSayiOku(Scanner scanner, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println(KIRMIZI + "Hatali giris! Lutfen bir tam sayi girin." + RESET);
            }
        }
    }

    /** Hatali veya bos girislerde cokmeden kullanicidan gecerli ondalikli sayi okur. */
    private static double ondalikliSayiOku(Scanner scanner, String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String satir = scanner.nextLine().trim().replace(',', '.');
            if (satir.isEmpty()) {
                System.out.println(KIRMIZI + "Bos giris yapilamaz! Sayisal bir deger girin." + RESET);
                continue;
            }
            try (Scanner satirTarayici = new Scanner(satir).useLocale(Locale.US)) {
                double deger = satirTarayici.nextDouble();
                if (satirTarayici.hasNext()) {
                    throw new InputMismatchException();
                }
                return deger;
            } catch (InputMismatchException e) {
                System.out.println(KIRMIZI + "Hatali giris! Lutfen sayisal bir deger girin (orn. 25.5)." + RESET);
            }
        }
    }
}
