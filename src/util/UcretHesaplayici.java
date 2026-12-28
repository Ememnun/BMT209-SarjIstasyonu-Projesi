package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Elektrikli arac sarj ucretlendirmesi, gece indirimi, kupon/kampanya dogrulamasi,
 * KDV, sadakat puani ve fatura numarasi uretimi islemlerini yoneten yardimci (utility) siniftir.
 * Kalitimi engellemek icin {@code final}, nesne uretimini engellemek icin {@code private} yapicilidir.
 *
 * @author Yiğit Efe KURAN
 */
public final class UcretHesaplayici {

    /** AC sarj kWh birim fiyati (TL). */
    public static final double AC_BIRIM_FIYAT = 9.80;

    /** DC hizli sarj kWh birim fiyati (TL). */
    public static final double DC_BIRIM_FIYAT = 13.55;

    /** Yasal KDV orani (%20). */
    public static final float KDV_ORANI = 0.20f;

    /** Gece tarifesi indirim orani (%15). */
    public static final double GECE_INDIRIMI = 0.15;

    /** Fatura numarasi seri on eki. */
    public static final String FATURA_SERI = "EVS";

    /** Dosyadan yuklenip her faturada artan son fatura sira numarasi. */
    private static long sonFaturaNo;

    /** Sistemde tanimli indirim kuponu oranlari. */
    private static final Map<String, Double> KUPON_ORANLARI;

    /** Sistemde tanimli kuponlarin son kullanim tarihleri. */
    private static final Map<String, LocalDate> KUPON_BITIS_TARIHLERI;

    static {
        sonFaturaNo = 0L;
        KUPON_ORANLARI = new LinkedHashMap<>();
        KUPON_BITIS_TARIHLERI = new LinkedHashMap<>();

        KUPON_ORANLARI.put("BEDAVA100", 1.00);
        KUPON_BITIS_TARIHLERI.put("BEDAVA100", TarihYardimcisi.tarihHesapla(LocalDate.now(), 7));

        KUPON_ORANLARI.put("YENI25", 0.25);
        KUPON_BITIS_TARIHLERI.put("YENI25", TarihYardimcisi.tarihHesapla(LocalDate.now(), 15));

        KUPON_ORANLARI.put("KIS15", 0.15);
        KUPON_BITIS_TARIHLERI.put("KIS15", TarihYardimcisi.tarihHesapla(LocalDate.now(), 30));

        KUPON_ORANLARI.put("ESKI50", 0.50);
        KUPON_BITIS_TARIHLERI.put("ESKI50", TarihYardimcisi.tarihHesapla(LocalDate.now(), -3));
    }

    /** Utility sinifindan nesne uretilmesini engellemek icin private yapici. */
    private UcretHesaplayici() {
    }

    /**
     * Guncel son fatura sira numarasini dondurur.
     *
     * @return son fatura sira numarasi
     */
    public static long getSonFaturaNo() {
        return sonFaturaNo;
    }

    /**
     * Program acilisinda dosyadan okunan son fatura numarasini sayaca aktarir.
     * Dis paketlerden keyfi sifirlamayi onlemek icin paket ici (default) erisimlidir.
     *
     * @param yeniNo dosyadan yuklenen son fatura sira numarasi
     */
    static void sonFaturaGuncelle(long yeniNo) {
        if (yeniNo >= 0) {
            sonFaturaNo = yeniNo;
        }
    }

    /**
     * Tanimli kupon oranlarini salt okunur harita olarak dondurur.
     *
     * @return kupon kodu -> indirim orani haritasi
     */
    public static Map<String, Double> getKuponOranlari() {
        return Collections.unmodifiableMap(KUPON_ORANLARI);
    }

    /**
     * Tanimli kuponlarin son kullanim tarihlerini salt okunur harita olarak dondurur.
     *
     * @return kupon kodu -> bitis tarihi haritasi
     */
    public static Map<String, LocalDate> getKuponBitisTarihleri() {
        return Collections.unmodifiableMap(KUPON_BITIS_TARIHLERI);
    }

