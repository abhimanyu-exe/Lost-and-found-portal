package servlet;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class AccountStore {

    private static final int ITERATIONS = 120000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private AccountStore() { }

    public static boolean create(String email, String username, String password) throws SQLException {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String encodedSalt = Base64.getEncoder().encodeToString(salt);
        String encodedHash = Base64.getEncoder().encodeToString(hash(password.toCharArray(), salt));

        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO users (username, email, password_salt, password_hash) VALUES (?, ?, ?, ?)")) {
            statement.setString(1, username.trim());
            statement.setString(2, email.trim().toLowerCase());
            statement.setString(3, encodedSalt);
            statement.setString(4, encodedHash);
            statement.executeUpdate();
            return true;
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) return false;
            throw e;
        }
    }

    public static String authenticate(String email, String password) throws SQLException {
        String sql = "SELECT username, password_salt, password_hash FROM users WHERE email = ?";
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.trim().toLowerCase());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                byte[] salt = Base64.getDecoder().decode(result.getString("password_salt"));
                byte[] expected = Base64.getDecoder().decode(result.getString("password_hash"));
                byte[] actual = hash(password.toCharArray(), salt);
                return MessageDigest.isEqual(expected, actual) ? result.getString("username") : null;
            }
        }
    }

    public static String getRole(String email) throws SQLException {
        try (Connection connection = Database.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT account_role FROM users WHERE email = ?")) {
            statement.setString(1, email.trim().toLowerCase());
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("account_role") : "USER";
            }
        }
    }

    static void provisionAdmin(Connection connection, String email, String password) throws SQLException {
        String normalizedEmail = email.trim().toLowerCase();
        try (PreparedStatement find = connection.prepareStatement(
                "SELECT id FROM users WHERE email = ?")) {
            find.setString(1, normalizedEmail);
            try (ResultSet result = find.executeQuery()) {
                if (result.next()) {
                    try (PreparedStatement promote = connection.prepareStatement(
                            "UPDATE users SET account_role = 'ADMIN' WHERE email = ?")) {
                        promote.setString(1, normalizedEmail);
                        promote.executeUpdate();
                    }
                    return;
                }
            }
        }

        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String saltText = Base64.getEncoder().encodeToString(salt);
        String hashText = Base64.getEncoder().encodeToString(hash(password.toCharArray(), salt));
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO users (username, email, password_salt, password_hash, account_role) "
                        + "VALUES ('Admin', ?, ?, ?, 'ADMIN')")) {
            insert.setString(1, normalizedEmail);
            insert.setString(2, saltText);
            insert.setString(3, hashText);
            insert.executeUpdate();
        }
    }

    private static byte[] hash(char[] password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Could not process password", e);
        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(password, '\0');
        }
    }
}
