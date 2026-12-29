package com.gomon.dao;

import com.gomon.database.DatabaseConnection;
import com.gomon.model.AppNotification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public List<AppNotification> getNotifications(int accountId, int limit) {
        List<AppNotification> notifications = new ArrayList<>();
        if (accountId <= 0) return notifications;
        int safeLimit = Math.max(1, Math.min(limit, 100));
        String sql = """
                SELECT id, account_id, notification_type, title, message,
                       reference_type, reference_id, is_read, created_at
                FROM notifications
                WHERE account_id = ?
                ORDER BY created_at DESC, id DESC
                LIMIT ?
                """;
        try (Connection con = DatabaseConnection.getConnection();
                ) {
            if (con == null) return notifications;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setInt(2, safeLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) notifications.add(map(rs));
            }
            }
        } catch (SQLException e) {
            System.err.println("Unable to load notifications.");
        }
        return notifications;
    }

    public int getUnreadCount(int accountId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE account_id = ? AND is_read = 0";
        try (Connection con = DatabaseConnection.getConnection();
                ) {
            if (con == null) return 0;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
            }
        } catch (SQLException e) {
            System.err.println("Unable to count notifications.");
            return 0;
        }
    }

    public boolean markAsRead(int notificationId, int accountId) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE id = ? AND account_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
                ) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notificationId);
            ps.setInt(2, accountId);
            return ps.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            System.err.println("Unable to mark notification as read.");
            return false;
        }
    }

    public boolean markAllAsRead(int accountId) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE account_id = ? AND is_read = 0";
        try (Connection con = DatabaseConnection.getConnection();
                ) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.executeUpdate();
            return true;
            }
        } catch (SQLException e) {
            System.err.println("Unable to mark notifications as read.");
            return false;
        }
    }

    public void insertNotification(Connection con, int accountId, String type,
            String title, String message, String referenceType, Integer referenceId)
            throws SQLException {
        String sql = """
                INSERT INTO notifications
                    (account_id, notification_type, title, message,
                     reference_type, reference_id, is_read, created_at)
                VALUES (?, ?, ?, ?, ?, ?, 0, CURRENT_TIMESTAMP)
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, accountId);
            ps.setString(2, type);
            ps.setString(3, title);
            ps.setString(4, message);
            ps.setString(5, referenceType);
            if (referenceId == null) ps.setNull(6, java.sql.Types.INTEGER);
            else ps.setInt(6, referenceId);
            ps.executeUpdate();
        }
    }

    private AppNotification map(ResultSet rs) throws SQLException {
        Timestamp timestamp = rs.getTimestamp("created_at");
        LocalDateTime createdAt = timestamp == null ? null : timestamp.toLocalDateTime();
        int reference = rs.getInt("reference_id");
        Integer referenceId = rs.wasNull() ? null : reference;
        return new AppNotification(rs.getInt("id"), rs.getInt("account_id"),
                rs.getString("notification_type"), rs.getString("title"),
                rs.getString("message"), rs.getString("reference_type"),
                referenceId, rs.getBoolean("is_read"), createdAt);
    }
}
