package util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Herhangi bir veri turundeki nesneleri dinamik olarak saklayan, siralayan ve
 * isleyen generic (jenerik) depo sinifi.
 *
 * @param <T> Depoda saklanacak nesnelerin veri turu
 */
public class VeriDeposu<T> {
    private List<T> veriler;

    /**
     * Bos bir veri deposu olusturan varsayilan yapici metot.
     */
    public VeriDeposu() {
        this.veriler = new ArrayList<>();
    }

    /**
     * Depoya yeni bir eleman ekler (null degerler eklenmez).
     *
     * @param eleman Eklenecek nesne
     */
    public void elemanEkle(T eleman) {
        if (eleman != null) {
            veriler.add(eleman);
        }
    }

    /**
     * Belirtilen indeksteki elemani dondurur.
     *
     * @param index Erisilmek istenen elemanin indeksi
     * @return Ilgili indeksteki eleman
     * @throws IndexOutOfBoundsException Gecersiz indeks verildiginde firlatilir
     */
    public T elemanGetir(int index) {
        if (index < 0 || index >= veriler.size()) {
            throw new IndexOutOfBoundsException("Gecersiz indeks: " + index);
        }
        return veriler.get(index);
    }

    /**
     * Belirtilen elemani depodan siler.
     *
     * @param eleman Silinecek nesne
     * @return Eleman bulunup silindiyse true, aksi halde false
     */
    public boolean elemanSil(T eleman) {
        return veriler.remove(eleman);
    }

    /**
     * Depoda kayitli toplam eleman sayisini dondurur.
     *
     * @return Eleman sayisi
     */
    public int boyut() {
        return veriler.size();
    }

    /**
     * Depodaki tum elemanlari liste olarak dondurur.
     *
     * @return Tum verilerin bulundugu liste
     */
    public List<T> tumunuGetir() {
        return veriler;
    }

    /**
     * Depodaki verileri verilen Comparator kuralina gore siralar.
     *
     * @param comparator Siralama olcutunu belirleyen karsilastirici
     */
    public void karsilastiriciIleSirala(Comparator<T> comparator) {
        Collections.sort(veriler, comparator);
    }

    /**
     * Comparable arayuzunu uygulayan elemanlardan olusan listeyi dogal sirasina gore siralar.
     *
     * @param liste Siralanacak liste
     * @param <E>   Comparable turunde eleman tipi
     */
    public static <E extends Comparable<E>> void dogalSirala(List<E> liste) {
        Collections.sort(liste);
    }

    /**
     * Herhangi bir turdeki dizinin tum elemanlarini konsola yazdirir.
     *
     * @param dizi Yazdirilacak dizi
     * @param <E>  Dizi elemanlarinin tipi
     */
    public static <E> void genelYazdir(E[] dizi) {
        for (E eleman : dizi) {
            System.out.println(eleman);
        }
    }

    /**
     * Sinirsiz wildcard (List<?>) kullanarak herhangi bir turdeki listenin
     * tum elemanlarini konsola yazdirir.
     *
     * @param liste Yazdirilacak herhangi bir turdeki liste
     */
    public static void listeYazdir(List<?> liste) {
        if (liste == null || liste.isEmpty()) {
            System.out.println("Liste bos.");
            return;
        }
        for (Object eleman : liste) {
            System.out.println(eleman);
        }
    }

    /**
     * Ust sinirli wildcard (List<? extends Number>) kullanarak sayisal degerler
     * iceren herhangi bir listenin toplamini hesaplar.
     *
     * @param sayilar Number sinifindan tureyen elemanlarin bulundugu liste
     * @return Listedeki sayilarin toplami
     */
    public static double toplamHesapla(List<? extends Number> sayilar) {
        double toplam = 0.0;
        if (sayilar != null) {
            for (Number sayi : sayilar) {
                if (sayi != null) {
                    toplam += sayi.doubleValue();
                }
            }
        }
        return toplam;
    }
}