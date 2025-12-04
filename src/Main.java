import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        AuthService auth = new AuthService();
        BarangService barangService = BarangService.getInstance();
        PesananService pesananService = new PesananService(barangService);

        Scanner input = new Scanner(System.in);
        int pilihAwal;

        do {
            System.out.println("\n=== SISTEM DISTRIBUSI GALON ===");
            System.out.println("1. Login");
            System.out.println("2. Register (Toko / Sales)");
            System.out.println("3. Keluar");
            System.out.print("Pilih: ");
            pilihAwal = Integer.parseInt(input.nextLine());

            switch (pilihAwal) {
                case 1:
                    loginProses(auth, barangService, pesananService, input);
                    break;
                case 2:
                    registerProses(auth, input);
                    break;
                case 3:
                    System.out.println("Terima kasih. Program selesai.");
                    break;
                default:
                    System.out.println("Pilihan tidak valid.");
            }

        } while (pilihAwal != 3);
    }

    // ✅ PROSES LOGIN
    private static void loginProses(AuthService auth,
                                    BarangService barangService,
                                    PesananService pesananService,
                                    Scanner input) {

        System.out.print("Username: ");
        String username = input.nextLine();

        System.out.print("Password: ");
        String password = input.nextLine();

        User user = auth.login(username, password);

        if (user == null) {
            System.out.println("Login gagal! Username atau password salah.");
            return;
        }

        System.out.println("Login berhasil sebagai: " + user.getRole());

        switch (user.getRole()) {
            case "distributor":{
                MenuDistributor md = new MenuDistributor(barangService, pesananService);
                barangService.registerObserver(md);
                pesananService.registerObserver(md);
                md.show();
                break;
            }
            case "toko":{
                MenuToko mt = new MenuToko(user.getUsername(), barangService, pesananService);
                barangService.registerObserver(mt);
                pesananService.registerObserver(mt);
                mt.show();
                break;
            }
            case "sales":{
                MenuSales ms = new MenuSales(user.getUsername(), barangService, pesananService);
                barangService.registerObserver(ms);
                pesananService.registerObserver(ms);
                ms.show();
                break;
            }
            default:
                System.out.println("Role tidak dikenal.");
        }
    }

    // ✅ PROSES REGISTER
    private static void registerProses(AuthService auth, Scanner input) {

        System.out.println("\n=== REGISTRASI AKUN BARU ===");
        System.out.print("Username baru: ");
        String username = input.nextLine();

        System.out.print("Password: ");
        String password = input.nextLine();

        System.out.print("Role (toko/sales): ");
        String role = input.nextLine();

        auth.register(username, password, role);
    }
}
