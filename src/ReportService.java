import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class ReportService {

    // Method untuk GUI yang return String
    public String generateReport(BarangService barangService, PesananService pesananService) {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════════════╗\n");
        sb.append("║              LAPORAN DISTRIBUSI PUSAT GALON                  ║\n");
        sb.append("╠══════════════════════════════════════════════════════════════╣\n");
        sb.append("║ Waktu Generate: " + String.format("%-42s", LocalDateTime.now().toString().substring(0, 19)) + " ║\n");
        sb.append("╚══════════════════════════════════════════════════════════════╝\n\n");

        // Statistik ringkas
        ArrayList<Barang> barangs = barangService.getAllBarang();
        ArrayList<Pesanan> pesanans = pesananService.getAllPesanan();
        int totalStokBaru = barangs.stream().mapToInt(Barang::getStokBaru).sum();
        int totalStokBekas = barangs.stream().mapToInt(Barang::getStokBekas).sum();
        long pesananPending = pesanans.stream().filter(p -> p.getStatus().equals("Pending")).count();
        long pesananSelesai = pesanans.stream().filter(p -> p.getStatus().equals("Selesai")).count();
        
        sb.append("== RINGKASAN DISTRIBUSI ==\n");
        sb.append("Total Stok Baru di Gudang    : " + totalStokBaru + " unit\n");
        sb.append("Total Stok Bekas Terkumpul   : " + totalStokBekas + " unit\n");
        sb.append("Pesanan Pending              : " + pesananPending + " pesanan\n");
        sb.append("Transaksi Selesai            : " + pesananSelesai + " transaksi\n\n");

        // Detail barang
        sb.append("== DETAIL INVENTORI ==\n");
        for (Barang b : barangs) {
            sb.append(String.format("ID %d: %s (%s) | Baru: %d | Bekas: %d | Pecah: %d | Rp %.0f\n", 
                b.getId(), b.getNama(), b.getJenis(), 
                b.getStokBaru(), b.getStokBekas(), b.getStokPecah(), b.getHarga()));
        }

        sb.append("\n== RIWAYAT PESANAN ==\n");
        for (Pesanan p : pesanans) {
            Barang b = barangService.cariBarang(p.getBarangId());
            String namaBarang = (b != null) ? b.getNama() : "ID " + p.getBarangId();
            sb.append(String.format("Pesanan #%d: %s x%d | %s | %s | %s\n", 
                p.getId(), namaBarang, p.getJumlah(), p.getPemesan(), 
                p.getStatus(), p.getWaktu().toString().substring(0, 19)));
        }

        return sb.toString();
    }

    public static void generateReportToFile(BarangService barangService, PesananService pesananService) {
        String fileName = "laporan_distribusi.txt";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName, false))) {
            bw.write("╔══════════════════════════════════════════════════════════════╗\n");
            bw.write("║              LAPORAN DISTRIBUSI PUSAT GALON                  ║\n");
            bw.write("╠══════════════════════════════════════════════════════════════╣\n");
            bw.write("║ Waktu Generate: " + String.format("%-42s", LocalDateTime.now().toString().substring(0, 19)) + " ║\n");
            bw.write("╚══════════════════════════════════════════════════════════════╝\n\n");

            // Statistik ringkas
            ArrayList<Barang> barangs = barangService.getAllBarang();
            ArrayList<Pesanan> pesanans = pesananService.getAllPesanan();
            int totalStokBaru = barangs.stream().mapToInt(Barang::getStokBaru).sum();
            int totalStokBekas = barangs.stream().mapToInt(Barang::getStokBekas).sum();
            long pesananPending = pesanans.stream().filter(p -> p.getStatus().equals("Pending")).count();
            long pesananSelesai = pesanans.stream().filter(p -> p.getStatus().equals("Selesai")).count();
            
            bw.write("== RINGKASAN DISTRIBUSI ==\n");
            bw.write("Total Stok Baru di Gudang    : " + totalStokBaru + " unit\n");
            bw.write("Total Stok Bekas Terkumpul   : " + totalStokBekas + " unit\n");
            bw.write("Pesanan Pending              : " + pesananPending + " pesanan\n");
            bw.write("Transaksi Selesai            : " + pesananSelesai + " transaksi\n\n");

            bw.write("== DETAIL STOK GUDANG ==\n");
            for (Barang b : barangs) {
                bw.write("ID " + b.getId() + " | " + b.getNama() + " (" + b.getJenis() + ")\n");
                bw.write("  - Stok Baru: " + b.getStokBaru() + " | Bekas: " + b.getStokBekas() + 
                        " | Pecah: " + b.getStokPecah() + " | Harga: Rp " + b.getHarga() + "\n");
                if (b.getStokBaru() <= 5) {
                    bw.write("  ⚠️  PERHATIAN: Stok baru hampir habis!\n");
                }
                bw.write("\n");
            }
            
            bw.write("== RIWAYAT TRANSAKSI DISTRIBUSI ==\n");
            for (Pesanan p : pesanans) {
                bw.write("Transaksi " + p.getId() + " | " + p.getPemesan() + " | " + p.getStatus() + "\n");
                bw.write("  - Barang ID: " + p.getBarangId() + " | Jumlah: " + p.getJumlah() + 
                        " | Waktu: " + p.getWaktu().toString().substring(0, 19) + "\n\n");
            }

            bw.write("== AKHIR LAPORAN ==\n");
            bw.write("Laporan distribusi berhasil di-generate.\n");
            System.out.println("✅ Laporan distribusi berhasil dibuat: " + fileName);
            System.out.println("📊 Ringkasan: " + barangs.size() + " jenis barang, " + pesanans.size() + " transaksi");
        } catch (IOException e) {
            System.err.println("❌ Gagal membuat laporan: " + e.getMessage());
        }
    }
}
