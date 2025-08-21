package dao;

import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    /**
     * Authenticates a user by username and password.
     * Returns a User object if successful, null otherwise.
     */
    public static User login(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            // Trim input to prevent accidental spaces
            String trimmedUsername = username.trim();
            String trimmedPassword = password.trim();

            System.out.println("[LOGIN] Attempting login for: " + trimmedUsername);

            stmt.setString(1, trimmedUsername);
            stmt.setString(2, trimmedPassword);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String foundUsername = rs.getString("username");
                String role = rs.getString("role");

                System.out.println("[LOGIN] Success for user: " + foundUsername + " (Role: " + role + ")");

                return new User(
                        foundUsername,
                        rs.getString("password"),
                        role
                );
            } else {
                System.out.println("[LOGIN] Failed: Invalid credentials.");
            }

        } catch (Exception e) {
            System.err.println("[LOGIN] Database error:");
            e.printStackTrace();
        }

        return null; // Login failed
    }
}
