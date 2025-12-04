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

    // tampilkan hanya pesanan yang dibuat oleh pemesan tertentu
    public void tampilkanPesananUntuk(String pemesan) {
        System.out.println("\n╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    STATUS PESANAN SAYA                      ║");
        System.out.println("║                     Pelanggan: " + String.format("%-28s", pemesan.toUpperCase()) + " ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        
        boolean any = false;
        int count = 0;
        for (Pesanan p : listPesanan) {
            if (p.getPemesan().equals(pemesan)) {
                any = true;
                count++;
                
                Barang b = barangService.cariBarang(p.getBarangId());
                String namaBarang = (b != null) ? b.getNama() : "ID " + p.getBarangId();
                String jenisBarang = (b != null) ? b.getJenis() : "Unknown";
                double harga = (b != null) ? b.getHarga() : 0;
                double totalHarga = harga * p.getJumlah();
                
                String statusIcon = getStatusIcon(p.getStatus());
                String statusColor = getStatusDescription(p.getStatus());
                
                System.out.println("\n┌─ PESANAN #" + p.getId() + " ─────────────────────────────────────┐");
                System.out.println("│ 📦 Barang    : " + String.format("%-35s", namaBarang + " (" + jenisBarang + ")") + "│");
                System.out.println("│ 📊 Jumlah    : " + String.format("%-35s", p.getJumlah() + " unit") + "│");
                System.out.println("│ 💰 Total     : " + String.format("%-35s", "Rp " + String.format("%.0f", totalHarga)) + "│");
                System.out.println("│ " + statusIcon + " Status    : " + String.format("%-35s", statusColor) + "│");
                System.out.println("│ 📋 Detail    : " + String.format("%-35s", p.getDetailStatus() != null ? p.getDetailStatus() : "-") + "│");
                System.out.println("│ 🕐 Dipesan   : " + String.format("%-35s", formatDateTime(p.getWaktu())) + "│");
                System.out.println("│ 🕑 Update    : " + String.format("%-35s", formatDateTime(p.getWaktuUpdate() != null ? p.getWaktuUpdate() : p.getWaktu())) + "│");
                System.out.println("└──────────────────────────────────────────────────────────┘");
            }
        }
        
        if (!any) {
            System.out.println("\n📋 Belum ada pesanan untuk akun ini.");
            System.out.println("💡 Silakan buat pesanan baru melalui menu 'Pesan Barang'.");
        } else {
            System.out.println("\n📊 Total pesanan Anda: " + count + " pesanan");
        }
    }

    public Pesanan cariPesanan(int id) {
        for (Pesanan p : listPesanan) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    // return a copy of pesanan list for reporting
    public ArrayList<Pesanan> getAllPesanan() {
        return new ArrayList<>(listPesanan);
    }

    // proses pesanan: kurangi stok dan ubah status jadi Diproses (oleh Distributor)
    public boolean prosesPesanan(int idPesanan) {
        Pesanan p = cariPesanan(idPesanan);
        if (p == null) {
            System.out.println("❌ Pesanan tidak ditemukan.");
            return false;
        }
        if (!p.getStatus().equals("Pending")) {
            System.out.println("❌ Pesanan bukan dalam status Pending. Status saat ini: " + p.getStatus());
            return false;
        }
        
        Barang b = barangService.cariBarang(p.getBarangId());
        if (b == null) {
            System.out.println("❌ Barang tidak ditemukan di gudang.");
            return false;
        }
        
        boolean ok = barangService.kurangiStokBaru(p.getBarangId(), p.getJumlah());
        if (ok) {
            p.updateStatus("Diproses", "Barang sedang disiapkan dan dikemas untuk pengiriman");
            System.out.println("✅ [DISTRIBUTOR] Pesanan ID " + idPesanan + " berhasil diproses.");
            System.out.println("📦 Barang " + b.getNama() + " (" + p.getJumlah() + " unit) siap didistribusikan ke " + p.getPemesan());
            notifyObservers("pesanan_diproses", p);
            saveToFile();
            return true;
        } else {
            System.out.println("❌ Stok tidak cukup untuk memproses pesanan ini. Stok tersedia: " + b.getStokBaru());
            p.updateStatus("Pending", "Menunggu stok barang tersedia di gudang distributor");
            saveToFile();
            return false;
        }
    }

    // bayar pesanan: ubah status jadi Selesai dan cetak nota
    public boolean bayarPesanan(int idPesanan) {
        Pesanan p = cariPesanan(idPesanan);
        if (p == null) {
            System.out.println("❌ Pesanan tidak ditemukan.");
            return false;
        }
        if (p.getStatus().equals("Selesai")) {
            System.out.println("✅ Pesanan ini sudah dibayar dan selesai.");
            return false;
        }
        if (p.getStatus().equals("Pending")) {
            System.out.println("⚠️  Pesanan masih dalam tahap Pending. Tunggu distributor memproses pesanan terlebih dahulu.");
            return false;
        }
        
        p.updateStatus("Selesai", "Pembayaran berhasil, barang telah didistribusikan");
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

    // Helper methods untuk format tampilan
    private String getStatusIcon(String status) {
        switch (status) {
            case "Pending": return "⏳";
            case "Diproses": return "🔄";
            case "Selesai": return "✅";
            case "Dibatalkan": return "❌";
            default: return "📋";
        }
    }
    
    private String getStatusDescription(String status) {
        switch (status) {
            case "Pending": return "Menunggu Pemrosesan";
            case "Diproses": return "Sedang Diproses";
            case "Selesai": return "Selesai & Terbayar";
            case "Dibatalkan": return "Dibatalkan";
            default: return status;
        }
    }
    
    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "-";
        return dateTime.toString().replace("T", " ").substring(0, 19);
    }
    
    // Method untuk update status dengan berbagai pilihan
    public void updateStatusPesanan(int idPesanan, String status, String detailStatus) {
        Pesanan p = cariPesanan(idPesanan);
        if (p != null) {
            p.updateStatus(status, detailStatus);
            saveToFile();
            notifyObservers("pesanan_update", p);
        }
    }
    
    // Method untuk distributor mengirim barang
    public boolean kirimBarang(int idPesanan) {
        Pesanan p = cariPesanan(idPesanan);
        if (p == null) {
            System.out.println("❌ Pesanan tidak ditemukan.");
            return false;
        }
        if (!p.getStatus().equals("Diproses")) {
            System.out.println("❌ Pesanan harus dalam status 'Diproses' untuk dikirim.");
            return false;
        }
        
        p.updateStatus("Dikirim", "Barang sedang dalam perjalanan ke pelanggan");
        System.out.println("🚚 Barang untuk pesanan ID " + idPesanan + " telah dikirim!");
        saveToFile();
        notifyObservers("pesanan_dikirim", p);
        return true;
    }

    // cetak nota transaksi distributor
    private void cetakNota(Pesanan p) {
        Barang b = barangService.cariBarang(p.getBarangId());
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║        NOTA TRANSAKSI DISTRIBUSI     ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║ Distributor: PUSAT DISTRIBUSI GALON  ║");
        System.out.println("║ ID Transaksi : " + String.format("%-22s", p.getId()) + " ║");
        System.out.println("║ Waktu        : " + String.format("%-22s", LocalDateTime.now().toString().substring(0, 19)) + " ║");
        System.out.println("║ Pelanggan    : " + String.format("%-22s", p.getPemesan()) + " ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║ Barang       : " + String.format("%-22s", (b != null ? b.getNama() : ("ID " + p.getBarangId()))) + " ║");
        System.out.println("║ Jumlah       : " + String.format("%-22s", p.getJumlah()) + " ║");
        if (b != null) {
            double harga = b.getHarga();
            double total = harga * p.getJumlah();
            System.out.println("║ Harga/unit   : " + String.format("Rp %-19.0f", harga) + " ║");
            System.out.println("║ Total Bayar  : " + String.format("Rp %-19.0f", total) + " ║");
        }
        System.out.println("║ Status       : " + String.format("%-22s", p.getStatus()) + " ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println("    Terima kasih atas kepercayaan Anda!");
        System.out.println("   Barang telah didistribusikan dengan baik.\n");
    }
}
