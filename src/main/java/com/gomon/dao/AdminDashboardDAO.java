package com.gomon.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.gomon.database.DatabaseConnection;

/** Read-only dashboard aggregates based only on verified account and rides columns. */
public class AdminDashboardDAO {

    public DashboardStats getStatistics() {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM account WHERE role='USER') AS total_users,
                    (SELECT COUNT(*) FROM account WHERE role='DRIVER') AS total_drivers,
                    (SELECT COUNT(*) FROM rides
                     WHERE ride_status IN ('REQUESTED','ACCEPTED','DRIVER_ON_WAY','STARTED')) AS active_rides,
                    (SELECT COUNT(*) FROM rides) AS total_rides,
                    (SELECT COALESCE(SUM(
                        CASE WHEN ride_status='COMPLETED'
                             THEN COALESCE(NULLIF(final_fare, 0), estimated_fare, 0)
                             ELSE 0 END), 0) FROM rides) AS earnings
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new DashboardStats(
                        rs.getInt("total_users"),
                        rs.getInt("total_drivers"),
                        rs.getInt("active_rides"),
                        rs.getDouble("earnings"),
                        rs.getInt("total_rides"));
            }
        } catch (Exception e) {
            System.err.println("Unable to load admin dashboard statistics.");
        }
        return DashboardStats.empty();
    }

    public record DashboardStats(int users, int drivers, int activeRides, double earnings, int totalRides) {
        public static DashboardStats empty() {
            return new DashboardStats(0, 0, 0, 0, 0);
        }
    }
}
