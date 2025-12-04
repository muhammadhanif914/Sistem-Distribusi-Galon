import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

public class BarangService implements Subject {

    private static BarangService instance;
    private ArrayList<Barang> listBarang = new ArrayList<>();
    private int nextId = 1;
    private List<Observer> observers = new ArrayList<>();
    private static final int LOW_STOCK_THRESHOLD = 5;

    private BarangService() {
        // coba load dari file; jika tidak ada data, isi contoh
        boolean loaded = loadFromFile();
        if (!loaded || listBarang.isEmpty()) {
            // Seed default dataset when no file exists
            seedDefaultTutupIfMissing();
            // Tambah contoh galon kosong untuk variasi
            tambahBarang("Galon 19L Standar", "Galon", 50, 80.0);
            saveToFile();
        }
    }

    public static synchronized BarangService getInstance() {
        if (instance == null) {
            instance = new BarangService();
        }
        return instance;
    }

    public Barang tambahBarang(String nama, String jenis, int stokBaru, double harga) {
        Barang b = new Barang(nextId++, nama, jenis, stokBaru, harga);
        listBarang.add(b);
        System.out.println("Barang berhasil ditambahkan! ID = " + b.getId());
        notifyObservers("barang_tambah", b);
        saveToFile();
        return b;
    }

    public boolean updateHarga(int id, double hargaBaru) {
        Barang b = cariBarang(id);
        if (b == null) return false;
        b.setHarga(hargaBaru);
        notifyObservers("harga_update", b);
        saveToFile();
        return true;
    }

    public void tampilkanBarang() {
        System.out.println("\n=== DATA BARANG ===");
        if (listBarang.isEmpty()) {
            System.out.println("Belum ada barang.");
            return;
        }
        for (Barang b : listBarang) {
            System.out.println("ID: " + b.getId() +
                    " | Nama: " + b.getNama() +
                    " | Jenis: " + b.getJenis() +
                    " | Stok Baru: " + b.getStokBaru() +
                    " | Stok Bekas: " + b.getStokBekas() +
                    " | Stok Pecah: " + b.getStokPecah() +
                    " | Harga: " + b.getHarga());
        }
    }

    // tampilkan hanya barang yang masih punya stok baru (tersedia)
    public void tampilkanBarangTersedia() {
        System.out.println("\n=== BARANG TERSEDIA (Stok Baru > 0) ===");
        boolean any = false;
        for (Barang b : listBarang) {
            if (b.getStokBaru() > 0) {
                any = true;
                System.out.println("ID: " + b.getId() +
                        " | Nama: " + b.getNama() +
                        " | Jenis: " + b.getJenis() +
                        " | Stok Baru: " + b.getStokBaru() +
                        " | Harga: " + b.getHarga());
            }
        }
        if (!any) System.out.println("Tidak ada barang baru tersedia saat ini.");
    }

    public Barang cariBarang(int id) {
        for (Barang b : listBarang) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    // return a copy of current list for reporting
    public ArrayList<Barang> getAllBarang() {
        return new ArrayList<>(listBarang);
    }

    // menambah stok (pabrik atau barang bekas masuk)
    public void updateStok(int id, int tambahBaru, int tambahBekas, int tambahPecah) {
        Barang b = cariBarang(id);
        if (b != null) {
            int stokBaruTotal = b.getStokBaru() + tambahBaru;
            int stokBekasTotal = b.getStokBekas() + tambahBekas;
            int stokPecahTotal = b.getStokPecah() + tambahPecah;
            
            b.setStokBaru(Math.max(0, stokBaruTotal));
            b.setStokBekas(Math.max(0, stokBekasTotal));
            b.setStokPecah(Math.max(0, stokPecahTotal));
            
            System.out.println("Stok berhasil diperbarui untuk ID " + id);
            notifyObservers("stok_update", b);
            saveToFile();
        } else {
            System.out.println("Barang tidak ditemukan.");
        }
    }

    // mengurangi stok baru saat pesanan diproses
    public boolean kurangiStokBaru(int id, int jumlah) {
        Barang b = cariBarang(id);
        if (b != null && b.getStokBaru() >= jumlah) {
            b.setStokBaru(b.getStokBaru() - jumlah);
            notifyObservers("stok_kurangi_baru", b);
            if (b.getStokBaru() <= LOW_STOCK_THRESHOLD) {
                notifyObservers("stok_hampir_habis", b);
            }
            saveToFile();
            return true;
        }
        return false;
    }

    // saat mengirim barang bekas ke pabrik, kurangi stok bekas
    public boolean kurangiStokBekas(int id, int jumlah) {
        Barang b = cariBarang(id);
        if (b != null && b.getStokBekas() >= jumlah) {
            b.setStokBekas(b.getStokBekas() - jumlah);
            notifyObservers("stok_kurangi_bekas", b);
            saveToFile();
            return true;
        }
        return false;
    }

    // persistence: text file
    private static final String DATA_FILE = "barangdata.txt";

    public synchronized void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            // Write header
            writer.println("ID|Nama|Jenis|StokBaru|StokBekas|StokPecah|HargaPerPcs");
            
            // Write data
            for (Barang b : listBarang) {
                writer.printf("%d|%s|%s|%d|%d|%d|%.2f%n",
                    b.getId(),
                    b.getNama(),
                    b.getJenis(),
                    b.getStokBaru(),
                    b.getStokBekas(),
                    b.getStokPecah(),
                    b.getHarga()
                );
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data barang: " + e.getMessage());
        }
    }

