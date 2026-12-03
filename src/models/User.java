package models;

/** Base class for every account (admin, seller or bidder). */
public class User {

    public enum Role { ADMIN, SELLER, BIDDER }

    private int userId;
    private String username;
    private String password;
    private String email;
    private Role role;

    public User(int userId, String username, String password, String email, Role role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
    }

    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
}
