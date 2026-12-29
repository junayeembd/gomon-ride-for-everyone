package com.gomon.dao;

import com.gomon.database.DatabaseConnection;
import com.gomon.model.ChatMessage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ChatDAO {
    private final NotificationDAO notificationDAO = new NotificationDAO();

    public List<ChatMessage> getRideMessages(int rideId, int accountId) {
        List<ChatMessage> messages = new ArrayList<>();
        String sql = """
                SELECT m.id, m.sender_account_id, m.receiver_account_id, m.ride_id,
                       m.message, m.message_type, m.is_read, m.sent_at,
                       COALESCE(a.full_name, a.username, 'Account') AS sender_name
                FROM messages m
                JOIN rides r ON r.id = m.ride_id
                JOIN account a ON a.id = m.sender_account_id
                WHERE m.ride_id = ?
                  AND ? IN (r.user_account_id, r.driver_account_id)
                  AND m.sender_account_id IN (r.user_account_id, r.driver_account_id)
                  AND m.receiver_account_id IN (r.user_account_id, r.driver_account_id)
                ORDER BY m.sent_at ASC, m.id ASC
                LIMIT 200
                """;
        try (Connection con = DatabaseConnection.getConnection();
                ) {
            if (con == null) return messages;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, rideId);
            ps.setInt(2, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) messages.add(map(rs));
            }
            }
        } catch (SQLException e) {
            System.err.println("Unable to load ride messages.");
        }
        return messages;
    }

    public boolean sendTextMessage(int rideId, int senderId, String message) {
        if (message == null || message.isBlank() || message.length() > 2000) return false;
        String rideSql = """
                SELECT user_account_id, driver_account_id, ride_status
                FROM rides WHERE id = ? FOR UPDATE
                """;
        String insertSql = """
                INSERT INTO messages
                    (sender_account_id, receiver_account_id, ride_id, message,
                     message_type, is_read, sent_at)
                VALUES (?, ?, ?, ?, 'TEXT', 0, CURRENT_TIMESTAMP)
                """;
        try (Connection con = DatabaseConnection.getConnection()) {
            if (con == null) return false;
            boolean originalAutoCommit = con.getAutoCommit();
            try {
                con.setAutoCommit(false);
                int passengerId;
                int driverId;
                String status;
                try (PreparedStatement ps = con.prepareStatement(rideSql)) {
                    ps.setInt(1, rideId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { con.rollback(); return false; }
                        passengerId = rs.getInt("user_account_id");
                        driverId = rs.getInt("driver_account_id");
                        status = rs.getString("ride_status");
                    }
                }
                if (driverId <= 0 || (senderId != passengerId && senderId != driverId)
                        || !isChatAllowedStatus(status)) {
                    con.rollback();
                    return false;
                }
                int receiverId = senderId == passengerId ? driverId : passengerId;
                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setInt(1, senderId);
                    ps.setInt(2, receiverId);
                    ps.setInt(3, rideId);
                    ps.setString(4, message.trim());
                    if (ps.executeUpdate() != 1) { con.rollback(); return false; }
                }
                notificationDAO.insertNotification(con, receiverId, "MESSAGE",
                        "New ride message", "You have a new message from your ride participant.",
                        "RIDE", rideId);
                con.commit();
                return true;
            } catch (SQLException e) {
                try { con.rollback(); } catch (SQLException ignored) { }
                System.err.println("Unable to send ride message.");
                return false;
            } finally {
                try { con.setAutoCommit(originalAutoCommit); } catch (SQLException ignored) { }
            }
        } catch (SQLException e) {
            System.err.println("Unable to send ride message.");
            return false;
        }
    }

    public boolean markRideMessagesRead(int rideId, int accountId) {
        String sql = """
                UPDATE messages m
                JOIN rides r ON r.id = m.ride_id
                SET m.is_read = 1
                WHERE m.ride_id = ?
                  AND m.receiver_account_id = ?
                  AND ? IN (r.user_account_id, r.driver_account_id)
                  AND m.message_type = 'TEXT'
                """;
        try (Connection con = DatabaseConnection.getConnection();
                ) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, rideId);
            ps.setInt(2, accountId);
            ps.setInt(3, accountId);
            ps.executeUpdate();
            return true;
            }
        } catch (SQLException e) {
            System.err.println("Unable to mark ride messages as read.");
            return false;
        }
    }

    public int getUnreadCount(int accountId) {
        String sql = "SELECT COUNT(*) FROM messages WHERE receiver_account_id = ? AND is_read = 0 AND message_type = 'TEXT'";
        try (Connection con = DatabaseConnection.getConnection();
                ) {
            if (con == null) return 0;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : 0; }
            }
        } catch (SQLException e) {
            System.err.println("Unable to count unread ride messages.");
            return 0;
        }
    }

    private boolean isChatAllowedStatus(String status) {
        return "ACCEPTED".equalsIgnoreCase(status)
                || "DRIVER_ON_WAY".equalsIgnoreCase(status)
                || "STARTED".equalsIgnoreCase(status)
                || "COMPLETED".equalsIgnoreCase(status);
    }

    private ChatMessage map(ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("sent_at");
        LocalDateTime sentAt = timestamp == null ? null : timestamp.toLocalDateTime();
        return new ChatMessage(rs.getInt("id"), rs.getInt("sender_account_id"),
                rs.getInt("receiver_account_id"), rs.getInt("ride_id"),
                rs.getString("message"), rs.getString("message_type"),
                rs.getBoolean("is_read"), sentAt, rs.getString("sender_name"));
    }
}
