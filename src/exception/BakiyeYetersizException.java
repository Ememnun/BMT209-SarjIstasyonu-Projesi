package exception;

/**
 * Kullanicinin mevcut bakiyesinin yapilmak istenen sarj odemesi icin yetersiz kaldigi
 * durumlarda firlatilan kontrol edilen (checked) ozel istisna sinifi.
 */
public class BakiyeYetersizException extends Exception {
    private double eksikTutar;

    /**
     * Hata mesaji ve eksik kalan bakiye tutari ile istisna nesnesi olusturan yapici metot.
     *
     * @param mesaj      Kullaniciya gosterilecek aciklayici hata mesaji
     * @param eksikTutar Odeme icin gereken eksik tutar (TL)
     */
    public BakiyeYetersizException(String mesaj, double eksikTutar) {
        super(mesaj);
        this.eksikTutar = eksikTutar;
    }

    /**
     * Islem icin eksik kalan bakiye tutarini dondurur.
     *
     * @return Eksik tutar (TL)
     */
    public double getEksikTutar() {
        return eksikTutar;
    }
}