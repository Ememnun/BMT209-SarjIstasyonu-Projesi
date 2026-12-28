package app;

import exception.BakiyeYetersizException;
import exception.SoketUygunDegilException;
import model.Arac;
import model.BireyselKullanici;
import model.ElektrikliOtomobil;
import model.ElektrikliTicariArac;
import model.Kullanici;
import model.KurumsalFiloKullanici;
import model.SarjNoktasi;
import service.IstasyonIzleyiciThread;
import service.IstasyonYoneticisi;
import service.SarjSimulasyonu;
import util.AracSarjComparator;
import util.DosyaIslemleri;
import util.KullaniciAdComparator;
import util.TarihYardimcisi;
import util.UcretHesaplayici;
import util.VeriDeposu;
import util.PlakaYardimcisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Elektrikli arac sarj istasyonu yonetim sistemi icin Swing tabanli grafik kullanici arayuzu.
 *
 * @author Yiğit Efe KURAN
 */
public class IstasyonGui extends JFrame {

    private static final Color RENK_BOS = new Color(46, 125, 50);
    private static final Color RENK_DOLU = new Color(198, 40, 40);
    private static final Color RENK_BASLIK = new Color(25, 118, 210);

    private final IstasyonYoneticisi yonetici;
    private final JLabel durumEtiketi;
    private final JLabel[][] soketKartlari;
    private final JTextArea ciktiAlani;
    private final JTextArea aracListeAlani;
    private final JTextArea kullaniciListeAlani;
    private final JTextArea kuponListeAlani;

    private final JComboBox<String> aracSecimKutusu;
    private final JComboBox<String> aracIslemKutusu;
    private final JComboBox<String> soketSecimKutusu;
    private final JComboBox<String> kullaniciSecimKutusu;
    private final JComboBox<String> kullaniciIslemKutusu;

    private int aktifAracGorunumu = 0; // 0: tumu, 1: sarj artan, 2: sarj azalan, 3: kapasite azalan, 4: acil(<30)
    private int aktifKullaniciSirasi = 0; // 0: varsayilan, 1: bakiye artan, 2: bakiye azalan, 3: ad A-Z, 4: ad Z-A

