package exception;

public class BakiyeYetersizException extends Exception {
    private double eksikTutar;

    public BakiyeYetersizException(String mesaj, double eksikTutar) {
        super(mesaj);
        this.eksikTutar = eksikTutar;
    }

    public double getEksikTutar() {
        return eksikTutar;
    }
}