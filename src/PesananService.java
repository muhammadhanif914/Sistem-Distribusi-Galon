import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.IOException;

public class PesananService implements Subject {

    private ArrayList<Pesanan> listPesanan = new ArrayList<>();
    private int nextId = 1;
    private BarangService barangService;
    private List<Observer> observers = new ArrayList<>();
    

    public PesananService(BarangService barangService) {
        this.barangService = barangService;
        boolean loaded = loadFromFile();
        if (!loaded) {
            // start with empty list
            this.listPesanan = new ArrayList<>();
            this.nextId = 1;
        }
    }

    // buat pesanan, mengembalikan objek Pesanan jika berhasil
    public Pesanan buatPesanan(int barangId, int jumlah, String pemesan) {
        Barang b = barangService.cariBarang(barangId);

        if (b == null) {
            System.out.println("Barang tidak ditemukan.");
            return null;
        }

        if (b.getStokBaru() < jumlah) {
            System.out.println("Stok tidak cukup! Stok saat ini: " + b.getStokBaru());
            return null;
        }

        Pesanan p = new Pesanan(nextId++, barangId, jumlah, pemesan);
        listPesanan.add(p);
        System.out.println("Pesanan berhasil dibuat! ID Pesanan = " + p.getId());
        notifyObservers("pesanan_buat", p);
        saveToFile();
        return p;
    }

    public void tampilkanPesanan() {
        System.out.println("\n=== DATA PESANAN ===");
        if (listPesanan.isEmpty()) {
            System.out.println("Belum ada pesanan.");
            return;
        }
        for (Pesanan p : listPesanan) {
            System.out.println("ID: " + p.getId() +
                    " | Barang ID: " + p.getBarangId() +
                    " | Jumlah: " + p.getJumlah() +
                    " | Pemesan: " + p.getPemesan() +
                    " | Status: " + p.getStatus() +
                    " | Waktu: " + p.getWaktu());
        }
    }

    public Pesanan cariPesanan(int id) {
        for (Pesanan p : listPesanan) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    // proses pesanan: kurangi stok dan ubah status jadi Diproses
    public boolean prosesPesanan(int idPesanan) {
        Pesanan p = cariPesanan(idPesanan);
        if (p == null) {
            System.out.println("Pesanan tidak ditemukan.");
            return false;
        }
        if (!p.getStatus().equals("Pending")) {
            System.out.println("Pesanan bukan dalam status Pending.");
            return false;
        }
        boolean ok = barangService.kurangiStokBaru(p.getBarangId(), p.getJumlah());
        if (ok) {
            p.setStatus("Diproses");
            System.out.println("Pesanan ID " + idPesanan + " berhasil diproses.");
            notifyObservers("pesanan_diproses", p);
            saveToFile();
            return true;
        } else {
            System.out.println("Stok tidak cukup untuk memproses pesanan ini.");
            return false;
        }
    }

    // bayar pesanan: ubah status jadi Selesai dan cetak nota
    public boolean bayarPesanan(int idPesanan) {
        Pesanan p = cariPesanan(idPesanan);
        if (p == null) {
            System.out.println("Pesanan tidak ditemukan.");
            return false;
        }
        if (p.getStatus().equals("Selesai")) {
            System.out.println("Pesanan sudah dibayar.");
            return false;
        }
        p.setStatus("Selesai");
        cetakNota(p);
        notifyObservers("pesanan_selesai", p);
        saveToFile();
        return true;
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

    // persistence for pesanan
    private static final String DATA_FILE = "pesanan.dat";

    private synchronized void saveToFile() {
        try (FileOutputStream fos = new FileOutputStream(DATA_FILE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(listPesanan);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data pesanan: " + e.getMessage());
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
                this.listPesanan = (ArrayList<Pesanan>) obj;
                int maxId = 0;
                for (Pesanan p : listPesanan) if (p.getId() > maxId) maxId = p.getId();
                this.nextId = maxId + 1;
                return true;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Gagal memuat data pesanan: " + e.getMessage());
        }
        return false;
    }

    // cetak nota sederhana ke console
    private void cetakNota(Pesanan p) {
        Barang b = barangService.cariBarang(p.getBarangId());
        System.out.println("\n=== NOTA PEMBAYARAN ===");
        System.out.println("ID Pesanan : " + p.getId());
        System.out.println("Waktu      : " + LocalDateTime.now());
        System.out.println("Pemesan    : " + p.getPemesan());
        System.out.println("Barang     : " + (b != null ? b.getNama() : ("ID " + p.getBarangId())));
        System.out.println("Jumlah     : " + p.getJumlah());
        // jika mau tambahkan harga, field harga bisa ditambah di Barang dan dihitung di sini
        System.out.println("Status     : " + p.getStatus());
        System.out.println("========================\n");
    }
}
