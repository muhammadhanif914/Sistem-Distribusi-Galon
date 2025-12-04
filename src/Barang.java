import java.io.Serializable;

public class Barang implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String nama;
    private String jenis;
    private int stokBaru;
    private int stokBekas;
    private int stokPecah;
    private double harga;

    public Barang(int id, String nama, String jenis, int stokBaru, double harga) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
        this.stokBaru = stokBaru;
        this.stokBekas = 0;
        this.stokPecah = 0;
        this.harga = harga;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getJenis() { return jenis; }
    public int getStokBaru() { return stokBaru; }
    public int getStokBekas() { return stokBekas; }
    public int getStokPecah() { return stokPecah; }

    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    public void setStokBaru(int stokBaru) { this.stokBaru = stokBaru; }
    public void setStokBekas(int stokBekas) { this.stokBekas = stokBekas; }
    public void setStokPecah(int stokPecah) { this.stokPecah = stokPecah; }
}
