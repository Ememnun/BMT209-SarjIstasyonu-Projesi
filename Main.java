import exception.BakiyeYetersizException;
import exception.SoketUygunDegilException;
import model.*;
import util.*;

import java.util.HashSet;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        VeriDeposu<Arac> aracDeposu = new VeriDeposu<>();
        Arac oto1 = new ElektrikliOtomobil("38 KAY 38", 75.0, 40.0, true);
        Arac ticari1 = new ElektrikliTicariArac("06 ANK 06", 120.0, 15.0, 2000.0);
        aracDeposu.elemanEkle(oto1);
        aracDeposu.elemanEkle(ticari1);

        System.out.println("--- Sarj Yuzdesine Gore Sirali Araclar (Comparator) ---");
        aracDeposu.karsilastiriciIleSirala(new AracSarjComparator());
        for (Arac a : aracDeposu.tumunuGetir()) {
            a.durumRaporuVer();
        }

        System.out.println("\n--- Polimorfik Sarj Islemi ---");
        for (Arac a : aracDeposu.tumunuGetir()) {
            a.sarjEt();
        }

        System.out.println("\n--- Sarj Noktasi & Soket Hatasi Testi ---");
        SarjNoktasi sn1 = new SarjNoktasi("SOKET-1");
        SarjNoktasi sn2 = new SarjNoktasi("SOKET-1");
        Set<SarjNoktasi> soketSeti = new HashSet<>();
        soketSeti.add(sn1);
        soketSeti.add(sn2);
        System.out.println("Tekil soket sayisi (equals/hashCode): " + soketSeti.size());

        try {
            sn1.aracBagla(oto1);
            sn1.aracBagla(ticari1);
        } catch (SoketUygunDegilException e) {
            System.out.println("Beklenen Soket Hatasi: " + e.getMessage());
        }

        System.out.println("\n--- Kullanici Siralama (Comparable & Comparator) ve Bakiye Testi ---");
        VeriDeposu<Kullanici> kullaniciDeposu = new VeriDeposu<>();
        Kullanici k1 = new Kullanici("U1", "Mustafa Enes Memnun", 150.0);
        Kullanici k2 = new Kullanici("U2", "Ahmet Yilmaz", 500.0);
        kullaniciDeposu.elemanEkle(k2);
        kullaniciDeposu.elemanEkle(k1);

        VeriDeposu.dogalSirala(kullaniciDeposu.tumunuGetir());
        System.out.println("Bakiyeye gore dogal siralama (Comparable):");
        for (Kullanici k : kullaniciDeposu.tumunuGetir()) {
            System.out.println(k);
        }

        try {
            k1.odemeYap(300.0);
        } catch (BakiyeYetersizException e) {
            System.out.println("Beklenen Bakiye Hatasi: " + e.getMessage() + " | Eksik: " + e.getEksikTutar());
        }
    }
}