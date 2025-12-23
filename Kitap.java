public class Kitap {
    private int id; 
    private String ad;
    private String yazar;
    private String kategori;
    private int stokAdedi;
    private double fiyat;

    // Yapıcı Metot Kitap nesnesini tanımladık
    public Kitap(int id, String ad, String yazar, String kategori, int stokAdedi, double fiyat) {
        this.id = id;
        this.ad = ad;
        this.yazar = yazar;
        this.kategori = kategori;
        this.stokAdedi = stokAdedi;
        this.fiyat = fiyat;
    }

    // Dosyaya yazma formatı
    public String dosyayaCevir() {
        return id + "|" + ad + "|" + yazar + "|" + kategori + "|" + stokAdedi + "|" + fiyat;
    }

    // Getter ve Setterlar 
    public int getId() { return id; } 
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }
    public String getYazar() { return yazar; }
    public void setYazar(String yazar) { this.yazar = yazar; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public int getStokAdedi() { return stokAdedi; }
    public void setStokAdedi(int stokAdedi) { this.stokAdedi = stokAdedi; }
    public double getFiyat() { return fiyat; }
    public void setFiyat(double fiyat) { this.fiyat = fiyat; }

    @Override
    public String toString() {
        return "ID: " + id + " - Kitap: " + ad + " (" + yazar + ") - " + stokAdedi + " Adet - " + fiyat + " TL";
    }
}