package exception;

/**
 * Sarj soketinin dolu olmasi, gecersiz parametre girilmesi veya islem kurallarina
 * aykiri durumlarda firlatilan kontrol edilmeyen (unchecked) ozel istisna sinifi.
 */
public class SoketUygunDegilException extends RuntimeException {

    /**
     * Hata mesaji ile istisna nesnesi olusturan yapici metot.
     *
     * @param mesaj Hataya iliskin aciklayici mesaj
     */
    public SoketUygunDegilException(String mesaj) {
        super(mesaj);
    }
}