    // Seed 10 default Tutup items if missing, with 100 karung each (1.000 pcs/karung)
    public synchronized void seedDefaultTutupIfMissing() {
        String[] names = new String[] {
                "Tutup Galon Ulir Biru",
                "Tutup Galon Ulir Merah",
                "Tutup Galon Ulir Putih",
                "Tutup Galon Press Seal",
                "Tutup Galon Anti Bocor (Silicone Seal)",
                "Tutup Galon Mineral Standar AMDK",
                "Tutup Galon Food Grade Premium",
                "Tutup Galon Warna Campur (Mix Color)",
                "Tutup Galon Kuat & Tebal (Heavy Duty)",
                "Tutup Galon Ekonomis (Thin Cap)"
        };
        double[] hargaPerKarung = new double[] {55000, 57000, 60000, 50000, 70000, 52000, 75000, 48000, 80000, 42000};

        final int PACK_TUTUP = 1000;
        final int STOK_KARUNG = 100; // 100 karung default
        final int STOK_UNIT = PACK_TUTUP * STOK_KARUNG; // 100,000 pcs

        for (int i = 0; i < names.length; i++) {
            String nm = names[i];
            boolean exists = false;
            for (Barang b : listBarang) {
                if (b.getNama().equalsIgnoreCase(nm)) { exists = true; break; }
            }
            if (!exists) {
                double hargaPerPcs = hargaPerKarung[i] / PACK_TUTUP;
                tambahBarang(nm, "Tutup", STOK_UNIT, hargaPerPcs);
            }
        }
    }

    private boolean loadFromFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return false;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String line;
            boolean firstLine = true;
            
            while ((line = reader.readLine()) != null) {
                if (firstLine) { // Skip header
                    firstLine = false;
                    continue;
                }
                
                String[] parts = line.split("\\|");
                if (parts.length >= 7) {
                    int id = Integer.parseInt(parts[0].trim());
                    String nama = parts[1].trim();
                    String jenis = parts[2].trim();
                    int stokBaru = Integer.parseInt(parts[3].trim());
                    int stokBekas = Integer.parseInt(parts[4].trim());
                    int stokPecah = Integer.parseInt(parts[5].trim());
                    double harga = Double.parseDouble(parts[6].trim());
                    
                    Barang b = new Barang(id, nama, jenis, stokBaru, harga);
                    b.setStokBekas(stokBekas);
                    b.setStokPecah(stokPecah);
                    listBarang.add(b);
                    
                    if (id >= nextId) {
                        nextId = id + 1;
                    }
                }
            }
            return true;
        } catch (IOException e) {
            System.err.println("Gagal memuat data barang: " + e.getMessage());
        }
        return false;
    }

    // Subject implementation
    @Override
    public void registerObserver(Observer o) {
        if (o != null && !observers.contains(o)) observers.add(o);
    }

    @Override
    public void unregisterObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyObservers(String event, Object data) {
        for (Observer o : new ArrayList<>(observers)) {
            o.update(event, data);
        }
    }
}
