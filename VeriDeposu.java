package util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class VeriDeposu<T> {
    private List<T> veriler;

    public VeriDeposu() {
        this.veriler = new ArrayList<>();
    }

    public void elemanEkle(T eleman) {
        if (eleman != null) {
            veriler.add(eleman);
        }
    }

    public T elemanGetir(int index) {
        if (index < 0 || index >= veriler.size()) {
            throw new IndexOutOfBoundsException("Gecersiz indeks: " + index);
        }
        return veriler.get(index);
    }

    public boolean elemanSil(T eleman) {
        return veriler.remove(eleman);
    }

    public int boyut() {
        return veriler.size();
    }

    public List<T> tumunuGetir() {
        return veriler;
    }

    public void karsilastiriciIleSirala(Comparator<T> comparator) {
        Collections.sort(veriler, comparator);
    }

    public static <E extends Comparable<E>> void dogalSirala(List<E> liste) {
        Collections.sort(liste);
    }

    public static <E> void genelYazdir(E[] dizi) {
        for (E eleman : dizi) {
            System.out.println(eleman);
        }
    }
}