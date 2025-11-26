import java.util.ArrayList;
public class AuthService {
    private ArrayList<User> users = new ArrayList<>();

    public AuthService() {
        users.add(new User("distributor", "1234", "distributor"));
        users.add(new User("toko", "1234", "toko"));
        users.add(new User("sales", "1234", "sales"));
    }

    public User login(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equals(username) &&
                user.getPassword().equals(password)) {
                return user;
            }
        }
        return null;
    }
}
