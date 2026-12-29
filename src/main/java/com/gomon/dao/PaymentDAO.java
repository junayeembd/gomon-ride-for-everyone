package com.gomon.dao;

import com.gomon.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Read-only payment access. Payment status is never changed by this DAO. */
public class PaymentDAO {

    public PaymentData findPayments(String search, String status, String method,
            LocalDate from, LocalDate to) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT p.id,
                       p.ride_id,
                       p.user_account_id,
                       u.full_name AS passenger_name,
                       u.username AS passenger_username,
                       p.amount,
                       p.payment_method,
                       p.payment_status,
                       p.transaction_id,
                       p.paid_at,
                       p.created_at
                FROM payments p
                LEFT JOIN rides r ON r.id = p.ride_id
                LEFT JOIN account u ON u.id = p.user_account_id
                WHERE 1=1
                """);
        List<Object> parameters = new ArrayList<>();
        String normalizedSearch = search == null ? "" : search.trim();
        if (!normalizedSearch.isEmpty()) {
            sql.append(" AND (CAST(p.id AS CHAR) LIKE ? OR CAST(p.ride_id AS CHAR) LIKE ? "
                    + "OR COALESCE(p.transaction_id,'') LIKE ? "
                    + "OR COALESCE(u.full_name,'') LIKE ? OR COALESCE(u.username,'') LIKE ?) ");
            String value = "%" + normalizedSearch + "%";
            for (int i = 0; i < 5; i++) {
                parameters.add(value);
            }
        }
        if (status != null && !status.isBlank() && !"All Statuses".equals(status)) {
            sql.append(" AND p.payment_status=? ");
            parameters.add(status);
        }
        if (method != null && !method.isBlank() && !"All Methods".equals(method)) {
            sql.append(" AND p.payment_method=? ");
            parameters.add(method);
        }
        if (from != null) {
            sql.append(" AND DATE(COALESCE(p.paid_at,p.created_at)) >= ? ");
            parameters.add(Date.valueOf(from));
        }
        if (to != null) {
            sql.append(" AND DATE(COALESCE(p.paid_at,p.created_at)) <= ? ");
            parameters.add(Date.valueOf(to));
        }
        sql.append(" ORDER BY COALESCE(p.paid_at,p.created_at) DESC, p.id DESC");

        List<PaymentRecord> records = new ArrayList<>();
        Connection connection = DatabaseConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }
        try (Connection con = connection;
                PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                ps.setObject(i + 1, parameters.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRecord(rs));
                }
            }
        }
        return new PaymentData(records, getStatistics());
    }

    public PaymentStatistics getStatistics() throws SQLException {
        String sql = """
                SELECT
                    COALESCE(SUM(CASE WHEN payment_status='PAID' THEN amount ELSE 0 END),0)
                        AS paid_earnings,
                    COALESCE(SUM(CASE WHEN payment_status='PAID'
                        AND DATE(COALESCE(paid_at,created_at))=CURRENT_DATE
                        THEN amount ELSE 0 END),0) AS today_earnings,
                    COALESCE(SUM(CASE WHEN payment_status='PAID' THEN 1 ELSE 0 END),0)
                        AS paid_count,
                    COALESCE(SUM(CASE WHEN payment_status='PENDING' THEN 1 ELSE 0 END),0)
                        AS pending_count
                FROM payments
                """;
        Connection connection = DatabaseConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }
        try (Connection con = connection;
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new PaymentStatistics(
                        rs.getDouble("paid_earnings"),
                        rs.getDouble("today_earnings"),
                        rs.getInt("paid_count"),
                        rs.getInt("pending_count"));
            }
        }
        return PaymentStatistics.empty();
    }

    private PaymentRecord mapRecord(ResultSet rs) throws SQLException {
        Timestamp effectiveDate = rs.getTimestamp("paid_at");
        if (effectiveDate == null) {
            effectiveDate = rs.getTimestamp("created_at");
        }
        return new PaymentRecord(
                rs.getInt("id"),
                rs.getInt("ride_id"),
                rs.getString("passenger_name"),
                rs.getString("passenger_username"),
                rs.getDouble("amount"),
                rs.getString("payment_method"),
                rs.getString("payment_status"),
                rs.getString("transaction_id"),
                effectiveDate);
    }

    public record PaymentData(List<PaymentRecord> records, PaymentStatistics statistics) {
    }

    public record PaymentRecord(int id, int rideId, String passengerName,
            String passengerUsername, double amount, String paymentMethod,
            String paymentStatus, String transactionId, Timestamp date) {
    }

    public record PaymentStatistics(double paidEarnings, double todayEarnings,
            int paidCount, int pendingCount) {
        public static PaymentStatistics empty() {
            return new PaymentStatistics(0, 0, 0, 0);
        }
    }
}
