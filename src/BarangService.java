import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;

public class BarangService implements Subject {

    private static BarangService instance;
    private ArrayList<Barang> listBarang = new ArrayList<>();
    private int nextId = 1;
    private List<Observer> observers = new ArrayList<>();

    private BarangService() {
        // coba load dari file; jika tidak ada data, isi contoh
        boolean loaded = loadFromFile();
        if (!loaded) {
            tambahBarang("Tutup Galon A", "Tutup", 100);
            tambahBarang("Galon 19L", "Galon", 50);
            // simpan initial data
            saveToFile();
        }
    }

    public static synchronized BarangService getInstance() {
        if (instance == null) {
            instance = new BarangService();
        }
        return instance;
    }

    public Barang tambahBarang(String nama, String jenis, int stokBaru) {
        Barang b = new Barang(nextId++, nama, jenis, stokBaru, 0, 0);
        listBarang.add(b);
        System.out.println("Barang berhasil ditambahkan! ID = " + b.getId());
        notifyObservers("barang_tambah", b);
        saveToFile();
        return b;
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
                    " | Stok Pecah: " + b.getStokPecah());
        }
    }

    public Barang cariBarang(int id) {
        for (Barang b : listBarang) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    // menambah stok (pabrik atau barang bekas masuk)
    public void updateStok(int id, int tambahBaru, int tambahBekas, int tambahPecah) {
        Barang b = cariBarang(id);
        if (b != null) {
            b.setStokBaru(b.getStokBaru() + tambahBaru);
            b.setStokBekas(b.getStokBekas() + tambahBekas);
            b.setStokPecah(b.getStokPecah() + tambahPecah);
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

    // persistence: simple serialization to local file
    private static final String DATA_FILE = "barang.dat";

    private synchronized void saveToFile() {
        try (FileOutputStream fos = new FileOutputStream(DATA_FILE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(listBarang);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data barang: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private boolean loadFromFile() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return false;
        try (FileInputStream fis = new FileInputStream(f);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            Object obj = ois.readObject();
            if (obj instanceof ArrayList) {
                this.listBarang = (ArrayList<Barang>) obj;
                // recalc nextId
                int maxId = 0;
                for (Barang b : listBarang) if (b.getId() > maxId) maxId = b.getId();
                this.nextId = maxId + 1;
                return true;
            }
        } catch (IOException | ClassNotFoundException e) {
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
