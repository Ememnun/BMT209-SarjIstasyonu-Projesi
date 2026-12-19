package util;

import model.Kullanici;
import java.util.Comparator;

public class KullaniciAdComparator implements Comparator<Kullanici> {
    @Override
    public int compare(Kullanici k1, Kullanici k2) {
        return k1.getAdSoyad().compareToIgnoreCase(k2.getAdSoyad());
    }
}