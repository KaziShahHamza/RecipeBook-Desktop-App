package recipe.book.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import recipe.book.HashUtil;
import recipe.book.config.DBUtil;

/**
 * Data access object for user authentication and registration queries.
 */
public class UserDAO {

    /**
     * Authenticates a user by username and plaintext password.
     *
     * @param username the username to look up
     * @param password the plaintext password to verify against the stored hash
     * @return the user's ID if credentials are valid, or {@link Optional#empty()}
     * @throws SQLException if a database error occurs
     */
    public Optional<Integer> authenticate(String username, String password) throws SQLException {
        String sql = "SELECT id, password_hash FROM users WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (HashUtil.checkPassword(password, storedHash)) {
                        return Optional.of(rs.getInt("id"));
                    }
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Checks whether a user with the given username or email already exists.
     *
     * @param username the username to check
     * @param email    the email address to check
     * @return {@code true} if a matching user exists
     * @throws SQLException if a database error occurs
     */
    public boolean existsByUsernameOrEmail(String username, String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ? OR email = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Inserts a new user record and returns its generated ID.
     *
     * @param username     the unique username
     * @param email        the unique email address
     * @param passwordHash the pre-hashed password
     * @return the generated user ID, or {@code -1} if insertion failed
     * @throws SQLException if a database error occurs
     */
    public int createUser(String username, String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (username, email, password_hash) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setString(3, passwordHash);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        }
        return -1;
    }
}
