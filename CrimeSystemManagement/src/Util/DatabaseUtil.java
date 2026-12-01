package Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection settings come from environment variables, never from source code:
 *
 *   CRS_DB_URL       (optional, default jdbc:mysql://localhost:3306/crime_system)
 *   CRS_DB_USER      (required) — use a dedicated application account, not root
 *   CRS_DB_PASSWORD  (required)
 *
 * See README.md and schema.sql for setup.
 */
public class DatabaseUtil {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/crime_system";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC driver not found on the classpath: " + e.getMessage());
        }
    }

    private static String requireEnv(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isEmpty()) {
            throw new SQLException("Environment variable " + name + " is not set. See README.md.");
        }
        return value;
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("CRS_DB_URL", DEFAULT_URL);
        return DriverManager.getConnection(url, requireEnv("CRS_DB_USER"), requireEnv("CRS_DB_PASSWORD"));
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
}