    /**
     * Swing grafik arayuz penceresini kurar ve canli verileri yukler.
     *
     * @param anaMod uygulama dogrudan --gui ile baslatildiysa true (kapanista cikis),
     *               konsol menusunden acildiysa false (sadece pencere kapanir)
     */
    public IstasyonGui(boolean anaMod) {
        this.yonetici = IstasyonYoneticisi.getInstance();
        this.soketKartlari = new JLabel[2][5];
        this.durumEtiketi = new JLabel();
        this.ciktiAlani = new JTextArea(6, 60);
        this.aracListeAlani = new JTextArea(12, 60);
        this.kullaniciListeAlani = new JTextArea(12, 60);
        this.kuponListeAlani = new JTextArea(12, 60);

        this.aracSecimKutusu = new JComboBox<>();
        this.aracIslemKutusu = new JComboBox<>();
        this.soketSecimKutusu = new JComboBox<>();
        this.kullaniciSecimKutusu = new JComboBox<>();
        this.kullaniciIslemKutusu = new JComboBox<>();

        setTitle(yonetici.getIstasyonAdi() + " - Grafik Yonetim Paneli");
        setSize(1060, 720);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(anaMod ? JFrame.EXIT_ON_CLOSE : JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                yonetici.verileriKaydet();
            }
        });

        add(ustPanelOlustur(), BorderLayout.NORTH);

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Soket Haritasi & Sarj", soketVeSarjPaneliOlustur());
        sekmeler.addTab("Arac & Filo Yonetimi", aracPaneliOlustur());
        sekmeler.addTab("Kullanici & Bakiye", kullaniciPaneliOlustur());
        sekmeler.addTab("Tarife & Kuponlar", kuponPaneliOlustur());
        add(sekmeler, BorderLayout.CENTER);

        ciktiAlani.setEditable(false);
        ciktiAlani.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane ciktiKaydirma = new JScrollPane(ciktiAlani);
        ciktiKaydirma.setBorder(BorderFactory.createTitledBorder("Canli Islem Ciktisi"));
        add(ciktiKaydirma, BorderLayout.SOUTH);

        arayuzuYenile();
        logYaz("Grafik arayuz baslatildi (" + TarihYardimcisi.simdikiZaman() + ").");
    }

    /**
     * Grafik arayuz penceresini Swing arayuz thread'inde acar.
     *
     * @param anaMod --gui argumaniyla baslatildiysa true
     */
    public static void baslat(boolean anaMod) {
        SwingUtilities.invokeLater(() -> {
            IstasyonGui pencere = new IstasyonGui(anaMod);
            pencere.setVisible(true);
        });
    }

    /** Ust bilgi cubugunu ve hizli yenile/kaydet butonlarini olusturur. */
    private JPanel ustPanelOlustur() {
        JPanel ust = new JPanel(new BorderLayout(10, 5));
        ust.setBackground(RENK_BASLIK);
        ust.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        durumEtiketi.setForeground(Color.WHITE);
        durumEtiketi.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        ust.add(durumEtiketi, BorderLayout.WEST);

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonlar.setOpaque(false);

        JButton yenileBtn = new JButton("Yenile");
        yenileBtn.addActionListener(e -> {
            arayuzuYenile();
            logYaz("Arayuz guncellendi.");
        });

        JButton kaydetBtn = new JButton("Verileri Kaydet");
        kaydetBtn.addActionListener(e -> {
            yonetici.verileriKaydet();
            logYaz("Tum veriler data/ klasorune kaydedildi.");
        });

        butonlar.add(yenileBtn);
        butonlar.add(kaydetBtn);
        ust.add(butonlar, BorderLayout.EAST);
        return ust;
    }

    /** 2x5 canli soket matrisi, sarj islemi ve es zamanli simulasyon panelini olusturur. */
    private JPanel soketVeSarjPaneliOlustur() {
        JPanel ana = new JPanel(new BorderLayout(10, 10));
        ana.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel harita = new JPanel(new GridLayout(2, 5, 8, 8));
        harita.setBorder(BorderFactory.createTitledBorder("Istasyon Soket Haritasi (A-Blok: AC 22 kW | B-Blok: DC 60 kW)"));
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 5; j++) {
                String kod = (i == 0 ? "A" : "B") + "-" + (j + 1);
                soketSecimKutusu.addItem(kod);
                JLabel kart = new JLabel(kod + " [BOS]", SwingConstants.CENTER);
                kart.setOpaque(true);
                kart.setForeground(Color.WHITE);
                kart.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
                kart.setPreferredSize(new Dimension(150, 56));
                soketKartlari[i][j] = kart;
                harita.add(kart);
            }
        }
        ana.add(harita, BorderLayout.NORTH);

        JPanel kontrol = new JPanel(new GridLayout(3, 1, 8, 8));
        kontrol.setBorder(BorderFactory.createTitledBorder("Sarj & Soket Kontrolleri"));

        JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        satir1.add(new JLabel("Arac:"));
        satir1.add(aracSecimKutusu);
        satir1.add(new JLabel("Soket:"));
        satir1.add(soketSecimKutusu);
        JButton baglaBtn = new JButton("Sokete Bagla");
        baglaBtn.addActionListener(e -> soketeBaglaAksiyonu());
        satir1.add(baglaBtn);

        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JTextField kwhAlani = new JTextField("25", 6);
        JTextField kuponAlani = new JTextField("", 10);
        satir2.add(new JLabel("Kullanici:"));
        satir2.add(kullaniciSecimKutusu);
        satir2.add(new JLabel("Enerji (kWh):"));
        satir2.add(kwhAlani);
        satir2.add(new JLabel("Kupon:"));
        satir2.add(kuponAlani);
        JButton bitirBtn = new JButton("Sarji Bitir & Ode");
        bitirBtn.addActionListener(e -> sarjiBitirAksiyonu(kwhAlani.getText(), kuponAlani.getText()));
        satir2.add(bitirBtn);

        JPanel satir3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton simBtn = new JButton("Es Zamanli Sarj Simulasyonu Baslat (3x120 kW / 300 kW)");
        simBtn.addActionListener(e -> simulasyonBaslatAksiyonu(simBtn));
        satir3.add(simBtn);

        kontrol.add(satir1);
        kontrol.add(satir2);
        kontrol.add(satir3);
        ana.add(kontrol, BorderLayout.CENTER);
        return ana;
    }

    /** Arac ekleme, guncelleme, silme, plaka analizi, gecmis ve siralama panelini olusturur. */
    private JPanel aracPaneliOlustur() {
        JPanel ana = new JPanel(new BorderLayout(8, 8));
        ana.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel ustKutular = new JPanel(new GridLayout(3, 1, 6, 6));

        // 1. Satir: Yeni Arac Ekle
        JPanel ekleForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        ekleForm.setBorder(BorderFactory.createTitledBorder("Yeni Arac Ekle"));
        JComboBox<String> turKutusu = new JComboBox<>(new String[]{"Otomobil", "Ticari"});
        JTextField plakaAlani = new JTextField(10);
        JTextField kapasiteAlani = new JTextField("75", 5);
        JTextField yuzdeAlani = new JTextField("30", 4);
        JTextField yukAlani = new JTextField("1500", 5);
        JCheckBox hizliKutu = new JCheckBox("Hizli Sarj", true);
        JButton ekleBtn = new JButton("Kaydet");

        yukAlani.setEnabled(false);
        turKutusu.addActionListener(e -> {
            boolean oto = turKutusu.getSelectedIndex() == 0;
            hizliKutu.setEnabled(oto);
            yukAlani.setEnabled(!oto);
        });

        ekleForm.add(new JLabel("Tur:"));
        ekleForm.add(turKutusu);
        ekleForm.add(new JLabel("Plaka:"));
        ekleForm.add(plakaAlani);
        ekleForm.add(new JLabel("kWh:"));
        ekleForm.add(kapasiteAlani);
        ekleForm.add(new JLabel("Sarj %:"));
        ekleForm.add(yuzdeAlani);
        ekleForm.add(hizliKutu);
        ekleForm.add(new JLabel("Yuk (kg):"));
        ekleForm.add(yukAlani);
        ekleForm.add(ekleBtn);

        ekleBtn.addActionListener(e -> {
            try {
                String plaka = plakaAlani.getText().trim().toUpperCase().replaceAll("\\s+", " ");
                double kap = Double.parseDouble(kapasiteAlani.getText().trim().replace(',', '.'));
                double yuzde = Double.parseDouble(yuzdeAlani.getText().trim().replace(',', '.'));
                Arac yeni;
                if (turKutusu.getSelectedIndex() == 0) {
                    yeni = new ElektrikliOtomobil(plaka, kap, yuzde, hizliKutu.isSelected());
                } else {
                    double yuk = Double.parseDouble(yukAlani.getText().trim().replace(',', '.'));
                    yeni = new ElektrikliTicariArac(plaka, kap, yuzde, yuk);
                }
                if (yonetici.aracKaydet(yeni)) {
                    logYaz("Arac kaydedildi: " + yeni);
                    plakaAlani.setText("");
                    arayuzuYenile();
                } else {
                    uyariGoster("Bu plaka zaten kayitli!");
                }
            } catch (NumberFormatException ex) {
                uyariGoster("Kapasite, sarj yuzdesi ve yuk alanlari sayisal olmalidir!");
            } catch (SoketUygunDegilException | IllegalArgumentException ex) {
                uyariGoster(ex.getMessage());
            }
        });

        // 2. Satir: Plaka Ara / Guncelle / Sil / Sarj Gecmisi
        JPanel islemForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        islemForm.setBorder(BorderFactory.createTitledBorder("Arac Guncelle / Sil / Plaka & Gecmis"));
        JTextField yeniYuzdeAlani = new JTextField("50", 4);
        JButton guncelleBtn = new JButton("Sarj % Guncelle");
        JButton silBtn = new JButton("Araci Sil");
        JButton analizBtn = new JButton("Plaka & Il Analizi");
        JButton gecmisBtn = new JButton("Sarj Gecmisi");

        islemForm.add(new JLabel("Arac:"));
        islemForm.add(aracIslemKutusu);
        islemForm.add(new JLabel("Yeni %:"));
        islemForm.add(yeniYuzdeAlani);
        islemForm.add(guncelleBtn);
        islemForm.add(silBtn);
        islemForm.add(analizBtn);
        islemForm.add(gecmisBtn);

        guncelleBtn.addActionListener(e -> aracGuncelleAksiyonu(yeniYuzdeAlani.getText()));
        silBtn.addActionListener(e -> aracSilAksiyonu());
        analizBtn.addActionListener(e -> plakaAnalizAksiyonu());
        gecmisBtn.addActionListener(e -> sarjGecmisiAksiyonu());

        // 3. Satir: Siralama & Stream Filo Analizi
        JPanel siralamaForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        siralamaForm.setBorder(BorderFactory.createTitledBorder("Listeleme, Siralama & Stream Filo Analizi"));
        JButton tumuBtn = new JButton("Tumu");
        JButton sarjArtanBtn = new JButton("Sarj % Artan");
        JButton sarjAzalanBtn = new JButton("Sarj % Azalan");
        JButton kapAzalanBtn = new JButton("Kapasite Azalan");
        JButton acilBtn = new JButton("Acil Sarj (<%30) & Ortalama");

        tumuBtn.addActionListener(e -> { aktifAracGorunumu = 0; aracListesiniGuncelle(); });
        sarjArtanBtn.addActionListener(e -> { aktifAracGorunumu = 1; aracListesiniGuncelle(); });
        sarjAzalanBtn.addActionListener(e -> { aktifAracGorunumu = 2; aracListesiniGuncelle(); });
        kapAzalanBtn.addActionListener(e -> { aktifAracGorunumu = 3; aracListesiniGuncelle(); });
        acilBtn.addActionListener(e -> { aktifAracGorunumu = 4; aracListesiniGuncelle(); });

        siralamaForm.add(tumuBtn);
        siralamaForm.add(sarjArtanBtn);
        siralamaForm.add(sarjAzalanBtn);
        siralamaForm.add(kapAzalanBtn);
        siralamaForm.add(acilBtn);

        ustKutular.add(ekleForm);
        ustKutular.add(islemForm);
        ustKutular.add(siralamaForm);

        aracListeAlani.setEditable(false);
        aracListeAlani.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        ana.add(ustKutular, BorderLayout.NORTH);
        ana.add(new JScrollPane(aracListeAlani), BorderLayout.CENTER);
        return ana;
    }

    /** Bireysel/Kurumsal kullanici ekleme, silme, bakiye yukleme ve siralama panelini olusturur. */
    private JPanel kullaniciPaneliOlustur() {
        JPanel ana = new JPanel(new BorderLayout(8, 8));
        ana.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel ustFormlar = new JPanel(new GridLayout(3, 1, 6, 6));

        // 1. Satir: Yeni Kullanici Ekle
        JPanel ekleForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4));
        ekleForm.setBorder(BorderFactory.createTitledBorder("Yeni Kullanici (Otomatik 7 Haneli ID)"));
        JComboBox<String> tipKutusu = new JComboBox<>(new String[]{"Bireysel", "Kurumsal Filo"});
        JTextField adAlani = new JTextField(10);
        JTextField telAlani = new JTextField("05551112233", 9);
        JTextField bakiyeAlani = new JTextField("1000", 5);
        JLabel ekstraEtiket = new JLabel("TC (11):");
        JTextField ekstraAlani = new JTextField("11111111111", 10);
        JCheckBox abonelikKutu = new JCheckBox("Abonelik (%10)", false);
        JTextField vergiAlani = new JTextField("1234567890", 8);
        JTextField filoAlani = new JTextField("5", 3);
        JTextField indirimAlani = new JTextField("15", 3);
        JButton ekleBtn = new JButton("Ekle");

        vergiAlani.setEnabled(false);
        filoAlani.setEnabled(false);
        indirimAlani.setEnabled(false);

        tipKutusu.addActionListener(e -> {
            boolean bireysel = tipKutusu.getSelectedIndex() == 0;
            ekstraEtiket.setText(bireysel ? "TC (11):" : "Sirket:");
            ekstraAlani.setText(bireysel ? "11111111111" : "ABC Lojistik");
            abonelikKutu.setEnabled(bireysel);
            vergiAlani.setEnabled(!bireysel);
            filoAlani.setEnabled(!bireysel);
            indirimAlani.setEnabled(!bireysel);
        });

        ekleForm.add(tipKutusu);
        ekleForm.add(new JLabel("Ad:"));
        ekleForm.add(adAlani);
        ekleForm.add(new JLabel("Tel:"));
        ekleForm.add(telAlani);
        ekleForm.add(new JLabel("TL:"));
        ekleForm.add(bakiyeAlani);
        ekleForm.add(ekstraEtiket);
        ekleForm.add(ekstraAlani);
        ekleForm.add(abonelikKutu);
        ekleForm.add(new JLabel("VKN:"));
        ekleForm.add(vergiAlani);
        ekleForm.add(new JLabel("Filo:"));
        ekleForm.add(filoAlani);
        ekleForm.add(new JLabel("Ind%:"));
        ekleForm.add(indirimAlani);
        ekleForm.add(ekleBtn);

        ekleBtn.addActionListener(e -> {
            try {
                String ad = adAlani.getText().trim();
                String tel = telAlani.getText().trim();
                double bakiye = Double.parseDouble(bakiyeAlani.getText().trim().replace(',', '.'));
                String ekstra = ekstraAlani.getText().trim();
                String yeniId = yonetici.yeniKullaniciIdUret();

                Kullanici k;
                if (tipKutusu.getSelectedIndex() == 0) {
                    BireyselKullanici bk = new BireyselKullanici(yeniId, ad, bakiye, tel, ekstra);
                    bk.setAbonelikAktifMi(abonelikKutu.isSelected());
                    k = bk;
                } else {
                    String vergiNo = vergiAlani.getText().trim();
                    int filoSayisi = Integer.parseInt(filoAlani.getText().trim());
                    double indirimOrani = Double.parseDouble(indirimAlani.getText().trim().replace(',', '.')) / 100.0;
                    k = new KurumsalFiloKullanici(yeniId, ad, bakiye, tel, ekstra, vergiNo, filoSayisi, indirimOrani);
                }
                yonetici.kullaniciKaydet(k);
                logYaz("Kullanici eklendi (ID: " + yeniId + "): " + k);
                adAlani.setText("");
                arayuzuYenile();
            } catch (NumberFormatException ex) {
                uyariGoster("Bakiye, filo sayisi ve indirim yuzdesi sayisal olmalidir!");
            } catch (SoketUygunDegilException ex) {
                uyariGoster(ex.getMessage());
            }
        });

        // 2. Satir: Bakiye Yukle & Kullanici Sil
        JPanel bakiyeForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bakiyeForm.setBorder(BorderFactory.createTitledBorder("Bakiye Yukle / Kullanici Sil"));
        JTextField yukleTutarAlani = new JTextField("500", 7);
        JButton yukleBtn = new JButton("Bakiye Yukle");
        JButton kulSilBtn = new JButton("Kullaniciyi Sil");

        bakiyeForm.add(new JLabel("Kullanici:"));
        bakiyeForm.add(kullaniciIslemKutusu);
        bakiyeForm.add(new JLabel("Tutar (TL):"));
        bakiyeForm.add(yukleTutarAlani);
        bakiyeForm.add(yukleBtn);
        bakiyeForm.add(kulSilBtn);

        yukleBtn.addActionListener(e -> bakiyeYukleAksiyonu(yukleTutarAlani.getText()));
        kulSilBtn.addActionListener(e -> kullaniciSilAksiyonu());

        // 3. Satir: Kullanici Siralama
        JPanel siralamaForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        siralamaForm.setBorder(BorderFactory.createTitledBorder("Kullanici Siralama (Comparable & Comparator)"));
        JButton varsayilanBtn = new JButton("Kayit Sirasi");
        JButton bakArtanBtn = new JButton("Bakiye Artan");
        JButton bakAzalanBtn = new JButton("Bakiye Azalan");
        JButton adAZBtn = new JButton("Ad A-Z");
        JButton adZABtn = new JButton("Ad Z-A");

        varsayilanBtn.addActionListener(e -> { aktifKullaniciSirasi = 0; kullaniciListesiniGuncelle(); });
        bakArtanBtn.addActionListener(e -> { aktifKullaniciSirasi = 1; kullaniciListesiniGuncelle(); });
        bakAzalanBtn.addActionListener(e -> { aktifKullaniciSirasi = 2; kullaniciListesiniGuncelle(); });
        adAZBtn.addActionListener(e -> { aktifKullaniciSirasi = 3; kullaniciListesiniGuncelle(); });
        adZABtn.addActionListener(e -> { aktifKullaniciSirasi = 4; kullaniciListesiniGuncelle(); });

        siralamaForm.add(varsayilanBtn);
        siralamaForm.add(bakArtanBtn);
        siralamaForm.add(bakAzalanBtn);
        siralamaForm.add(adAZBtn);
        siralamaForm.add(adZABtn);

        ustFormlar.add(ekleForm);
        ustFormlar.add(bakiyeForm);
        ustFormlar.add(siralamaForm);

        kullaniciListeAlani.setEditable(false);
        kullaniciListeAlani.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        ana.add(ustFormlar, BorderLayout.NORTH);
        ana.add(new JScrollPane(kullaniciListeAlani), BorderLayout.CENTER);
        return ana;
    }

    /** Tarife hesaplayici, gece indirimi ve dinamik kupon tanimlama panelini olusturur. */
    private JPanel kuponPaneliOlustur() {
        JPanel ana = new JPanel(new BorderLayout(8, 8));
        ana.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel ustPanel = new JPanel(new GridLayout(2, 1, 6, 6));

        // 1. Satir: Yeni Kupon Tanimla
        JPanel kuponForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        kuponForm.setBorder(BorderFactory.createTitledBorder("Yeni Kupon Tanimla"));
        JTextField kodAlani = new JTextField(10);
        JTextField yuzdeAlani = new JTextField("20", 5);
        JTextField gunAlani = new JTextField("10", 5);
        JButton tanimlaBtn = new JButton("Kupon Ekle");

        kuponForm.add(new JLabel("Kupon Kodu:"));
        kuponForm.add(kodAlani);
        kuponForm.add(new JLabel("Indirim %:"));
        kuponForm.add(yuzdeAlani);
        kuponForm.add(new JLabel("Gecerlilik (Gun):"));
        kuponForm.add(gunAlani);
        kuponForm.add(tanimlaBtn);

        tanimlaBtn.addActionListener(e -> {
            try {
                String kod = kodAlani.getText().trim().toUpperCase();
                double yuzde = Double.parseDouble(yuzdeAlani.getText().trim().replace(',', '.'));
                long gun = Long.parseLong(gunAlani.getText().trim());
                UcretHesaplayici.kuponTanimla(kod, yuzde / 100.0, gun);
                DosyaIslemleri.logEkle("BILGI", "GUI yeni kupon tanimlandi: " + kod);
                logYaz("Kupon tanimlandi: " + kod + " (%" + (int) yuzde + ", " + gun + " gun)");
                kodAlani.setText("");
                arayuzuYenile();
            } catch (NumberFormatException ex) {
                uyariGoster("Indirim yuzdesi ve gun sayisal olmalidir!");
            } catch (IllegalArgumentException ex) {
                uyariGoster(ex.getMessage());
            }
        });

        // 2. Satir: Tahmini Ucret Hesaplayici
        JPanel hesapForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        hesapForm.setBorder(BorderFactory.createTitledBorder("Tahmini Sarj Ucreti Hesaplayici"));
        JTextField tahminKwhAlani = new JTextField("40", 6);
        JTextField tahminKuponAlani = new JTextField("", 10);
        JButton hesaplaBtn = new JButton("Tahmini Tutar Hesapla");

        hesapForm.add(new JLabel("Enerji (kWh):"));
        hesapForm.add(tahminKwhAlani);
        hesapForm.add(new JLabel("Kupon (Opsiyonel):"));
        hesapForm.add(tahminKuponAlani);
        hesapForm.add(hesaplaBtn);

        hesaplaBtn.addActionListener(e -> {
            try {
                double kwh = Double.parseDouble(tahminKwhAlani.getText().trim().replace(',', '.'));
                if (kwh <= 0) {
                    uyariGoster("Enerji miktari 0'dan buyuk olmalidir!");
                    return;
                }
                double ac = UcretHesaplayici.tutarHesapla(kwh, 'A');
                double dc = UcretHesaplayici.tutarHesapla(kwh, 'D');
                double dcGece = UcretHesaplayici.tutarHesapla(kwh, 'D', true);
                double ucretsiz = UcretHesaplayici.tutarHesapla(kwh, 0.0);

                StringBuilder sb = new StringBuilder();
                sb.append(String.format("%.1f kWh Tahmini Tutarlar:\n", kwh));
                sb.append(String.format("- AC Standart      : %.2f TL\n", ac));
                sb.append(String.format("- DC Hizli         : %.2f TL\n", dc));
                sb.append(String.format("- DC Gece (%%15)    : %.2f TL\n", dcGece));
                sb.append(String.format("- Ucretsiz Kupon   : %.2f TL\n", ucretsiz));

                String kupon = tahminKuponAlani.getText().trim();
                if (!kupon.isEmpty()) {
                    double oran = UcretHesaplayici.kuponIndirimOraniGetir(kupon);
                    double dcKuponlu = Math.round(UcretHesaplayici.indirimUygula(dc, oran) * 100.0) / 100.0;
                    sb.append(String.format("- %s (%%%d) ile DC : %.2f TL\n",
                            kupon.toUpperCase(), (int) (oran * 100), dcKuponlu));
                }
                logYaz(sb.toString().replace("\n", " | "));
                JOptionPane.showMessageDialog(this, sb.toString(), "Tahmini Ucret", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                uyariGoster("Enerji miktari sayisal olmalidir!");
            } catch (IllegalArgumentException ex) {
                uyariGoster(ex.getMessage());
            }
        });

        ustPanel.add(kuponForm);
        ustPanel.add(hesapForm);

        kuponListeAlani.setEditable(false);
        kuponListeAlani.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        ana.add(ustPanel, BorderLayout.NORTH);
        ana.add(new JScrollPane(kuponListeAlani), BorderLayout.CENTER);
        return ana;
    }

    /** Secili araci secili sokete baglar. */
    private void soketeBaglaAksiyonu() {
        String plaka = (String) aracSecimKutusu.getSelectedItem();
        String noktaId = (String) soketSecimKutusu.getSelectedItem();
        if (plaka == null || noktaId == null) {
            uyariGoster("Lutfen once kayitli bir arac ve soket secin!");
            return;
        }
        try {
            yonetici.soketeAracBagla(plaka, noktaId);
            logYaz(plaka + " -> " + noktaId + " soketine baglandi.");
            arayuzuYenile();
        } catch (SoketUygunDegilException ex) {
            uyariGoster(ex.getMessage());
        }
    }

    /** Secili soketteki sarji opsiyonel kuponla bitirir ve odemeyi alir. */
    private void sarjiBitirAksiyonu(String kwhMetni, String kuponKodu) {
        String noktaId = (String) soketSecimKutusu.getSelectedItem();
        String kulSecim = (String) kullaniciSecimKutusu.getSelectedItem();
        if (noktaId == null || kulSecim == null) {
            uyariGoster("Soket ve odeme yapacak kullanici secilmelidir!");
            return;
        }
        try {
            double kwh = Double.parseDouble(kwhMetni.trim().replace(',', '.'));
            String kulId = kulSecim.split(" - ")[0].trim();
            String sonuc = yonetici.sarjiBitirVeOde(noktaId, kulId, kwh, kuponKodu);
            logYaz("SARJ TAMAMLANDI: " + sonuc);
            arayuzuYenile();
        } catch (NumberFormatException ex) {
            uyariGoster("Enerji miktari (kWh) sayisal olmalidir!");
        } catch (BakiyeYetersizException ex) {
            uyariGoster("Yetersiz Bakiye: " + ex.getMessage());
        } catch (SoketUygunDegilException | IllegalArgumentException ex) {
            uyariGoster(ex.getMessage());
        }
    }

    /** Secili aracin sarj yuzdesini gunceller. */
    private void aracGuncelleAksiyonu(String yuzdeMetni) {
        String plaka = (String) aracIslemKutusu.getSelectedItem();
        if (plaka == null) {
            uyariGoster("Guncellenecek arac yok!");
            return;
        }
        Arac mevcut = yonetici.aracBul(plaka);
        if (mevcut == null) {
            uyariGoster("Arac bulunamadi!");
            return;
        }
        if (mevcut.isSarjdaMi()) {
            uyariGoster("Sarjda olan aracin yuzdesi manuel guncellenemez; once sarji bitirin!");
            return;
        }
        try {
            double yeniYuzde = Double.parseDouble(yuzdeMetni.trim().replace(',', '.'));
            Arac guncel;
            if (mevcut instanceof ElektrikliOtomobil) {
                ElektrikliOtomobil oto = (ElektrikliOtomobil) mevcut;
                guncel = new ElektrikliOtomobil(oto.getPlaka(), oto.getBataryaKapasitesi(), yeniYuzde, oto.isHizliSarjDestegi());
            } else {
                ElektrikliTicariArac ticari = (ElektrikliTicariArac) mevcut;
                guncel = new ElektrikliTicariArac(ticari.getPlaka(), ticari.getBataryaKapasitesi(), yeniYuzde, ticari.getYukKapasitesi());
            }
            if (yonetici.aracGuncelle(plaka, guncel)) {
                logYaz("Arac guncellendi: " + guncel);
                arayuzuYenile();
            }
        } catch (NumberFormatException ex) {
            uyariGoster("Yeni sarj yuzdesi sayisal olmalidir!");
        } catch (SoketUygunDegilException ex) {
            uyariGoster(ex.getMessage());
        }
    }

    /** Secili araci onay alarak sistemden siler. */
    private void aracSilAksiyonu() {
        String plaka = (String) aracIslemKutusu.getSelectedItem();
        if (plaka == null) {
            uyariGoster("Silinecek arac yok!");
            return;
        }
        int onay = JOptionPane.showConfirmDialog(this,
                plaka + " plakali araci silmek istediginize emin misiniz?",
                "Arac Silme Onayi", JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION) {
            if (yonetici.aracSil(plaka)) {
                logYaz("Arac silindi: " + plaka);
                arayuzuYenile();
            }
        }
    }

    /** Secili aracin plaka ve il kodu analizini gosterir. */
    private void plakaAnalizAksiyonu() {
        String plaka = (String) aracIslemKutusu.getSelectedItem();
        if (plaka == null) {
            uyariGoster("Analiz edilecek arac yok!");
            return;
        }
        Arac bulunan = yonetici.aracBul(plaka);
        if (bulunan != null) {
            String temiz = bulunan.getPlaka().trim().toUpperCase();
            String ilKodu = PlakaYardimcisi.ilKoduBul(temiz);
            String ilAdi = PlakaYardimcisi.ilAdiBul(temiz);
            String bilgi = "Bulunan Arac: " + bulunan
                    + "\nIl: " + ilKodu + " - " + ilAdi
                    + "\nSarj Durumu: " + (bulunan.isSarjdaMi() ? "Sarjda" : "Bosta");
            logYaz("Plaka analizi: " + temiz + " (" + ilKodu + " - " + ilAdi + ")");
            JOptionPane.showMessageDialog(this, bilgi, "Plaka & Il Analizi", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /** Secili araca ait veya tum istasyonun sarj gecmisini gosterir. */
    private void sarjGecmisiAksiyonu() {
        Map<String, List<String>> gecmis = yonetici.getSarjGecmisi();
        if (gecmis.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Henuz kayitli sarj oturumu yok.",
                    "Sarj Gecmisi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<String>> giris : gecmis.entrySet()) {
            sb.append("Plaka: ").append(giris.getKey()).append("\n");
            for (String kayit : giris.getValue()) {
                sb.append("  - ").append(kayit).append("\n");
            }
        }
        JTextArea alan = new JTextArea(sb.toString(), 14, 70);
        alan.setEditable(false);
        alan.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(alan),
                "Sarj Gecmisi (Plaka -> Islemler)", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Secili kullaniciya bakiye yukler. */
    private void bakiyeYukleAksiyonu(String tutarMetni) {
        String secili = (String) kullaniciIslemKutusu.getSelectedItem();
        if (secili == null) {
            uyariGoster("Once bir kullanici ekleyin!");
            return;
        }
        try {
            String id = secili.split(" - ")[0].trim();
            Kullanici k = yonetici.kullaniciBul(id);
            double tutar = Double.parseDouble(tutarMetni.trim().replace(',', '.'));
            if (k != null) {
                k.bakiyeYukle(tutar);
                yonetici.verileriKaydet();
                DosyaIslemleri.logEkle("BILGI", "GUI bakiye yuklendi (" + id + "): +" + tutar + " TL");
                logYaz(k.getAdSoyad() + " yeni bakiye: " + k.getBakiye() + " TL");
                arayuzuYenile();
            }
        } catch (NumberFormatException ex) {
            uyariGoster("Tutar sayisal olmalidir!");
        } catch (SoketUygunDegilException ex) {
            uyariGoster(ex.getMessage());
        }
    }

    /** Secili kullaniciyi onay alarak sistemden siler. */
    private void kullaniciSilAksiyonu() {
        String secili = (String) kullaniciIslemKutusu.getSelectedItem();
        if (secili == null) {
            uyariGoster("Silinecek kullanici yok!");
            return;
        }
        int onay = JOptionPane.showConfirmDialog(this,
                secili + " kullanicisini silmek istediginize emin misiniz?",
                "Kullanici Silme Onayi", JOptionPane.YES_NO_OPTION);
        if (onay == JOptionPane.YES_OPTION) {
            String id = secili.split(" - ")[0].trim();
            if (yonetici.kullaniciSil(id)) {
                logYaz("Kullanici silindi: " + secili);
                arayuzuYenile();
            }
        }
    }

    /** Arka plan thread'i uzerinde 3x120 kW es zamanli sarj simulasyonunu UI'i dondurmadan calistirir. */
    private void simulasyonBaslatAksiyonu(JButton simBtn) {
        simBtn.setEnabled(false);
        logYaz("Es zamanli sarj simulasyonu baslatiliyor (3x120 kW / 300 kW kapasite)...");

        Thread arkaPlan = new Thread(() -> {
            List<Arac> hedefler = new ArrayList<>(yonetici.getAracDeposu().tumunuGetir());
            while (hedefler.size() < 3) {
                int sira = hedefler.size() + 1;
                hedefler.add(new ElektrikliOtomobil("38 SIM 0" + sira, 80.0, 20.0 * sira, true));
            }
            String[] soketler = {"B-1", "B-2", "B-3"};
            Thread[] threadler = new Thread[3];
            IstasyonIzleyiciThread izleyici = new IstasyonIzleyiciThread(800);
            izleyici.start();

            for (int i = 0; i < 3; i++) {
                threadler[i] = new Thread(new SarjSimulasyonu(hedefler.get(i), soketler[i], 120, 3),
                        "GUI-Sarj-" + (i + 1));
                threadler[i].start();
            }

            try {
                for (Thread t : threadler) {
                    t.join();
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } finally {
                izleyici.izlemeyiDurdur();
                try {
                    izleyici.join();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                SwingUtilities.invokeLater(() -> {
                    arayuzuYenile();
                    logYaz("Es zamanli sarj simulasyonu tamamlandi! (Detaylar konsol ve data/islem_loglari.txt dosyasinda)");
                    simBtn.setEnabled(true);
                });
            }
        }, "GUI-Simulasyon-Koordinator");
        arkaPlan.start();
    }

    /** Arac listesini aktif siralama veya filtre secimine gore yeniden yazar. */
    private void aracListesiniGuncelle() {
        List<Arac> liste = new ArrayList<>(yonetici.getAracDeposu().tumunuGetir());
        String baslik;
        if (aktifAracGorunumu == 1) {
            liste.sort(new AracSarjComparator());
            baslik = "[Siralama: Sarj Yuzdesi Artan]\n";
        } else if (aktifAracGorunumu == 2) {
            liste.sort(new AracSarjComparator().reversed());
            baslik = "[Siralama: Sarj Yuzdesi Azalan]\n";
        } else if (aktifAracGorunumu == 3) {
            liste.sort((a1, a2) -> Double.compare(a2.getBataryaKapasitesi(), a1.getBataryaKapasitesi()));
            baslik = "[Siralama: Batarya Kapasitesi Azalan]\n";
        } else if (aktifAracGorunumu == 4) {
            double ortalama = liste.stream().mapToDouble(Arac::getSarjYuzdesi).average().orElse(0.0);
            liste = liste.stream().filter(a -> a.getSarjYuzdesi() < 30.0).collect(Collectors.toList());
            baslik = String.format("[Stream Filo Analizi: Acil Sarj (<%%30) | Filo Ortalama Sarj: %% %.1f]\n", ortalama);
        } else {
            baslik = "[Tum Kayitli Araclar]\n";
        }

        StringBuilder sb = new StringBuilder(baslik);
        if (liste.isEmpty()) {
            sb.append("Bu kritere uygun arac bulunamadi.");
        } else {
            for (Arac a : liste) {
                sb.append(a).append(a.isSarjdaMi() ? " [SARJDA]" : "").append("\n");
            }
        }
        aracListeAlani.setText(sb.toString());
    }

    /** Kullanici listesini aktif siralama secimine gore yeniden yazar. */
    private void kullaniciListesiniGuncelle() {
        List<Kullanici> liste = new ArrayList<>(yonetici.getKullaniciDeposu().tumunuGetir());
        String baslik;
        if (aktifKullaniciSirasi == 1) {
            Collections.sort(liste);
            baslik = "[Siralama: Bakiye Artan (Comparable)]\n";
        } else if (aktifKullaniciSirasi == 2) {
            liste.sort(Comparator.reverseOrder());
            baslik = "[Siralama: Bakiye Azalan (Comparable)]\n";
        } else if (aktifKullaniciSirasi == 3) {
            liste.sort(new KullaniciAdComparator());
            baslik = "[Siralama: Ad Soyad A-Z (Comparator)]\n";
        } else if (aktifKullaniciSirasi == 4) {
            liste.sort(new KullaniciAdComparator().reversed());
            baslik = "[Siralama: Ad Soyad Z-A (Comparator)]\n";
        } else {
            baslik = "[Tum Kayitli Kullanicilar]\n";
        }

        StringBuilder sb = new StringBuilder(baslik);
        List<Double> bakiyeler = new ArrayList<>();
        if (liste.isEmpty()) {
            sb.append("Kayitli kullanici yok.\n");
        } else {
            for (Kullanici k : liste) {
                sb.append(k).append("\n");
                bakiyeler.add(k.getBakiye());
            }
        }
        sb.append("\nToplam Kullanici Bakiyesi: ")
                .append(String.format("%.2f TL", VeriDeposu.toplamHesapla(bakiyeler)));
        kullaniciListeAlani.setText(sb.toString());
    }

    /** Tum soket kartlarini, combo kutularini ve liste alanlarini guncel verilerle yeniler. */
    private void arayuzuYenile() {
        LocalDate bakimTarihi = TarihYardimcisi.tarihHesapla(LocalDate.now(), 30);
        durumEtiketi.setText(yonetici.getIstasyonAdi()
                + "  |  Guc: " + yonetici.getKullanilanGucKw() + " / " + yonetici.getMaksGucKw() + " kW"
                + "  |  Arac: " + yonetici.getAracDeposu().boyut()
                + "  |  Kullanici: " + yonetici.getKullaniciDeposu().boyut()
                + "  |  Bakim: " + bakimTarihi);

        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 5; j++) {
                String kod = (i == 0 ? "A" : "B") + "-" + (j + 1);
                SarjNoktasi sn = yonetici.soketBul(kod);
                JLabel kart = soketKartlari[i][j];
                if (sn != null && sn.isDoluMu()) {
                    String plaka = (sn.getBagliArac() != null) ? sn.getBagliArac().getPlaka() : "DOLU";
                    kart.setText("<html><center>" + kod + "<br>[DOLU]<br>" + plaka + "</center></html>");
                    kart.setBackground(RENK_DOLU);
                } else {
                    kart.setText("<html><center>" + kod + "<br>[BOS]</center></html>");
                    kart.setBackground(RENK_BOS);
                }
            }
        }

        aracSecimKutusu.removeAllItems();
        aracIslemKutusu.removeAllItems();
        for (Arac a : yonetici.getAracDeposu().tumunuGetir()) {
            aracSecimKutusu.addItem(a.getPlaka());
            aracIslemKutusu.addItem(a.getPlaka());
        }
        aracListesiniGuncelle();

        kullaniciSecimKutusu.removeAllItems();
        kullaniciIslemKutusu.removeAllItems();
        for (Kullanici k : yonetici.getKullaniciDeposu().tumunuGetir()) {
            String etiket = k.getKullaniciId() + " - " + k.getAdSoyad();
            kullaniciSecimKutusu.addItem(etiket);
            kullaniciIslemKutusu.addItem(etiket);
        }
        kullaniciListesiniGuncelle();

        StringBuilder kupSb = new StringBuilder();
        boolean geceMi = TarihYardimcisi.geceTarifesiMi(LocalDateTime.now());
        kupSb.append("Anlik Zaman: ").append(TarihYardimcisi.simdikiZaman()).append("\n");
        kupSb.append("AC Birim Fiyat: ").append(UcretHesaplayici.AC_BIRIM_FIYAT)
                .append(" TL | DC Birim Fiyat: ").append(UcretHesaplayici.DC_BIRIM_FIYAT)
                .append(" TL | KDV: %").append((int) (UcretHesaplayici.KDV_ORANI * 100)).append("\n");
        kupSb.append("Gece Indirimi (22:00-06:00): ").append(geceMi ? "AKTIF (%15)" : "PASIF").append("\n\n");
        kupSb.append("Tanimli Kuponlar:\n");
        Map<String, LocalDate> bitisler = UcretHesaplayici.getKuponBitisTarihleri();
        for (Map.Entry<String, Double> giris : UcretHesaplayici.getKuponOranlari().entrySet()) {
            LocalDate bitis = bitisler.get(giris.getKey());
            String durum = TarihYardimcisi.kampanyaGecerliMi(bitis) ? "GECERLI" : "SURESI DOLDU";
            kupSb.append("  - ").append(giris.getKey()).append(" : %").append((int) (giris.getValue() * 100))
                    .append(" | Son Tarih: ").append(bitis).append(" [").append(durum).append("]\n");
        }
        kuponListeAlani.setText(kupSb.toString());
    }

    /** Alt cikti alanina zaman damgali mesaj ekler. */
    private void logYaz(String mesaj) {
        ciktiAlani.append("[" + TarihYardimcisi.simdikiZaman() + "] " + mesaj + "\n");
        ciktiAlani.setCaretPosition(ciktiAlani.getDocument().getLength());
    }

    /** Kullaniciya uyari penceresi gosterir ve log alanina yazar. */
    private void uyariGoster(String mesaj) {
        logYaz("UYARI: " + mesaj);
        JOptionPane.showMessageDialog(this, mesaj, "Bilgi / Uyari", JOptionPane.WARNING_MESSAGE);
    }
}