package util;

import java.time.LocalDate;
import java.time.LocalDateTime;


public final class UcretHesaplayici {

    public static final double AC_BIRIM_FIYAT = 9.80;
    public static final double DC_BIRIM_FIYAT = 13.55;
    public static final float KDV_ORANI = 0.20f;
    public static final double GECE_INDIRIMI=0.15;
    public static final String FATURA_SERI="EVS";

    private static long sonFaturaNo;

    static {
        sonFaturaNo = 0L;
    }

    private UcretHesaplayici() {
    }

    public static long getSonFaturaNo() {
        return sonFaturaNo;
    }
    static void sonFaturaGuncelle(long yeniNo){
        if(yeniNo >=0){
            sonFaturaNo = yeniNo;
        }
    }

    private static double birimFiyatBul(char soketTipi){
        if(Character.toUpperCase(soketTipi)=='A'){
            return AC_BIRIM_FIYAT;
        }
        else if(Character.toUpperCase(soketTipi)=='D'){
            return DC_BIRIM_FIYAT;
        }
        else{
            throw new IllegalArgumentException("Soket tipi hatali!");
        }
    }

    public static double indirimUygula(double hamTutar, double indirimOrani) {
        if (hamTutar < 0.0 || indirimOrani < 0.0 || indirimOrani > 1.0) {
            throw new IllegalArgumentException("Tutar negatif olamaz, indirim orani 0-1 araliginda olmalidir!");
        }
        return Math.max(0.0, hamTutar - (hamTutar * indirimOrani));
    }

    public static double kdvEkle(double netTutar) {
        if (netTutar < 0.0) {
            throw new IllegalArgumentException("Net tutar negatif olamaz!");
        }
        return netTutar + (netTutar * KDV_ORANI);
    }

    static double ikiBasamagaYuvarla(double tutar) {
        return Math.round(tutar * 100.0) / 100.0;
    }


    public static double tutarHesapla(double harcananKwh, char soketTipi) {
        boolean geceMi = TarihYardimcisi.geceTarifesiMi(LocalDateTime.now());
        return tutarHesapla(harcananKwh, soketTipi, geceMi);
    }


    public static double tutarHesapla(double harcananKwh, double birimFiyat) {
        if (harcananKwh < 0.0 || birimFiyat < 0.0) {
            throw new IllegalArgumentException("Birim fiyat ya da harcanan enerji 0'dan az olamaz!");
        }
        double hamTutar = harcananKwh * birimFiyat;
        return ikiBasamagaYuvarla(kdvEkle(hamTutar));
    }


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
    public static synchronized String yeniFaturaNoUret() {
        sonFaturaNo++;
        int yil = LocalDate.now().getYear();
        return FATURA_SERI + "-" + yil + "-" + String.format("%04d", sonFaturaNo);
    }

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


