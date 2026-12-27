package com.gomon.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.gomon.database.DatabaseConnection;

public class DriverDashboardDAO {

    // =========================================================
    // TODAY'S COMPLETED RIDES
    // =========================================================

    public int getTodayCompletedRides(int driverId) {

        String sql = "SELECT COUNT(*) " +
                "FROM rides " +
                "WHERE driver_account_id = ? " +
                "AND ride_status = 'COMPLETED' " +
                "AND completed_at IS NOT NULL " +
                "AND DATE(completed_at) = CURDATE()";

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, driverId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // =========================================================
    // TODAY'S EARNINGS
    // =========================================================

    public double getTodayEarnings(int driverId) {

        String sql = "SELECT COALESCE(SUM(final_fare), 0) " +
                "FROM rides " +
                "WHERE driver_account_id = ? " +
                "AND ride_status = 'COMPLETED' " +
                "AND completed_at IS NOT NULL " +
                "AND DATE(completed_at) = CURDATE()";

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, driverId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    // =========================================================
    // DRIVER RATING
    // =========================================================

    public double getDriverRating(int driverId) {

        String sql = "SELECT COALESCE(AVG(rating), 0) " +
                "FROM ride_reviews " +
                "WHERE reviewed_account_id = ?";

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, driverId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    // =========================================================
    // REVIEW COUNT
    // =========================================================

    public int getReviewCount(int driverId) {

        String sql = "SELECT COUNT(*) " +
                "FROM ride_reviews " +
                "WHERE reviewed_account_id = ?";

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, driverId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // =========================================================
    // ALL PENDING RIDE REQUESTS
    // =========================================================

    public int getPendingRideRequests() {

        String sql = "SELECT COUNT(*) " +
                "FROM rides " +
                "WHERE ride_status = 'REQUESTED' " +
                "AND driver_account_id IS NULL";

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int getPendingRideRequests(int driverId) {

        String sql = "SELECT COUNT(*) " +
                "FROM rides r " +
                "JOIN account a ON a.id = ? " +
                "JOIN driver_info di ON di.account_id = a.id " +
                "WHERE a.role = 'DRIVER' " +
                "AND a.status = 'ACTIVE' " +
                "AND r.ride_status = 'REQUESTED' " +
                "AND r.driver_account_id IS NULL " +
                "AND UPPER(r.vehicle_type) = UPPER(di.vehicle_type)";

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            System.err.println("Unable to count matching ride requests.");
        }
        return 0;
    }

    // =========================================================
    // CHECK DRIVER
    // =========================================================

    public boolean isDriver(int accountId) {

        String sql = "SELECT COUNT(*) " +
                "FROM account " +
                "WHERE id = ? " +
                "AND role = 'DRIVER' " +
                "AND status = 'ACTIVE'";

        try (
                Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
