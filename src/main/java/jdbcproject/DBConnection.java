package jdbcproject;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class for managing MySQL JDBC connections and initializing the hotel_db schema.
 */
public class DBConnection {

    private static final String HOST = getConfig("HOTEL_DB_HOST", "localhost");
    private static final String PORT = getConfig("HOTEL_DB_PORT", "3306");
    private static final String DB_NAME = "hotel_db";
    private static final String PARAMS = "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";

    private static final String BASE_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + PARAMS;
    private static final String DB_URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME + PARAMS;

    // Update USER and PASSWORD below (or set HOTEL_DB_USER / HOTEL_DB_PASSWORD env vars) to match your MySQL setup.
    private static final String USER = getConfig("HOTEL_DB_USER", "root");
    private static final String PASSWORD = getConfig("HOTEL_DB_PASSWORD", "root");

    private DBConnection() {
    }

    private static String getConfig(String envKey, String defaultValue) {
        String value = System.getenv(envKey);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : defaultValue;
    }

    /**
     * Ensures the hotel_db database and bookings table exist before performing CRUD operations.
     *
     * @throws SQLException if a database access error occurs
     */
    public static void initializeDatabase() throws SQLException {
        String createDbSql = "CREATE DATABASE IF NOT EXISTS " + DB_NAME;
        String createTableSql = "CREATE TABLE IF NOT EXISTS bookings ("
                + "booking_id INT PRIMARY KEY AUTO_INCREMENT, "
                + "customer_name VARCHAR(50) NOT NULL, "
                + "room_number INT NOT NULL, "
                + "room_type VARCHAR(30) NOT NULL, "
                + "number_of_days INT NOT NULL, "
                + "total_amount DOUBLE NOT NULL"
                + ")";

        try (Connection conn = DriverManager.getConnection(BASE_URL, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(createDbSql);
            stmt.execute("USE " + DB_NAME);
            stmt.executeUpdate(createTableSql);
        }
    }

    /**
     * Opens and returns a JDBC Connection to the hotel_db database.
     *
     * @return active Connection to hotel_db
     * @throws SQLException if a connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, USER, PASSWORD);
    }
}
