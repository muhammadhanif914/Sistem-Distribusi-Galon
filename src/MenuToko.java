import java.util.Scanner;

public class MenuToko implements Observer {
    private BarangService barangService;
    private PesananService pesananService;
    private String username;
    private Scanner input = new Scanner(System.in);

    public MenuToko(String username, BarangService barangService, PesananService pesananService) {
        this.username = username;
        this.barangService = barangService;
        this.pesananService = pesananService;
    }

    public void show() {
        int pilih;
        do {
            System.out.println("\n=== MENU TOKO ===");
            System.out.println("1. Buat Pemesanan Barang");
            System.out.println("2. Cek Status Pesanan");
            System.out.println("3. Pembayaran (cetak nota)");
            System.out.println("4. Serahkan Barang Bekas / Pecah");
            System.out.println("5. Lihat Daftar Barang");
            System.out.println("6. Keluar");
            System.out.print("Pilih: ");
            pilih = Integer.parseInt(input.nextLine());

            switch (pilih) {
                case 1:
                    buatPemesanan();
                    break;
                case 2:
                    pesananService.tampilkanPesanan();
                    break;
                case 3:
                    pembayaran();
                    break;
                case 4:
                    serahkanBekas();
                    break;
                case 5:
                    barangService.tampilkanBarang();
                    break;
                case 6:
                    System.out.println("Keluar Toko...");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        } while (pilih != 6);
    }

    private void buatPemesanan() {
        System.out.print("Masukkan ID barang: ");
        int idBarang = Integer.parseInt(input.nextLine());
        System.out.print("Jumlah: ");
        int jumlah = Integer.parseInt(input.nextLine());
        pesananService.buatPesanan(idBarang, jumlah, username);
    }

    private void pembayaran() {
        System.out.print("Masukkan ID pesanan untuk dibayar: ");
        int idPesanan = Integer.parseInt(input.nextLine());
        pesananService.bayarPesanan(idPesanan);
    }

    private void serahkanBekas() {
        System.out.print("Masukkan ID barang (jenis bekas) yang diserahkan: ");
        int id = Integer.parseInt(input.nextLine());
        System.out.print("Jumlah yang diserahkan: ");
        int jumlah = Integer.parseInt(input.nextLine());
        // Menambah stok bekas
        barangService.updateStok(id, 0, jumlah, 0);
        System.out.println("Terima kasih. Barang bekas telah dicatat.");
    }
    
    @Override
    public void update(String event, Object data) {
        System.out.println("[Toko] Update: " + event);
        if (data instanceof Barang) {
            Barang b = (Barang) data;
            System.out.println("  Barang ID " + b.getId() + " | Nama: " + b.getNama() + " | StokBaru: " + b.getStokBaru());
        } else if (data instanceof Pesanan) {
            Pesanan p = (Pesanan) data;
            System.out.println("  Pesanan ID " + p.getId() + " | Status: " + p.getStatus());
        }
    }

}