    /**
     * Girilen kupon kodunun varligini ve gecerlilik tarihini dogrular.
     *
     * @param kuponKodu kullanicinin girdigi kupon kodu (bos/null olabilir)
     * @return indirim orani (0.0 ile 1.0 arasi)
     */
    public static double kuponIndirimOraniGetir(String kuponKodu) {
        if (kuponKodu == null || kuponKodu.trim().isEmpty()) {
            return 0.0;
        }
        String kod = kuponKodu.trim().toUpperCase();
        if (!KUPON_ORANLARI.containsKey(kod)) {
            throw new IllegalArgumentException("Gecersiz kupon kodu: " + kod);
        }
        LocalDate bitis = KUPON_BITIS_TARIHLERI.get(kod);
        if (!TarihYardimcisi.kampanyaGecerliMi(bitis)) {
            throw new IllegalArgumentException(kod + " kuponunun son kullanim tarihi gecmistir (" + bitis + ")!");
        }
        return KUPON_ORANLARI.get(kod);
    }

    /**
     * Sisteme yeni bir indirim kuponu ve gecerlilik suresi tanimlar.
     *
     * @param kuponKodu           yeni kupon kodu (orn. BAHAR20)
     * @param indirimOrani        0.0 ile 1.0 arasinda indirim orani
     * @param gecerlilikGunSayisi bugunden itibaren gecerli olacagi gun sayisi
     */
    public static synchronized void kuponTanimla(String kuponKodu, double indirimOrani, long gecerlilikGunSayisi) {
        if (kuponKodu == null || kuponKodu.trim().isEmpty()) {
            throw new IllegalArgumentException("Kupon kodu bos olamaz!");
        }
        if (indirimOrani <= 0.0 || indirimOrani > 1.0) {
            throw new IllegalArgumentException("Indirim yuzdesi 1 ile 100 arasinda olmalidir!");
        }
        if (gecerlilikGunSayisi < 0) {
            throw new IllegalArgumentException("Gecerlilik gun sayisi negatif olamaz!");
        }
        String kod = kuponKodu.trim().toUpperCase();
        KUPON_ORANLARI.put(kod, indirimOrani);
        KUPON_BITIS_TARIHLERI.put(kod, TarihYardimcisi.tarihHesapla(LocalDate.now(), gecerlilikGunSayisi));
    }

    /**
     * Soket tipine gore ('A' = AC, 'D' = DC) birim fiyati belirler.
     *
     * @param soketTipi soket tipi karakteri
     * @return ilgili soket tipinin kWh birim fiyati
     */
    private static double birimFiyatBul(char soketTipi) {
        if (Character.toUpperCase(soketTipi) == 'A') {
            return AC_BIRIM_FIYAT;
        } else if (Character.toUpperCase(soketTipi) == 'D') {
            return DC_BIRIM_FIYAT;
        } else {
            throw new IllegalArgumentException("Soket tipi hatali!");
        }
    }

    /**
     * Ham tutara belirtilen oranda indirim uygular.
     *
     * @param hamTutar     indirim oncesi tutar
     * @param indirimOrani 0.0 - 1.0 arasinda indirim orani
     * @return indirim dusulmus tutar
     */
    public static double indirimUygula(double hamTutar, double indirimOrani) {
        if (hamTutar < 0.0 || indirimOrani < 0.0 || indirimOrani > 1.0) {
            throw new IllegalArgumentException("Tutar negatif olamaz, indirim orani 0-1 araliginda olmalidir!");
        }
        return Math.max(0.0, hamTutar - (hamTutar * indirimOrani));
    }

    /**
     * Indirim sonrasi net tutara KDV ekler (float KDV_ORANI double'a implicit donusur).
     *
     * @param netTutar KDV oncesi net tutar
     * @return KDV dahil tutar
     */
    public static double kdvEkle(double netTutar) {
        if (netTutar < 0.0) {
            throw new IllegalArgumentException("Net tutar negatif olamaz!");
        }
        return netTutar + (netTutar * KDV_ORANI);
    }

