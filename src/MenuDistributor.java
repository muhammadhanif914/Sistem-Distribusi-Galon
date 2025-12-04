import java.util.Scanner;

public class MenuDistributor implements Observer {
    private BarangService barangService;
    private PesananService pesananService;
    private Scanner input = new Scanner(System.in);

    public MenuDistributor(BarangService barangService, PesananService pesananService) {
        this.barangService = barangService;
        this.pesananService = pesananService;
    }

    public void show() {
        int pilih;
        do {
            System.out.println("\n=== MENU DISTRIBUTOR - PUSAT DISTRIBUSI ===");
            System.out.println("\n--- BARANG MASUK ---");
            System.out.println("1. Terima Barang Baru dari Pabrik");
            System.out.println("2. Terima Barang Bekas/Pecah dari Toko/Sales");
            System.out.println("\n--- BARANG KELUAR ---");
            System.out.println("3. Lihat & Kelola Stok Gudang");
            System.out.println("4. Proses Pesanan Toko/Sales");
            System.out.println("5. Kirim Barang Bekas/Pecah ke Pabrik");
            System.out.println("\n--- MANAJEMEN ---");
            System.out.println("6. Lihat Semua Pesanan");
            System.out.println("7. Generate Laporan Distribusi");
            System.out.println("8. Keluar");
            System.out.print("Pilih: ");
            pilih = Integer.parseInt(input.nextLine());

            switch (pilih) {
                case 1:
                    terimaBarangDariPabrik();
                    break;
                case 2:
                    terimaBarangBekasFromTokoSales();
                    break;
                case 3:
                    barangService.tampilkanBarang();
                    break;
                case 4:
                    prosesPesanan();
                    break;
                case 5:
                    kirimBekasKePabrik();
                    break;
                case 6:
                    pesananService.tampilkanPesanan();
                    break;
                case 7:
                    ReportService.generateReportToFile(barangService, pesananService);
                    break;
                case 8:
                    System.out.println("Keluar Distributor...");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        } while (pilih != 8);
    }

    private void terimaBarangDariPabrik() {
        System.out.println("\n=== PENERIMAAN BARANG DARI PABRIK ===");
        System.out.print("Nama barang: ");
        String nama = input.nextLine();
        System.out.print("Jenis (Tutup/Galon): ");
        String jenis = input.nextLine();
        System.out.print("Jumlah diterima: ");
        int jumlah = Integer.parseInt(input.nextLine());
        System.out.print("Harga per unit: ");
        double harga = Double.parseDouble(input.nextLine());
        
        Barang b = barangService.tambahBarang(nama, jenis, jumlah, harga);
        if (b != null) {
            System.out.println("✅ Barang berhasil diterima dan dicatat di gudang.");
            System.out.println("📦 Total stok baru sekarang: " + b.getStokBaru());
        }
    }

    private void prosesPesanan() {
        System.out.println("\n=== PROSES PESANAN TOKO/SALES ===");
        pesananService.tampilkanPesanan();
        System.out.print("\nMasukkan ID pesanan yang akan diproses: ");
        int id = Integer.parseInt(input.nextLine());
        
        Pesanan p = pesananService.cariPesanan(id);
        if (p != null) {
            System.out.println("\nDetail Pesanan:");
            System.out.println("Pemesan: " + p.getPemesan());
            System.out.println("Barang ID: " + p.getBarangId());
            System.out.println("Jumlah: " + p.getJumlah());
            System.out.println("Status: " + p.getStatus());
            
            System.out.print("Konfirmasi proses pesanan ini? (y/n): ");
            String konfirmasi = input.nextLine();
            if (konfirmasi.equalsIgnoreCase("y")) {
                boolean success = pesananService.prosesPesanan(id);
                if (success) {
                    System.out.println("✅ Pesanan berhasil diproses. Barang siap untuk didistribusikan.");
                }
            }
        }
    }

    private void terimaBarangBekasFromTokoSales() {
        System.out.println("\n=== PENERIMAAN BARANG BEKAS/PECAH DARI TOKO/SALES ===");
        barangService.tampilkanBarang();
        System.out.print("\nMasukkan ID barang yang diterima: ");
        int id = Integer.parseInt(input.nextLine());
        System.out.print("Jumlah barang bekas: ");
        int bekasQty = Integer.parseInt(input.nextLine());
        System.out.print("Jumlah barang pecah: ");
        int pecahQty = Integer.parseInt(input.nextLine());
        
        barangService.updateStok(id, 0, bekasQty, pecahQty);
        System.out.println("✅ Barang bekas/pecah berhasil diterima dan dicatat di gudang.");
    }

    private void kirimBekasKePabrik() {
        System.out.println("\n=== PENGIRIMAN BARANG BEKAS/PECAH KE PABRIK ===");
        barangService.tampilkanBarang();
        System.out.print("\nMasukkan ID barang (bekas) yang dikirim ke pabrik: ");
        int id = Integer.parseInt(input.nextLine());
        System.out.print("Jumlah yang dikirim: ");
        int jumlah = Integer.parseInt(input.nextLine());
        boolean ok = barangService.kurangiStokBekas(id, jumlah);
        if (ok) {
            System.out.println("✅ Barang bekas berhasil dikirim ke pabrik untuk daur ulang.");
        } else {
            System.out.println("❌ Stok bekas tidak cukup atau barang tidak ditemukan.");
        }
    }
    @Override
    public void update(String event, Object data) {
        System.out.println("\n🔔 [PUSAT DISTRIBUSI] " + event);
        if (data instanceof Barang) {
            Barang b = (Barang) data;
            System.out.println("📦 Barang: " + b.getNama() + " | Stok Baru: " + b.getStokBaru() + 
                             " | Stok Bekas: " + b.getStokBekas() + " | Harga: " + b.getHarga());
            if (event.equals("stok_hampir_habis")) {
                System.out.println("⚠️  PERINGATAN: Stok barang hampir habis! Segera pesan dari pabrik.");
            }
        } else if (data instanceof Pesanan) {
            Pesanan p = (Pesanan) data;
            System.out.println("📋 Pesanan ID " + p.getId() + " dari " + p.getPemesan() + " | Status: " + p.getStatus());
            if (event.equals("pesanan_buat")) {
                System.out.println("💼 Pesanan baru masuk - siap untuk diproses");
            }
        }
    }
}
