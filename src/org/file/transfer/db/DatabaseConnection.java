package org.file.transfer.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    // Sửa 3 dòng này cho khớp với thông tin bạn nhập lúc mở HeidiSQL
    private static final String URL = "jdbc:mysql://localhost:3306/network_code";
    private static final String USERNAME = "root"; // Thường mặc định là root
    private static final String PASSWORD = "";     // Nếu lúc vào HeidiSQL không cần pass thì để trống ""

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Code tạo bảng như cũ của bạn...
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(255) NOT NULL" +
                    ")";
            stmt.execute(createUsersTable);

            String createHistoryTable = "CREATE TABLE IF NOT EXISTS transfer_history (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "file_name VARCHAR(255) NOT NULL, " +
                    "sender_username VARCHAR(50) NOT NULL, " +
                    "receiver_username VARCHAR(50) NOT NULL, " +
                    "status VARCHAR(50) NOT NULL, " +
                    "transfer_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            stmt.execute(createHistoryTable);

            System.out.println("Database tables initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Error initializing database tables: " + e.getMessage());
        }
    }
}