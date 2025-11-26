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
            System.out.println("\n=== MENU DISTRIBUTOR ===");
            System.out.println("1. Tambah Barang (dari pabrik)");
            System.out.println("2. Lihat Stok Barang");
            System.out.println("3. Proses Pesanan");
            System.out.println("4. Kirim Barang Bekas/Pecah ke Pabrik");
            System.out.println("5. Lihat Pesanan");
            System.out.println("6. Keluar");
            System.out.print("Pilih: ");
            pilih = Integer.parseInt(input.nextLine());

            switch (pilih) {
                case 1:
                    tambahBarang();
                    break;
                case 2:
                    barangService.tampilkanBarang();
                    break;
                case 3:
                    prosesPesanan();
                    break;
                case 4:
                    kirimBekasKePabrik();
                    break;
                case 5:
                    pesananService.tampilkanPesanan();
                    break;
                case 6:
                    System.out.println("Keluar Distributor...");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }
        } while (pilih != 6);
    }

    private void tambahBarang() {
        System.out.print("Nama barang: ");
        String nama = input.nextLine();
        System.out.print("Jenis: ");
        String jenis = input.nextLine();
        System.out.print("Jumlah stok baru: ");
        int jumlah = Integer.parseInt(input.nextLine());
        barangService.tambahBarang(nama, jenis, jumlah);
    }

    private void prosesPesanan() {
        System.out.print("Masukkan ID pesanan yang akan diproses: ");
        int id = Integer.parseInt(input.nextLine());
        pesananService.prosesPesanan(id);
    }

    private void kirimBekasKePabrik() {
        System.out.print("Masukkan ID barang (bekas) yang dikirim ke pabrik: ");
        int id = Integer.parseInt(input.nextLine());
        System.out.print("Jumlah yang dikirim: ");
        int jumlah = Integer.parseInt(input.nextLine());
        boolean ok = barangService.kurangiStokBekas(id, jumlah);
        if (ok) {
            System.out.println("Barang bekas dikirim ke pabrik.");
        } else {
            System.out.println("Stok bekas tidak cukup atau barang tidak ditemukan.");
        }
    }
    @Override
    public void update(String event, Object data) {
        System.out.println("[Distributor] Update: " + event);
        if (data instanceof Barang) {
            Barang b = (Barang) data;
            System.out.println("  Barang ID " + b.getId() + " | Nama: " + b.getNama() + " | StokBaru: " + b.getStokBaru());
        } else if (data instanceof Pesanan) {
            Pesanan p = (Pesanan) data;
            System.out.println("  Pesanan ID " + p.getId() + " | Status: " + p.getStatus());
        }
    }
}
