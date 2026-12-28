package util;

/**
 * Arac plakalarindan il kodu ve sehir adi cozumlemesi yapan yardimci sinif.
 *
 * @author Yiğit Efe KURAN
 */
public final class PlakaYardimcisi {

    private static final String[] ILLER = {
            "Adana", "Adiyaman", "Afyonkarahisar", "Agri", "Amasya", "Ankara", "Antalya", "Artvin", "Aydin",
            "Balikesir", "Bilecik", "Bingol", "Bitlis", "Bolu", "Burdur", "Bursa", "Canakkale", "Cankiri",
            "Corum", "Denizli", "Diyarbakir", "Edirne", "Elazig", "Erzincan", "Erzurum", "Eskisehir",
            "Gaziantep", "Giresun", "Gumushane", "Hakkari", "Hatay", "Isparta", "Mersin", "Istanbul",
            "Izmir", "Kars", "Kastamonu", "Kayseri", "Kirklareli", "Kirsehir", "Kocaeli", "Konya",
            "Kutahya", "Malatya", "Manisa", "Kahramanmaras", "Mardin", "Mugla", "Mus", "Nevsehir",
            "Nigde", "Ordu", "Rize", "Sakarya", "Samsun", "Siirt", "Sinop", "Sivas", "Tekirdag",
            "Tokat", "Trabzon", "Tunceli", "Sanliurfa", "Usak", "Van", "Yozgat", "Zonguldak", "Aksaray",
            "Bayburt", "Karaman", "Kirikkale", "Batman", "Sirnak", "Bartin", "Ardahan", "Igdir",
            "Yalova", "Karabuk", "Kilis", "Osmaniye", "Duzce"
    };

    private PlakaYardimcisi() {
    }

    /**
     * Plakanin basindaki 2 haneli il kodunu dondurur.
     *
     * @param plaka arac plakasi
     * @return il kodu (orn. "06") veya gecersizse "??"
     */
    public static String ilKoduBul(String plaka) {
        if (plaka == null) {
            return "??";
        }
        String temiz = plaka.trim();
        return temiz.length() >= 2 ? temiz.substring(0, 2) : "??";
    }

    /**
     * Plakanin il koduna (01-81) karsilik gelen sehir adini dondurur.
     *
     * @param plaka arac plakasi
     * @return il adi (orn. "Ankara") veya eslesmezse "Bilinmeyen Il"
     */
    public static String ilAdiBul(String plaka) {
        String ilKodu = ilKoduBul(plaka);
        try {
            int kod = Integer.parseInt(ilKodu);
            if (kod >= 1 && kod <= ILLER.length) {
                return ILLER[kod - 1];
            }
        } catch (NumberFormatException ignored) {
        }
        return "Bilinmeyen Il";
    }
}