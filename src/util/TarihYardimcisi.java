package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Sistem genelindeki tarih ve saat bicimlendirme, gece tarifesi kontrolu,
 * kampanya gecerliligi ve gun ekleme/cikarma hesaplamalarini yuruten
 * yardimci (utility) siniftir.
 *
 * @author Yiğit Efe KURAN
 */
public final class TarihYardimcisi {

    /** Gece tarifesi baslangic saati (22:00). */
    public static final LocalTime GECE_BASLANGIC = LocalTime.of(22, 0);

    /** Gece tarifesi bitis saati (06:00). */
    public static final LocalTime GECE_BITIS = LocalTime.of(6, 0);

    /** Log ve ekran ciktilari icin standart tarih-saat formati. */
    public static final DateTimeFormatter TARIH_SAAT_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    /** Utility sinifindan nesne uretilmesini engellemek icin private yapici. */
    private TarihYardimcisi() {
    }

    /**
     * Verilen zaman damgasinin gece tarifesi araliginda (22:00 - 06:00)
     * olup olmadigini kontrol eder.
     *
     * @param zaman kontrol edilecek tarih ve saat
     * @return gece tarifesi aktifse true, aksi halde false
     */
    public static boolean geceTarifesiMi(LocalDateTime zaman) {
        if (zaman == null) {
            return false;
        }
        LocalTime saat = zaman.toLocalTime();
        return !saat.isBefore(GECE_BASLANGIC) || saat.isBefore(GECE_BITIS);
    }

    /**
     * Anlik tarih ve saati standart metin biciminde dondurur.
     *
     * @return dd.MM.yyyy HH:mm:ss biciminde zaman metni
     */
    public static String simdikiZaman() {
        return LocalDateTime.now().format(TARIH_SAAT_FORMATI);
    }

    /**
     * Verilen kampanya veya kupon bitis tarihinin bugun itibariyla gecerli olup
     * olmadigini kontrol eder.
     *
     * @param bitisTarihi kampanyanin son gecerlilik tarihi
     * @return gecerliyse true, suresi dolduysa veya null ise false
     */
    public static boolean kampanyaGecerliMi(LocalDate bitisTarihi) {
        if (bitisTarihi == null) {
            return false;
        }
        return !LocalDate.now().isAfter(bitisTarihi);
    }

    /**
     * Baslangic tarihine belirtilen gun sayisini ekleyerek veya cikararak hedef tarihi hesaplar.
     *
     * @param baslangic referans tarih
     * @param gunFarki  eklenecek (+) veya cikarilacak (-) gun sayisi
     * @return hesaplanan yeni tarih
     */
    public static LocalDate tarihHesapla(LocalDate baslangic, long gunFarki) {
        if (baslangic == null) {
            throw new IllegalArgumentException("Baslangic tarihi null olamaz!");
        }
        return baslangic.plusDays(gunFarki);
    }
}
