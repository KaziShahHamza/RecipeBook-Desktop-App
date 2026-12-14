package recipe.book.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralizes JDBC connection management for the RecipeBook application.
 * Loads defaults from {@code db.properties} on the classpath and allows
 * overriding via environment variables ({@code DB_URL}, {@code DB_SERVER_URL},
 * {@code DB_USER}, {@code DB_PASSWORD}).
 */
public final class DBUtil {

    private static final String PROPERTIES_FILE = "/db.properties";
    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DBUtil.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (IOException e) {
            System.err.println("Warning: Failed to load " + PROPERTIES_FILE + ": " + e.getMessage());
        }
    }

    private DBUtil() {
        // Utility class; prevent instantiation.
    }

    /**
     * Opens a JDBC connection to the configured {@code recipe_book} database.
     *
     * @return an active {@link Connection}
     * @throws SQLException if the connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getDbUrl(), getDbUser(), getDbPassword());
    }

    /**
     * Opens a JDBC connection to the MySQL server without selecting a schema.
     * Used during startup seeding to create the database if it does not exist.
     *
     * @return an active server-level {@link Connection}
     * @throws SQLException if the connection cannot be established
     */
    public static Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(getServerUrl(), getDbUser(), getDbPassword());
    }

    private static String getDbUrl() {
        return resolve("DB_URL", "db.url",
                "jdbc:mysql://localhost:3306/recipe_book?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    private static String getServerUrl() {
        return resolve("DB_SERVER_URL", "db.server.url",
                "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    }

    private static String getDbUser() {
        return resolve("DB_USER", "db.user", "root");
    }

    private static String getDbPassword() {
        return resolve("DB_PASSWORD", "db.password", "");
    }

    /**
     * Resolves a configuration value by checking the environment variable first,
     * then {@code db.properties}, and finally the provided fallback.
     */
    private static String resolve(String envKey, String propKey, String fallback) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isEmpty()) {
            return envVal;
        }
        String propVal = PROPS.getProperty(propKey);
        return (propVal != null) ? propVal.trim() : fallback;
    }
}
