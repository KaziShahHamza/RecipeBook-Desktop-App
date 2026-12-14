package recipe.book.dao;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import recipe.book.config.DBUtil;

/**
 * Ensures the {@code recipe_book} schema exists on application startup and
 * seeds demo users and recipes when the database is empty.
 */
public final class DatabaseSeeder {

    private static final String SCHEMA_RESOURCE = "/db/schema.sql";
    private static final String SEED_RESOURCE = "/db/seed.sql";

    private DatabaseSeeder() {
        // Utility class; prevent instantiation.
    }

    /**
     * Runs {@code schema.sql} against the MySQL server and, if the {@code users}
     * table has no rows, runs {@code seed.sql} to populate demo data.
     */
    public static void initialize() {
        try (Connection serverConn = DBUtil.getServerConnection()) {
            executeSqlScript(serverConn, SCHEMA_RESOURCE);
        } catch (SQLException | IOException e) {
            System.err.println("Database schema initialization failed: " + e.getMessage());
            return;
        }

        try (Connection dbConn = DBUtil.getConnection()) {
            if (isUsersTableEmpty(dbConn)) {
                executeSqlScript(dbConn, SEED_RESOURCE);
                System.out.println("Demo data seeded into recipe_book.");
            }
        } catch (SQLException | IOException e) {
            System.err.println("Database demo seeding failed: " + e.getMessage());
        }
    }

    private static boolean isUsersTableEmpty(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    /**
     * Reads a classpath SQL script, strips single-line comments, and executes
     * each semicolon-delimited statement sequentially.
     */
    private static void executeSqlScript(Connection conn, String resourcePath)
            throws IOException, SQLException {
        try (InputStream in = DatabaseSeeder.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("SQL resource not found: " + resourcePath);
            }
            StringBuilder sqlBuffer = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8));
                 Statement stmt = conn.createStatement()) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                        continue;
                    }
                    sqlBuffer.append(line).append('\n');
                    if (trimmed.endsWith(";")) {
                        String sql = sqlBuffer.toString().trim();
                        sql = sql.substring(0, sql.length() - 1);
                        if (!sql.isEmpty()) {
                            stmt.execute(sql);
                        }
                        sqlBuffer.setLength(0);
                    }
                }
            }
        }
    }
}
