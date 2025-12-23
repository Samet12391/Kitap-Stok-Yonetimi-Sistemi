import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Stack;

// Bu sınıf projenin "beyni". Veritabanı işlemleri burada dönüyor.
public class StokYonetimi {
    
    // Kitapları sıralı bir listede tutmak için ArrayList kullandık.
    private ArrayList<Kitap> kitapListesi;
    
    // ID kontrolünü çok hızlı yapmak için HashMap kullandık.
    private HashMap<Integer, Kitap> kitapHaritasi;
    
    // "Geri Al" özelliği için Stack (Yığın) yapısı. En son silineni en başta tutar (LIFO mantığı).
    private Stack<Kitap> silinenKitaplar;

    private final String DOSYA_ADI = "veriler.txt"; 

    // Kurucu Metot: Program açıldığında çalışır.
    public StokYonetimi() {
        kitapListesi = new ArrayList<>();
        kitapHaritasi = new HashMap<>(); 
        silinenKitaplar = new Stack<>(); 
        
        // Program başlar başlamaz eski kayıtları dosyadan belleğe yüklüyoruz.
        dosyadanYukle(); 
    }

    // Yeni kitap ekleme metodu.
    public void kitapEkle(Kitap yeniKitap) {
        kitapListesi.add(yeniKitap);             // Listeye ekle (Arayüz için)
        kitapHaritasi.put(yeniKitap.getId(), yeniKitap); // Haritaya ekle (Hızlı erişim için)
        dosyayaKaydet();                         // Ve hemen dosyaya yaz ki veri kaybolmasın.
    }

    // Aynı ID'ye sahip kitap var mı diye kontrol ediyoruz.
    public boolean kitapVarMi(int id) {
        return kitapHaritasi.containsKey(id);
    }

    // Kitap silme işlemi. Ama gerçekten silmiyoruz, "Geri Al" yığınına atıyoruz.
    public void kitapSil(int id) {
        Kitap silinecek = kitapHaritasi.get(id); // Önce kitabı bul
        if (silinecek != null) {
            silinenKitaplar.push(silinecek);     // Yığına yedekle
            kitapListesi.remove(silinecek);      // Listeden sil
            kitapHaritasi.remove(id);            // Haritadan sil
            dosyayaKaydet();                     // Güncel hali dosyaya kaydet
        }
    }

    // Güncelleme işlemi
    public void kitapGuncelle(int id, String yeniAd, String yeniYazar, String yeniKat, int yeniStok, double yeniFiyat) {
        Kitap k = kitapHaritasi.get(id); // Güncellenecek kitabı bul
        if (k != null) {
            // Setter metodlarıyla yeni bilgileri yüklüyoruz.
            k.setAd(yeniAd);
            k.setYazar(yeniYazar);
            k.setKategori(yeniKat);
            k.setStokAdedi(yeniStok);
            k.setFiyat(yeniFiyat);
            dosyayaKaydet(); // Değişiklikleri dosyaya yansıt.
        }
    }
    
    // Silinen son kitabı kurtarma.
    public boolean sonSilineniGeriAl() {
        if (!silinenKitaplar.isEmpty()) {
            Kitap geriGelen = silinenKitaplar.pop(); // Stack'in en tepesindeki (son silinen) kitabı al.
            
            // Eğer bu ID tekrar kullanılmadıysa geri yükle.
            if (!kitapHaritasi.containsKey(geriGelen.getId())) {
                kitapEkle(geriGelen); // Normal ekleme fonksiyonunu çağırarak geri ekle.
                return true;
            }
        }
        return false; // Geri alınacak bir şey yoksa veya ID çakışması varsa başarısız dön.
    }

    // Arayüz bu listeyi isteyecek.
    public ArrayList<Kitap> getKitapListesi() {
        return kitapListesi;
    }

    // Gelişmiş arama algoritması.
    // Örn: Kullanıcı "Harry Rowling" yazarsa hem isme hem yazara bakıp bulabiliyor.
    public ArrayList<Kitap> kitapAra(String anahtarKelime) {
        ArrayList<Kitap> sonucListesi = new ArrayList<>();
        
        // Arama kutusu boşsa tüm listeyi geri döndür.
        if (anahtarKelime == null || anahtarKelime.trim().isEmpty()) {
            return new ArrayList<>(kitapListesi);
        }
        
        // Girilen metni boşluklardan böl (Örn: "Suç Dostoyevski" -> ["suç", "dostoyevski"])
        String[] arananKelimeler = anahtarKelime.trim().toLowerCase().split("\\s+");

        for (Kitap k : kitapListesi) {
            // Kitabın bütün bilgilerini tek bir uzun yazıya çevirip küçük harf yapıyorum.
            String kitapVerisi = (
                k.getId() + " " + 
                k.getAd() + " " + 
                k.getYazar() + " " + 
                k.getKategori()
            ).toLowerCase();

            boolean uyumlu = true;
            // Aranan TÜM kelimeler kitap verisinin içinde geçiyor mu?
            for (String kelime : arananKelimeler) {
                if (!kitapVerisi.contains(kelime)) {
                    uyumlu = false; // Bir tanesi bile yoksa bu kitap uyumlu değildir.
                    break;
                }
            }
            if (uyumlu) {
                sonucListesi.add(k); // Hepsi varsa sonuçlara ekle.
            }
        }
        return sonucListesi;
    }

    // Program açılınca "veriler.txt" dosyasını satır satır okuyan metot.
    private void dosyadanYukle() {
        File dosya = new File(DOSYA_ADI);
        if (!dosya.exists()) return; // Dosya yoksa (ilk çalıştırışsa) hiçbir şey yapma.

        try (BufferedReader br = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = br.readLine()) != null) { // Dosya bitene kadar oku
                if(satir.trim().isEmpty()) continue; // Boş satırları atla
                
                String[] veri = satir.split("\\|"); // Veriyi "|" işaretinden parçala
                if (veri.length == 6) { // Format doğru mu kontrol et (6 parça olmalı)
                    try {
                        // Verileri parçalayıp Kitap nesnesi oluşturuyoruz.
                        Kitap k = new Kitap(
                            Integer.parseInt(veri[0]), // ID
                            veri[1],                   // Ad
                            veri[2],                   // Yazar
                            veri[3],                   // Kategori
                            Integer.parseInt(veri[4]), // Stok
                            Double.parseDouble(veri[5]) // Fiyat
                        );
                        kitapListesi.add(k);
                        kitapHaritasi.put(k.getId(), k);
                    } catch (NumberFormatException e) {
                        System.err.println("Hatalı satır formatı: " + satir); // Sayı yerine harf geldiyse hata verme, o satırı atla.
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace(); 
        }
    }

    // Her değişiklikte (Ekle/Sil/Güncelle) listeyi baştan sona dosyaya yazar.
    private void dosyayaKaydet() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DOSYA_ADI))) {
            for (Kitap k : kitapListesi) {
                bw.write(k.dosyayaCevir()); // Kitap sınıfındaki formatı al (ID|Ad|Yazar...)
                bw.newLine(); // Alt satıra geç
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}