package com.gomon.dao;

import com.gomon.database.DatabaseConnection;
import com.gomon.model.RideSummary;
import com.gomon.model.UserDashboardStats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RideDAO {

    // =========================================================
    // DASHBOARD STATISTICS
    // =========================================================

    public UserDashboardStats getDashboardStats(int userId) {

        String rideSql = """
                SELECT
                    COUNT(*) AS total_rides,

                    COALESCE(
                        SUM(
                            CASE
                                WHEN ride_status = 'COMPLETED'
                                THEN 1
                                ELSE 0
                            END
                        ), 0
                    ) AS completed_rides,

                    COALESCE(
                        SUM(
                            CASE
                                WHEN ride_status = 'CANCELLED'
                                THEN 1
                                ELSE 0
                            END
                        ), 0
                    ) AS cancelled_rides,

                    COALESCE(
                        SUM(
                            CASE
                                WHEN ride_status = 'COMPLETED'
                                THEN COALESCE(
                                    final_fare,
                                    estimated_fare,
                                    0
                                )
                                ELSE 0
                            END
                        ), 0
                    ) AS total_spent

                FROM rides
                WHERE user_account_id = ?
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return new UserDashboardStats(0, 0, 0, 0, 0);
            }

            int total = 0;
            int completed = 0;
            int cancelled = 0;
            int unread = 0;
            double spent = 0;

            try (PreparedStatement ps = con.prepareStatement(rideSql)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        total = rs.getInt("total_rides");

                        completed = rs.getInt("completed_rides");

                        cancelled = rs.getInt("cancelled_rides");

                        spent = rs.getDouble("total_spent");
                    }
                }
            }

            return new UserDashboardStats(
                    total,
                    completed,
                    cancelled,
                    spent,
                    unread);

        } catch (Exception e) {

            e.printStackTrace();

            return new UserDashboardStats(
                    0,
                    0,
                    0,
                    0,
                    0);
        }
    }

    // =========================================================
    // RECENT RIDES
    // =========================================================

    public List<RideSummary> getRecentRides(
            int userId,
            int limit) {

        List<RideSummary> rides = new ArrayList<>();

        String sql = """
                SELECT
                    id,
                    pickup_location,
                    drop_location,
                    vehicle_type,

                    COALESCE(
                        NULLIF(final_fare, 0),
                        estimated_fare,
                        0
                    ) AS fare,

                    ride_status,
                    requested_at

                FROM rides

                WHERE user_account_id = ?

                ORDER BY
                    requested_at DESC,
                    id DESC

                LIMIT ?
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return rides;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, userId);

                ps.setInt(
                        2,
                        Math.max(
                                1,
                                Math.min(limit, 20)));

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        rides.add(
                                mapRideSummary(rs));
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return rides;
    }

    // =========================================================
    // CREATE RIDE
    // =========================================================

    public int createRide(
            int userId,
            String pickupLocation,
            String destination,
            String vehicleType,
            double estimatedFare) {

        String sql = """
                INSERT INTO rides (
                    user_account_id,
                    pickup_location,
                    drop_location,
                    vehicle_type,
                    estimated_fare,
                    ride_status
                )

                VALUES (
                    ?,
                    ?,
                    ?,
                    ?,
                    ?,
                    'REQUESTED'
                )
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return -1;
            }

            try (PreparedStatement ps = con.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(
                        1,
                        userId);

                ps.setString(
                        2,
                        pickupLocation);

                ps.setString(
                        3,
                        destination);

                ps.setString(
                        4,
                        vehicleType);

                ps.setDouble(
                        5,
                        estimatedFare);

                int affectedRows = ps.executeUpdate();

                if (affectedRows == 0) {
                    return -1;
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return -1;
    }

    /**
     * Creates a ride only when the passenger has no active ride.
     * The account-row lock makes the duplicate check and insert atomic for
     * concurrent submissions from the same passenger.
     *
     * @return generated ride id, -2 when an active ride exists, or -1 on error
     */
    public int createRideIfNoActiveRide(
            int userId,
            String pickupLocation,
            String destination,
            String vehicleType,
            double estimatedFare) {

        String accountLockSql = """
                SELECT id
                FROM account
                WHERE id = ?
                FOR UPDATE
                """;

        String activeRideSql = """
                SELECT id
                FROM rides
                WHERE user_account_id = ?
                  AND ride_status IN (
                      'REQUESTED',
                      'ACCEPTED',
                      'DRIVER_ON_WAY',
                      'STARTED'
                  )
                LIMIT 1
                """;

        String insertSql = """
                INSERT INTO rides (
                    user_account_id,
                    pickup_location,
                    drop_location,
                    vehicle_type,
                    estimated_fare,
                    ride_status
                )
                VALUES (?, ?, ?, ?, ?, 'REQUESTED')
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return -1;
            }

            boolean originalAutoCommit = con.getAutoCommit();

            try {
                con.setAutoCommit(false);

                try (PreparedStatement ps = con.prepareStatement(accountLockSql)) {
                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return -1;
                        }
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(activeRideSql)) {
                    ps.setInt(1, userId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            return -2;
                        }
                    }
                }

                int rideId;
                try (PreparedStatement ps = con.prepareStatement(
                        insertSql,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, userId);
                    ps.setString(2, pickupLocation);
                    ps.setString(3, destination);
                    ps.setString(4, vehicleType);
                    ps.setDouble(5, estimatedFare);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return -1;
                    }

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            con.rollback();
                            return -1;
                        }
                        rideId = keys.getInt(1);
                    }
                }

                con.commit();
                return rideId;

            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException ignored) {
                }
                System.err.println("Unable to create passenger ride.");
                return -1;

            } finally {
                try {
                    con.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }

        } catch (SQLException e) {
            System.err.println("Unable to create passenger ride.");
            return -1;
        }
    }

    // =========================================================
    // CHECK ACTIVE RIDE
    // =========================================================

    public boolean hasActiveRide(
            int userId) {

        String sql = """
                SELECT COUNT(*)

                FROM rides

                WHERE user_account_id = ?

                  AND ride_status IN (
                      'REQUESTED',
                      'ACCEPTED',
                      'DRIVER_ON_WAY',
                      'STARTED'
                  )
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(
                        1,
                        userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return false;
    }

    // =========================================================
    // GET ACTIVE RIDE
    // =========================================================

    public RideSummary getActiveRide(
            int userId) {

        String sql = """
                SELECT
                    id,
                    pickup_location,
                    drop_location,
                    vehicle_type,

                    COALESCE(
                        NULLIF(final_fare, 0),
                        estimated_fare,
                        0
                    ) AS fare,

                    ride_status,
                    requested_at

                FROM rides

                WHERE user_account_id = ?

                  AND ride_status IN (
                      'REQUESTED',
                      'ACCEPTED',
                      'DRIVER_ON_WAY',
                      'STARTED'
                  )

                ORDER BY
                    requested_at DESC,
                    id DESC

                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(
                        1,
                        userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        return mapRideSummary(rs);
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return null;
    }

    // =========================================================
    // GET ALL USER RIDES
    // =========================================================

    public List<RideSummary> getUserRides(
            int userId) {

        List<RideSummary> rides = new ArrayList<>();

        String sql = """
                SELECT
                    id,
                    pickup_location,
                    drop_location,
                    vehicle_type,

                    COALESCE(
                        NULLIF(final_fare, 0),
                        estimated_fare,
                        0
                    ) AS fare,

                    ride_status,
                    requested_at

                FROM rides

                WHERE user_account_id = ?

                ORDER BY
                    requested_at DESC,
                    id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return rides;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(
                        1,
                        userId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        rides.add(
                                mapRideSummary(rs));
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return rides;
    }

    // =========================================================
    // GET RIDE BY ID
    // =========================================================

    public RideSummary getRideById(
            int rideId,
            int userId) {

        String sql = """
                SELECT
                    id,
                    pickup_location,
                    drop_location,
                    vehicle_type,

                    COALESCE(
                        NULLIF(final_fare, 0),
                        estimated_fare,
                        0
                    ) AS fare,

                    ride_status,
                    requested_at

                FROM rides

                WHERE id = ?

                  AND user_account_id = ?

                LIMIT 1
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return null;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(
                        1,
                        rideId);

                ps.setInt(
                        2,
                        userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        return mapRideSummary(rs);
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return null;
    }

    // =========================================================
    // CANCEL RIDE
    // =========================================================

    public boolean cancelRide(
            int rideId,
            int userId) {

        String sql = """
                UPDATE rides

                SET
                    ride_status = 'CANCELLED',
                    cancelled_at = CURRENT_TIMESTAMP

                WHERE id = ?

                  AND user_account_id = ?

                  AND ride_status IN (
                      'REQUESTED',
                      'ACCEPTED',
                      'DRIVER_ON_WAY'
                  )
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(
                        1,
                        rideId);

                ps.setInt(
                        2,
                        userId);

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return false;
    }

    // =========================================================
    // GET USER RIDE HISTORY
    // =========================================================

    public List<RideSummary> getUserRideHistory(
            int userId) {

        List<RideSummary> rides = new ArrayList<>();

        String sql = """
                SELECT
                    id,
                    pickup_location,
                    drop_location,
                    vehicle_type,

                    COALESCE(
                        NULLIF(final_fare, 0),
                        estimated_fare,
                        0
                    ) AS fare,

                    ride_status,
                    requested_at

                FROM rides

                WHERE user_account_id = ?

                  AND ride_status IN (
                      'COMPLETED',
                      'CANCELLED'
                  )

                ORDER BY
                    requested_at DESC,
                    id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                return rides;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(
                        1,
                        userId);

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        rides.add(
                                mapRideSummary(rs));
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        return rides;
    }

    // =========================================================
    // MAP RESULTSET → RIDE SUMMARY
    // =========================================================

    private RideSummary mapRideSummary(
            ResultSet rs) throws Exception {

        Timestamp timestamp = rs.getTimestamp(
                "requested_at");

        LocalDateTime requestedAt = timestamp == null
                ? null
                : timestamp.toLocalDateTime();

        return new RideSummary(

                rs.getInt(
                        "id"),

                rs.getString(
                        "pickup_location"),

                rs.getString(
                        "drop_location"),

                rs.getString(
                        "vehicle_type"),

                rs.getDouble(
                        "fare"),

                rs.getString(
                        "ride_status"),

                requestedAt);
    }
}
