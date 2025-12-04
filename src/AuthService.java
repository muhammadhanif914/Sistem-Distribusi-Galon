import java.io.*;
import java.util.ArrayList;

public class AuthService {

    private ArrayList<User> users = new ArrayList<>();
    private final String FILE_NAME = "users.txt";

    public AuthService() {
        loadFromFile();
    }

    // ✅ LOAD DATA DARI FILE
    private void loadFromFile() {
        users.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length == 3) {
                    users.add(new User(
                            data[0].trim(),
                            data[1].trim(),
                            data[2].trim()
                    ));
                }
            }
        } catch (IOException e) {
            System.out.println("File users.txt belum ada, akan dibuat otomatis.");
        }
    }

    // ✅ SIMPAN DATA KE FILE
    private void saveToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (User user : users) {
                bw.write(user.getUsername() + "," +
                         user.getPassword() + "," +
                         user.getRole());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data user.");
        }
    }

    // ✅ LOGIN
    public User login(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username) &&
                user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }

    // ✅ REGISTER (Toko & Sales)
    public boolean register(String username, String password, String role) {

        if (!role.equalsIgnoreCase("toko") &&
            !role.equalsIgnoreCase("sales")) {
            System.out.println("Role hanya boleh: toko atau sales!");
            return false;
        }

        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                System.out.println("Username sudah digunakan!");
                return false;
            }
        }

        users.add(new User(username, password, role.toLowerCase()));
        saveToFile();

        System.out.println("Registrasi berhasil dan disimpan ke file!");
        return true;
    }
}
