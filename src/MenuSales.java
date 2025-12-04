import java.util.Scanner;

public class MenuSales implements Observer {
    private BarangService barangService;
    private PesananService pesananService;
    private String username;
    private Scanner input = new Scanner(System.in);

    public MenuSales(String username, BarangService barangService, PesananService pesananService) {
        this.username = username;
        this.barangService = barangService;
        this.pesananService = pesananService;
    }

    public void show() {
        int pilih;
        do {
            System.out.println("\n=== PELANGGAN SALES - " + username.toUpperCase() + " ===");
            System.out.println("\n--- TRANSAKSI PEMBELIAN ---");
            System.out.println("1. Pesan Barang dari Distributor");
            System.out.println("2. Cek Status Pesanan Saya");
            System.out.println("3. Bayar Transaksi");
            System.out.println("\n--- PENYERAHAN BARANG ---");
            System.out.println("4. Serahkan Barang Bekas/Pecah ke Distributor");
            System.out.println("\n--- INFORMASI ---");
            System.out.println("5. Lihat Katalog Barang Tersedia");
            System.out.println("6. Keluar");
            System.out.print("Pilih: ");
            pilih = Integer.parseInt(input.nextLine());

            switch (pilih) {
                case 1:
                    pesanBarang();
                    break;
                case 2:
                    pesananService.tampilkanPesananUntuk(username);
                    break;
                case 3:
                    bayar();
                    break;
                case 4:
                    serahBarang();
                    break;
                case 5:
                    barangService.tampilkanBarangTersedia();
                    break;
                case 6:
                    System.out.println("Terima kasih telah menggunakan layanan distribusi.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        } while (pilih != 6);
    }

    private void pesanBarang() {
        System.out.println("\n=== PEMESANAN BARANG DARI DISTRIBUTOR ===");
        System.out.println("Katalog barang tersedia:");
        barangService.tampilkanBarangTersedia();
        
        System.out.print("\nMasukkan ID barang yang ingin dipesan (0 untuk batal): ");
        int idBarang = Integer.parseInt(input.nextLine());
        if (idBarang == 0) {
            System.out.println("❌ Pemesanan dibatalkan.");
            return;
        }
        
        Barang b = barangService.cariBarang(idBarang);
        if (b == null) {
            System.out.println("❌ Barang tidak ditemukan dalam katalog.");
            return;
        }
        
        System.out.println("\nDetail barang:");
        System.out.println("Nama: " + b.getNama());
        System.out.println("Harga: Rp " + b.getHarga() + "/unit");
        System.out.println("Stok tersedia: " + b.getStokBaru() + " unit");
        
        System.out.print("\nJumlah yang ingin dipesan: ");
        int jumlah = Integer.parseInt(input.nextLine());
        
        if (jumlah > b.getStokBaru()) {
            System.out.println("❌ Jumlah melebihi stok tersedia.");
            return;
        }
        
        double estimasiTotal = b.getHarga() * jumlah;
        System.out.println("\n💰 Estimasi total: Rp " + estimasiTotal);
        System.out.print("Konfirmasi pesanan? (y/n): ");
        String konfirmasi = input.nextLine();
        
        if (konfirmasi.equalsIgnoreCase("y")) {
            Pesanan p = pesananService.buatPesanan(idBarang, jumlah, username);
            if (p != null) {
                System.out.println("✅ Pesanan berhasil dikirim ke distributor!");
                System.out.println("📋 ID Pesanan: " + p.getId());
                System.out.println("⏳ Status: Menunggu pemrosesan distributor...");
            }
        } else {
            System.out.println("❌ Pesanan dibatalkan.");
        }
    }

    private void bayar() {
        System.out.println("\n=== PEMBAYARAN TRANSAKSI ===");
        pesananService.tampilkanPesananUntuk(username);
        
        System.out.print("\nMasukkan ID pesanan yang akan dibayar: ");
        int idPesanan = Integer.parseInt(input.nextLine());
        
        Pesanan p = pesananService.cariPesanan(idPesanan);
        if (p == null) {
            System.out.println("❌ Pesanan tidak ditemukan.");
            return;
        }
        
        if (!p.getPemesan().equals(username)) {
            System.out.println("❌ Anda tidak berhak membayar pesanan ini.");
            return;
        }
        
        if (p.getStatus().equals("Pending")) {
            System.out.println("⏳ Pesanan masih dalam status Pending. Tunggu distributor memproses pesanan.");
            return;
        }
        
        if (p.getStatus().equals("Selesai")) {
            System.out.println("✅ Pesanan ini sudah dibayar sebelumnya.");
            return;
        }
        
        Barang b = barangService.cariBarang(p.getBarangId());
        if (b != null) {
            double totalBayar = b.getHarga() * p.getJumlah();
            System.out.println("\n💰 Total yang harus dibayar: Rp " + totalBayar);
            System.out.print("Konfirmasi pembayaran? (y/n): ");
            String konfirmasi = input.nextLine();
            
            if (konfirmasi.equalsIgnoreCase("y")) {
                boolean success = pesananService.bayarPesanan(idPesanan);
                if (success) {
                    System.out.println("✅ Pembayaran berhasil! Barang akan segera dikirim.");
                }
            } else {
                System.out.println("❌ Pembayaran dibatalkan.");
            }
        }
    }

    private void serahBarang() {
        System.out.println("\n=== PENYERAHAN BARANG BEKAS/PECAH KE DISTRIBUTOR ===");
        System.out.println("Sebagai pelanggan, Anda dapat menyerahkan barang bekas/pecah untuk daur ulang.");
        
        barangService.tampilkanBarang();
        System.out.print("\nMasukkan ID jenis barang yang diserahkan: ");
        int id = Integer.parseInt(input.nextLine());
        
        Barang b = barangService.cariBarang(id);
        if (b == null) {
            System.out.println("❌ Jenis barang tidak ditemukan.");
            return;
        }
        
        System.out.println("\nJenis barang: " + b.getNama() + " (" + b.getJenis() + ")");
        System.out.print("Jumlah barang bekas yang diserahkan: ");
        int bekasQty = Integer.parseInt(input.nextLine());
        System.out.print("Jumlah barang pecah yang diserahkan: ");
        int pecahQty = Integer.parseInt(input.nextLine());
        
        if (bekasQty <= 0 && pecahQty <= 0) {
            System.out.println("❌ Minimal harus menyerahkan 1 item.");
            return;
        }
        
        // Penyerahan ke gudang distributor untuk pengelolaan
        barangService.updateStok(id, 0, bekasQty, pecahQty);
        
        System.out.println("\n✅ Penyerahan barang berhasil!");
        System.out.println("📦 Barang bekas (" + bekasQty + ") dan pecah (" + pecahQty + ") telah diserahkan.");
        System.out.println("♻️  Distributor akan mengelola untuk dikirim ke pabrik daur ulang.");
        System.out.println("💚 Terima kasih atas kontribusi Anda dalam program daur ulang!");
    }
    
    @Override
    public void update(String event, Object data) {
        System.out.println("[Sales] Update: " + event);
        if (data instanceof Barang) {
            Barang b = (Barang) data;
            System.out.println("  Barang ID " + b.getId() + " | Nama: " + b.getNama() + " | StokBaru: " + b.getStokBaru() + " | Harga: " + b.getHarga());
        } else if (data instanceof Pesanan) {
            Pesanan p = (Pesanan) data;
            System.out.println("  Pesanan ID " + p.getId() + " | Status: " + p.getStatus());
        }
    }

}
