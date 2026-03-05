package org.file.transfer.db;

import org.file.transfer.model.TransferHistory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HistoryRepository {

    public boolean saveTransferHistory(TransferHistory history) {
        String query = "INSERT INTO transfer_history (file_name, sender_username, receiver_username, status, transfer_time) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, history.getFileName());
            pstmt.setString(2, history.getSenderUsername());
            pstmt.setString(3, history.getReceiverUsername());
            pstmt.setString(4, history.getStatus());
            pstmt.setObject(5, history.getTransferTime() != null ? history.getTransferTime() : LocalDateTime.now());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error saving transfer history: " + e.getMessage());
            return false;
        }
    }

    public List<TransferHistory> getTransferHistoryForUser(String username) {
        List<TransferHistory> historyList = new ArrayList<>();
        // Get history where the user is either the sender or the receiver, ordered by
        // most recent
        String query = "SELECT * FROM transfer_history WHERE sender_username = ? OR receiver_username = ? ORDER BY transfer_time DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, username);
            pstmt.setString(2, username);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String fileName = rs.getString("file_name");
                String senderUsername = rs.getString("sender_username");
                String receiverUsername = rs.getString("receiver_username");
                String status = rs.getString("status");
                LocalDateTime transferTime = rs.getTimestamp("transfer_time").toLocalDateTime();

                TransferHistory history = new TransferHistory(id, fileName, senderUsername, receiverUsername, status,
                        transferTime);
                historyList.add(history);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching transfer history: " + e.getMessage());
        }
        return historyList;
    }
}
