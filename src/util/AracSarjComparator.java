package util;

import model.Arac;
import java.util.Comparator;

public class AracSarjComparator implements Comparator<Arac> {
    @Override
    public int compare(Arac a1, Arac a2) {
        return Double.compare(a1.getSarjYuzdesi(), a2.getSarjYuzdesi());
    }
}