    /**
     * Tutari iki ondalik basamaga yuvarlar (paket ici yardimci metot).
     *
     * @param tutar yuvarlanacak tutar
     * @return iki ondalik basamaga yuvarlanmis tutar
     */
    static double ikiBasamagaYuvarla(double tutar) {
        return Math.round(tutar * 100.0) / 100.0;
    }

    /**
     * Overload 1: Anlik saate gore gece tarifesini otomatik kontrol ederek tutar hesaplar.
     *
     * @param harcananKwh tuketilen enerji (kWh)
     * @param soketTipi   soket tipi ('A' veya 'D')
     * @return KDV dahil yuvarlanmis tutar (TL)
     */
    public static double tutarHesapla(double harcananKwh, char soketTipi) {
        boolean geceMi = TarihYardimcisi.geceTarifesiMi(LocalDateTime.now());
        return tutarHesapla(harcananKwh, soketTipi, geceMi);
    }

    /**
     * Overload 2: Ozel birim fiyatla (ucretsiz kuponda 0.0 dahil) KDV dahil tutar hesaplar.
     *
     * @param harcananKwh tuketilen enerji (kWh)
     * @param birimFiyat  kWh birim fiyati (TL)
     * @return KDV dahil yuvarlanmis tutar (TL)
     */
    public static double tutarHesapla(double harcananKwh, double birimFiyat) {
        if (harcananKwh < 0.0 || birimFiyat < 0.0) {
            throw new IllegalArgumentException("Birim fiyat ya da harcanan enerji 0'dan az olamaz!");
        }
        double hamTutar = harcananKwh * birimFiyat;
        return ikiBasamagaYuvarla(kdvEkle(hamTutar));
    }

    /**
     * Overload 3: Soket tipi ve gece indirimi durumuna gore (once indirim, sonra KDV) tutar hesaplar.
     *
     * @param harcananKwh    tuketilen enerji (kWh)
     * @param soketTipi      soket tipi ('A' veya 'D')
     * @param geceTarifesiMi gece indirimi uygulanip uygulanmayacagi
     * @return KDV dahil yuvarlanmis tutar (TL)
     */
    public static double tutarHesapla(double harcananKwh, char soketTipi, boolean geceTarifesiMi) {
        if (harcananKwh < 0.0) {
            throw new IllegalArgumentException("Harcanan enerji 0'dan az olamaz!");
        }
        double netTutar = harcananKwh * birimFiyatBul(soketTipi);
        if (geceTarifesiMi) {
            netTutar = indirimUygula(netTutar, GECE_INDIRIMI);
        }
        return ikiBasamagaYuvarla(kdvEkle(netTutar));
    }

    /**
     * Es zamanli erisimlere karsi guvenli bicimde standart formatli fatura numarasi uretir.
     *
     * @return benzersiz fatura numarasi (orn. EVS-2026-0001)
     */
    public static synchronized String yeniFaturaNoUret() {
        sonFaturaNo++;
        int yil = LocalDate.now().getYear();
        return FATURA_SERI + "-" + yil + "-" + String.format("%04d", sonFaturaNo);
    }

    /**
     * Odenen tutar, tarife kodu ve bonus carpanina gore sadakat puani hesaplar.
     *
     * @param odenenTutar odenen tutar (TL)
     * @param tarifeKodu  1 = AC/Standart, 2 = DC/Hizli tarife
     * @param bonusCarpan her 50 TL dilimi icin puan carpani
     * @return kazanilan toplam sadakat puani
     */
    public static Integer sadakatPuaniHesapla(double odenenTutar, byte tarifeKodu, short bonusCarpan) {
        if (odenenTutar < 0.0 || bonusCarpan < 0) {
            throw new IllegalArgumentException("Tutar ve bonus carpani negatif olamaz!");
        }
        int tamTutar = (int) odenenTutar;
        int puan = ((tamTutar / 50) * bonusCarpan) + ((tamTutar % 50) >= 25 ? 1 : 0);
        if (tarifeKodu == 2) {
            puan += 5;
        }
        return Integer.valueOf(puan);
    }
}
