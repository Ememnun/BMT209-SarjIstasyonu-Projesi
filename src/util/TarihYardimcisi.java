package util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class TarihYardimcisi {

    public static final LocalTime GECE_BASLANGIC= LocalTime.of(22,0);
    public static final LocalTime GECE_BITIS=LocalTime.of(6,0);
    public static final DateTimeFormatter TARIH_SAAT_FORMATI= DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private TarihYardimcisi() {}

    public static boolean geceTarifesiMi(LocalDateTime zaman){
        if(zaman==null){
            return false;
        }
        LocalTime saat=zaman.toLocalTime();
        return !saat.isBefore(TarihYardimcisi.GECE_BASLANGIC)||saat.isBefore(TarihYardimcisi.GECE_BITIS);
    }

    public static String simdikiZaman(){
        return LocalDateTime.now().format(TARIH_SAAT_FORMATI);
    }

    public static boolean kampanyaGecerliMi(LocalDate bitisTarihi){
        if(bitisTarihi==null){
            return false;
        }

        return !LocalDate.now().isAfter(bitisTarihi);
    }

    public static LocalDate tarihHesapla(LocalDate baslangic, long gunFarki) {
        if (baslangic == null) {
            throw new IllegalArgumentException("Baslangic tarihi null olamaz!");
        }
        return baslangic.plusDays(gunFarki);
    }
}
