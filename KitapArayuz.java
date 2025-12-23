import javax.swing.*;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

public class KitapArayuz extends JFrame {

    private StokYonetimi yonetim;
    private JTextField txtId, txtAd, txtYazar, txtKategori, txtStok, txtFiyat, txtArama;
    
    // UI Elemanları
    private JLabel lblToplamStok; 
    private JProgressBar barDepoDurumu; 
    private JTable table;
    private DefaultTableModel model;

    // SABİT DEĞERLER
    private final int MAX_KITAP_BASINA_STOK = 100;
    private final int MAX_TOPLAM_DEPO_KAPASITESI = 2000; 

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {}

        SwingUtilities.invokeLater(() -> {
            KitapArayuz frame = new KitapArayuz();
            frame.setVisible(true);
        });
    }

    public KitapArayuz() {
        yonetim = new StokYonetimi(); 
        initUI(); 
        listele(); 
    }

    private void initUI() {
        setTitle("Kitap Stok Yönetim Sistemi - Final Sürüm");
        setSize(1050, 700); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(mainPanel);

        // --- SOL PANEL (FORM) ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Kitap İşlemleri"));
        formPanel.setBackground(new Color(245, 245, 245));
        formPanel.setPreferredSize(new Dimension(320, 0)); 
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5); 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        addFormItem(formPanel, gbc, 0, "ID:", txtId = new JTextField());
        addFormItem(formPanel, gbc, 1, "Kitap Adı:", txtAd = new JTextField());
        addFormItem(formPanel, gbc, 2, "Yazar:", txtYazar = new JTextField());
        addFormItem(formPanel, gbc, 3, "Kategori:", txtKategori = new JTextField());
        addFormItem(formPanel, gbc, 4, "Stok Adedi:", txtStok = new JTextField());
        addFormItem(formPanel, gbc, 5, "Fiyat:", txtFiyat = new JTextField());

        // >>>>> ID UZUNLUK SINIRLAMASI (5 Hane) <<<<<
        txtId.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (txtId.getText().length() >= 5) {
                    e.consume(); 
                }
            }
        });

        // ID TIKLAMA UYARISI
        txtId.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!txtId.isEditable()) {
                    JOptionPane.showMessageDialog(KitapArayuz.this, 
                        "Kitap ID'si değiştirilemez! Yeni kitap eklemek için 'Temizle' butonuna basınız.", 
                        "İşlem Engellendi", 
                        JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        // --- BUTON PANELI ---
        JPanel btnPanel = new JPanel(new GridLayout(3, 2, 8, 8)); 
        
        JButton btnEkle = styledButton("Ekle", new Color(46, 204, 113));
        JButton btnGuncelle = styledButton("Güncelle", new Color(52, 152, 219));
        JButton btnSil = styledButton("Sil", new Color(231, 76, 60));
        JButton btnTemizle = styledButton("Temizle", new Color(149, 165, 166));
        JButton btnGeriAl = styledButton("Geri Al", new Color(155, 89, 182));

        btnPanel.add(btnEkle);
        btnPanel.add(btnGuncelle);
        btnPanel.add(btnSil);
        btnPanel.add(btnTemizle);
        
        JPanel fullWidthPanel = new JPanel(new BorderLayout());
        fullWidthPanel.add(btnGeriAl, BorderLayout.CENTER);

        // Buton Konumu
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2; 
        gbc.insets = new Insets(25, 5, 5, 5);
        formPanel.add(btnPanel, gbc);
        
        gbc.gridy = 7; 
        gbc.insets = new Insets(5, 5, 5, 5);
        formPanel.add(fullWidthPanel, gbc);

        // --- DEPO GÖSTERGESİ ---
        
        lblToplamStok = new JLabel("Depo: 0 / " + MAX_TOPLAM_DEPO_KAPASITESI);
        lblToplamStok.setFont(new Font("Segoe UI", Font.BOLD, 14)); 
        lblToplamStok.setForeground(Color.BLACK); 
        lblToplamStok.setHorizontalAlignment(SwingConstants.CENTER);
        
        barDepoDurumu = new JProgressBar(0, MAX_TOPLAM_DEPO_KAPASITESI);
        barDepoDurumu.setStringPainted(true); 
        barDepoDurumu.setPreferredSize(new Dimension(0, 25)); 
        barDepoDurumu.setFont(new Font("Segoe UI", Font.BOLD, 12));
        barDepoDurumu.setBackground(Color.WHITE);

        barDepoDurumu.setUI(new BasicProgressBarUI() {
            @Override
            protected Color getSelectionBackground() { return Color.BLACK; } 
            @Override
            protected Color getSelectionForeground() { return Color.BLACK; } 
        });

        JPanel statusPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        statusPanel.setBackground(new Color(245, 245, 245));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0)); 
        statusPanel.add(lblToplamStok);
        statusPanel.add(barDepoDurumu);

        gbc.gridy = 8;
        formPanel.add(statusPanel, gbc);

        mainPanel.add(formPanel, BorderLayout.WEST);

        // --- MERKEZ PANEL ---
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Arama Yap:"), BorderLayout.WEST);
        
        txtArama = new JTextField();
        searchPanel.add(txtArama, BorderLayout.CENTER);
        
        JButton btnListele = new JButton("Listele");
        searchPanel.add(btnListele, BorderLayout.EAST);
        
        centerPanel.add(searchPanel, BorderLayout.NORTH);

        String[] kolonlar = {"ID", "Kitap Adı", "Yazar", "Kategori", "Stok", "Fiyat"};
        model = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // TABLO RENKLENDİRME
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    try {
                        int stok = Integer.parseInt(value.toString());
                        if (stok < 25) {
                            c.setBackground(new Color(255, 200, 200)); 
                        } else if (stok > 50) {
                            c.setBackground(new Color(200, 255, 200)); 
                        } else {
                            c.setBackground(new Color(255, 255, 200)); 
                        }
                        c.setForeground(Color.BLACK);
                    } catch (Exception ex) {}
                }
                setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });

        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // --- AKSİYONLAR ---

        btnEkle.addActionListener(e -> {
            try {
                // 1. ID UZUNLUK KONTROLÜ
                if (txtId.getText().trim().length() > 5) {
                    JOptionPane.showMessageDialog(this, "HATA: ID en fazla 5 basamaklı olabilir!", "ID Hatası", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 2. KİTAP ADI KONTROLÜ (Rakam serbest, özel karakter yasak)
                if (isGecersizKitapAdi(txtAd.getText())) {
                    JOptionPane.showMessageDialog(this, 
                        "HATA: Kitap Adı'nda özel karakter (, . ; =) kullanılamaz!\nSadece harf ve rakam girebilirsiniz.", 
                        "Geçersiz Karakter", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 3. YAZAR VE KATEGORİ KONTROLÜ (Rakam YASAK, özel karakter YASAK)
                if (isGecersizYaziAlani(txtYazar.getText()) || isGecersizYaziAlani(txtKategori.getText())) {
                    JOptionPane.showMessageDialog(this, 
                        "HATA: Yazar veya Kategori alanlarında RAKAM veya ÖZEL KARAKTER kullanılamaz!\nLütfen sadece harf kullanınız.", 
                        "Geçersiz Veri", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int id;
                try { id = Integer.parseInt(txtId.getText()); } 
                catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "HATA: ID sadece sayı olmalıdır!"); return; }

                if (yonetim.kitapVarMi(id)) {
                    JOptionPane.showMessageDialog(this, "HATA: Bu ID zaten kullanılıyor!", "ID Çakışması", JOptionPane.ERROR_MESSAGE);
                    return; 
                }

                int yeniStok;
                try { yeniStok = Integer.parseInt(txtStok.getText()); } 
                catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "HATA: Stok sadece sayı olmalıdır!"); return; }

                if (yeniStok > MAX_KITAP_BASINA_STOK) {
                    JOptionPane.showMessageDialog(this, "HATA: Max stok: " + MAX_KITAP_BASINA_STOK);
                    return;
                }

                int mevcutToplam = mevcutToplamStokHesapla();
                if (mevcutToplam + yeniStok > MAX_TOPLAM_DEPO_KAPASITESI) {
                    JOptionPane.showMessageDialog(this, "Depo stok sınırı aşıldı!", "Kapasite Hatası", JOptionPane.ERROR_MESSAGE);
                    return; 
                }

                Kitap k = new Kitap(id, txtAd.getText(), txtYazar.getText(), txtKategori.getText(), yeniStok, Double.parseDouble(txtFiyat.getText()));
                yonetim.kitapEkle(k);
                listele();
                temizle();
                JOptionPane.showMessageDialog(this, "Kitap eklendi!");

            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "Hata: Fiyat sayı olmalıdır!"); } 
              catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage()); }
        });

        btnSil.addActionListener(e -> {
            String idStr = txtId.getText();
            if (idStr.isEmpty()) { JOptionPane.showMessageDialog(this, "ID seçili olmalı."); return; }
            try {
                int id = Integer.parseInt(idStr);
                if (JOptionPane.showConfirmDialog(this, "Silmek istediğine emin misin?", "Onay", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    yonetim.kitapSil(id);
                    listele();
                    temizle();
                }
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(this, "HATA: ID sayı olmalı."); }
        });

        btnGeriAl.addActionListener(e -> {
            if (yonetim.sonSilineniGeriAl()) {
                listele(); 
                JOptionPane.showMessageDialog(this, "Geri alındı!");
            } else {
                JOptionPane.showMessageDialog(this, "Geri alınacak kayıt yok.");
            }
        });

        btnGuncelle.addActionListener(e -> {
            String idStr = txtId.getText();
            if (idStr.isEmpty()) return;
            try {
                // GÜNCELLEME BUTONU İÇİN DE AYNI KONTROLLER
                if (isGecersizKitapAdi(txtAd.getText())) {
                    JOptionPane.showMessageDialog(this, "HATA: Kitap Adı'nda özel karakter kullanılamaz!", "Hata", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (isGecersizYaziAlani(txtYazar.getText()) || isGecersizYaziAlani(txtKategori.getText())) {
                    JOptionPane.showMessageDialog(this, "HATA: Yazar/Kategori alanlarında RAKAM kullanılamaz!", "Hata", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                int id = Integer.parseInt(idStr);
                int yeniStok = Integer.parseInt(txtStok.getText());
                
                if (yeniStok > MAX_KITAP_BASINA_STOK) {
                      JOptionPane.showMessageDialog(this, "HATA: Max stok: " + MAX_KITAP_BASINA_STOK);
                      return;
                }
                
                int eskiStok = 0;
                for(Kitap k : yonetim.getKitapListesi()) {
                    if(k.getId() == id) {
                        eskiStok = k.getStokAdedi();
                        break;
                    }
                }

                int mevcutToplam = mevcutToplamStokHesapla();
                int olasiYeniToplam = mevcutToplam - eskiStok + yeniStok;

                if (olasiYeniToplam > MAX_TOPLAM_DEPO_KAPASITESI) {
                    JOptionPane.showMessageDialog(this, "Depo kapasitesi doldu!", "Hata", JOptionPane.ERROR_MESSAGE);
                    return; 
                }
                
                yonetim.kitapGuncelle(id, txtAd.getText(), txtYazar.getText(), txtKategori.getText(), yeniStok, Double.parseDouble(txtFiyat.getText()));
                listele();
                JOptionPane.showMessageDialog(this, "Güncellendi.");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Hata: Değerleri kontrol et."); }
        });

        btnTemizle.addActionListener(e -> { temizle(); listele(); });

        ActionListener aramaAction = e -> { tabloyuDoldur(yonetim.kitapAra(txtArama.getText())); };
        
        btnListele.addActionListener(aramaAction);
        txtArama.addActionListener(aramaAction);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtId.setText(String.valueOf(model.getValueAt(row, 0))); 
                txtAd.setText(model.getValueAt(row, 1).toString());
                txtYazar.setText(model.getValueAt(row, 2).toString());
                txtKategori.setText(model.getValueAt(row, 3).toString());
                txtStok.setText(model.getValueAt(row, 4).toString());
                txtFiyat.setText(model.getValueAt(row, 5).toString());
                
                txtId.setEditable(false);
                txtId.setBackground(new Color(230, 230, 230));
            }
        });
    }

    // >>>>> YARDIMCI METOTLAR <<<<<

    // 1. KİTAP ADI KONTROLÜ: Harf, Rakam ve Boşluk serbest. (Özel karakter yasak)
    private boolean isGecersizKitapAdi(String metin) {
        if (metin == null || metin.isEmpty()) return false;
        // Eğer içinde Harf, Rakam veya Boşluk DIŞINDA bir şey varsa TRUE döner (yani geçersizdir).
        return !metin.matches("[a-zA-Z0-9çÇğĞıİöÖşŞüÜ\\s]*");
    }

    // 2. YAZAR/KATEGORİ KONTROLÜ: Sadece Harf ve Boşluk serbest. (RAKAM ve Özel karakter yasak)
    private boolean isGecersizYaziAlani(String metin) {
        if (metin == null || metin.isEmpty()) return false;
        // Eğer içinde Harf ve Boşluk DIŞINDA bir şey varsa (Rakam dahil) TRUE döner.
        return !metin.matches("[a-zA-ZçÇğĞıİöÖşŞüÜ\\s]*");
    }

    private int mevcutToplamStokHesapla() {
        int toplam = 0;
        for (Kitap k : yonetim.getKitapListesi()) {
            toplam += k.getStokAdedi();
        }
        return toplam;
    }

    private void listele() { 
        tabloyuDoldur(yonetim.getKitapListesi());
        
        int toplam = mevcutToplamStokHesapla();
        
        lblToplamStok.setText("Depo Doluluğu: " + toplam + " / " + MAX_TOPLAM_DEPO_KAPASITESI);
        
        barDepoDurumu.setValue(toplam);
        
        int yuzde = (int) ((double)toplam / MAX_TOPLAM_DEPO_KAPASITESI * 100);
        barDepoDurumu.setString("%" + yuzde); 

        if (toplam >= 2000) {
            barDepoDurumu.setForeground(Color.RED); 
        } else if (toplam >= 1500) {
            barDepoDurumu.setForeground(new Color(204, 70, 0)); 
        } else if (toplam > 1000) {
            barDepoDurumu.setForeground(Color.ORANGE);
        } else {
            barDepoDurumu.setForeground(new Color(0, 150, 0)); 
        }
    }

    private void tabloyuDoldur(ArrayList<Kitap> liste) {
        model.setRowCount(0); 
        for (Kitap k : liste) {
            model.addRow(new Object[]{k.getId(), k.getAd(), k.getYazar(), k.getKategori(), k.getStokAdedi(), k.getFiyat()});
        }
    }

    private void temizle() {
        txtId.setText(""); txtAd.setText(""); txtYazar.setText(""); 
        txtKategori.setText(""); txtStok.setText(""); txtFiyat.setText("");
        table.clearSelection();
        
        txtId.setEditable(true);
        txtId.setBackground(Color.WHITE);
    }

    private void addFormItem(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3; panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7; panel.add(field, gbc);
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg); btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false); btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return btn;
    }
}