import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        AuthService auth = new AuthService();
        BarangService barangService = BarangService.getInstance();
        PesananService pesananService = new PesananService(barangService);

        Scanner input = new Scanner(System.in);

        System.out.println("=== SISTEM DISTRIBUSI GALON ===");
        System.out.print("Username: ");
        String username = input.nextLine();

        System.out.print("Password: ");
        String password = input.nextLine();

        User user = auth.login(username, password);

        if (user == null) {
            System.out.println("Login gagal! Periksa username/password.");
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

        System.out.println("Terima kasih. Program selesai.");
    }
}
