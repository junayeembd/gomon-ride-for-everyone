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

    public boolean cancelRide(int rideId, int userId) {
        String lockSql = """
                SELECT driver_account_id, ride_status
                FROM rides
                WHERE id = ? AND user_account_id = ?
                FOR UPDATE
                """;
        String updateSql = """
                UPDATE rides
                SET ride_status = 'CANCELLED', cancelled_at = CURRENT_TIMESTAMP
                WHERE id = ? AND user_account_id = ?
                  AND ride_status IN ('REQUESTED', 'ACCEPTED', 'DRIVER_ON_WAY')
                """;
        try (Connection con = DatabaseConnection.getConnection()) {
            if (con == null) return false;
            boolean originalAutoCommit = con.getAutoCommit();
            try {
                con.setAutoCommit(false);
                int driverId;
                String status;
                try (PreparedStatement ps = con.prepareStatement(lockSql)) {
                    ps.setInt(1, rideId);
                    ps.setInt(2, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { con.rollback(); return false; }
                        driverId = rs.getInt("driver_account_id");
                        status = rs.getString("ride_status");
                    }
                }
                if (!"REQUESTED".equalsIgnoreCase(status)
                        && !"ACCEPTED".equalsIgnoreCase(status)
                        && !"DRIVER_ON_WAY".equalsIgnoreCase(status)) {
                    con.rollback();
                    return false;
                }
                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setInt(1, rideId);
                    ps.setInt(2, userId);
                    if (ps.executeUpdate() != 1) { con.rollback(); return false; }
                }
                if (driverId > 0) {
                    new NotificationDAO().insertNotification(con, driverId, "RIDE",
                            "Ride cancelled", "The passenger cancelled ride #" + rideId + ".",
                            "RIDE", rideId);
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                try { con.rollback(); } catch (SQLException ignored) { }
                System.err.println("Unable to cancel ride.");
                return false;
            } finally {
                try { con.setAutoCommit(originalAutoCommit); } catch (SQLException ignored) { }
            }
        } catch (SQLException e) {
            System.err.println("Unable to cancel ride.");
            return false;
        }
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

    /**
     * Returns requests compatible with an active driver's registered vehicle.
     * The driver account and driver_info row must both exist and the account
     * must be ACTIVE.
     */
    public List<RideSummary> getAvailableRideRequests(int driverId) {

        List<RideSummary> rides = new ArrayList<>();

        String sql = """
                SELECT
                    r.id,
                    r.pickup_location,
                    r.drop_location,
                    r.vehicle_type,
                    COALESCE(NULLIF(r.final_fare, 0), r.estimated_fare, 0) AS fare,
                    r.final_fare,
                    r.distance,
                    r.pickup_latitude,
                    r.pickup_longitude,
                    r.drop_latitude,
                    r.drop_longitude,
                    r.ride_status,
                    r.requested_at,
                    a.full_name AS passenger_name,
                    a.phone AS passenger_phone
                FROM rides r
                JOIN account a ON a.id = r.user_account_id
                JOIN account d ON d.id = ?
                JOIN driver_info di ON di.account_id = d.id
                WHERE d.role = 'DRIVER'
                  AND d.status = 'ACTIVE'
                  AND r.ride_status = 'REQUESTED'
                  AND r.driver_account_id IS NULL
                  AND UPPER(r.vehicle_type) = UPPER(di.vehicle_type)
                ORDER BY r.requested_at DESC, r.id DESC
                """;

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, driverId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rides.add(mapDriverRideSummary(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Unable to load driver ride requests.");
        }

        return rides;
    }

    /**
     * Atomically assigns a requested ride to a driver. Return values:
     * 1 success, 0 ride unavailable, -2 driver already has an active ride,
     * -3 invalid/inactive driver, -4 vehicle mismatch, -1 database error.
     */
    public int acceptRideAtomically(int rideId, int driverId) {

        String driverSql = """
                SELECT a.id, di.vehicle_type
                FROM account a
                JOIN driver_info di ON di.account_id = a.id
                WHERE a.id = ?
                  AND a.role = 'DRIVER'
                  AND a.status = 'ACTIVE'
                FOR UPDATE
                """;
        String activeRideSql = """
                SELECT id
                FROM rides
                WHERE driver_account_id = ?
                  AND ride_status IN ('ACCEPTED', 'DRIVER_ON_WAY', 'STARTED')
                LIMIT 1
                FOR UPDATE
                """;
        String rideSql = """
                SELECT id, user_account_id, vehicle_type, ride_status, driver_account_id
                FROM rides
                WHERE id = ?
                FOR UPDATE
                """;
        String updateSql = """
                UPDATE rides
                SET driver_account_id = ?,
                    ride_status = 'ACCEPTED',
                    accepted_at = CURRENT_TIMESTAMP
                WHERE id = ?
                  AND ride_status = 'REQUESTED'
                  AND driver_account_id IS NULL
                """;

        try (Connection con = DatabaseConnection.getConnection()) {
            if (con == null) {
                return -1;
            }

            boolean originalAutoCommit = con.getAutoCommit();
            try {
                con.setAutoCommit(false);

                String vehicleType;
                try (PreparedStatement ps = con.prepareStatement(driverSql)) {
                    ps.setInt(1, driverId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return -3;
                        }
                        vehicleType = rs.getString("vehicle_type");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(activeRideSql)) {
                    ps.setInt(1, driverId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            con.rollback();
                            return -2;
                        }
                    }
                }

                int passengerId;
                String requestedVehicle;
                String status;
                try (PreparedStatement ps = con.prepareStatement(rideSql)) {
                    ps.setInt(1, rideId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return 0;
                        }
                        passengerId = rs.getInt("user_account_id");
                        requestedVehicle = rs.getString("vehicle_type");
                        status = rs.getString("ride_status");
                    }
                }

                if (!"REQUESTED".equalsIgnoreCase(status)) {
                    con.rollback();
                    return 0;
                }
                if (vehicleType == null || requestedVehicle == null
                        || !vehicleType.equalsIgnoreCase(requestedVehicle)) {
                    con.rollback();
                    return -4;
                }

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setInt(1, driverId);
                    ps.setInt(2, rideId);
                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return 0;
                    }
                }

                NotificationDAO notificationDAO = new NotificationDAO();
                notificationDAO.insertNotification(con, passengerId, "RIDE",
                        "Driver assigned", "A driver has accepted ride #" + rideId + ".",
                        "RIDE", rideId);
                notificationDAO.insertNotification(con, driverId, "RIDE",
                        "Ride assigned", "Ride #" + rideId + " has been assigned to you.",
                        "RIDE", rideId);

                con.commit();
                return 1;
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException ignored) {
                }
                System.err.println("Unable to accept driver ride.");
                return -1;
            } finally {
                try {
                    con.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            System.err.println("Unable to accept driver ride.");
            return -1;
        }
    }

    /**
     * Creates a ride with coordinates and a provider-confirmed road distance.
     * The account lock, active-ride check and insert are one transaction.
     */
    public int createRideIfNoActiveRide(
            int userId,
            String pickupLocation,
            String destination,
            String vehicleType,
            double pickupLatitude,
            double pickupLongitude,
            double dropLatitude,
            double dropLongitude,
            double distanceKm,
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
                  AND ride_status IN ('REQUESTED', 'ACCEPTED', 'DRIVER_ON_WAY', 'STARTED')
                LIMIT 1
                """;
        String insertSql = """
                INSERT INTO rides (
                    user_account_id,
                    pickup_location,
                    drop_location,
                    pickup_latitude,
                    pickup_longitude,
                    drop_latitude,
                    drop_longitude,
                    vehicle_type,
                    distance,
                    estimated_fare,
                    ride_status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'REQUESTED')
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
                        insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setString(2, pickupLocation);
                    ps.setString(3, destination);
                    ps.setDouble(4, pickupLatitude);
                    ps.setDouble(5, pickupLongitude);
                    ps.setDouble(6, dropLatitude);
                    ps.setDouble(7, dropLongitude);
                    ps.setString(8, vehicleType);
                    ps.setDouble(9, distanceKm);
                    ps.setDouble(10, estimatedFare);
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
                System.err.println("Unable to create passenger ride with route.");
                return -1;
            } finally {
                try {
                    con.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            System.err.println("Unable to create passenger ride with route.");
            return -1;
        }
    }

    /**
     * Advances only the legal driver-owned status transition. DRIVER_ON_WAY
     * has no matching timestamp column in the existing rides schema, so only
     * the enum status is updated for that transition.
     */
    public int transitionDriverRide(int rideId, int driverId,
            String expectedStatus, String nextStatus) {

        if (!isValidDriverTransition(expectedStatus, nextStatus)) {
            return -2;
        }

        String lockSql = """
                SELECT a.id
                FROM account a
                JOIN driver_info di ON di.account_id = a.id
                WHERE a.id = ?
                  AND a.role = 'DRIVER'
                  AND a.status = 'ACTIVE'
                FOR UPDATE
                """;
        String rideSql = """
                SELECT user_account_id, ride_status
                FROM rides
                WHERE id = ?
                  AND driver_account_id = ?
                FOR UPDATE
                """;
        String updateSql = transitionUpdateSql(nextStatus);

        try (Connection con = DatabaseConnection.getConnection()) {
            if (con == null) {
                return -1;
            }
            boolean originalAutoCommit = con.getAutoCommit();
            try {
                con.setAutoCommit(false);

                try (PreparedStatement ps = con.prepareStatement(lockSql)) {
                    ps.setInt(1, driverId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return -3;
                        }
                    }
                }

                int passengerId;
                try (PreparedStatement ps = con.prepareStatement(rideSql)) {
                    ps.setInt(1, rideId);
                    ps.setInt(2, driverId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()
                                || !expectedStatus.equalsIgnoreCase(rs.getString("ride_status"))) {
                            con.rollback();
                            return 0;
                        }
                        passengerId = rs.getInt("user_account_id");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                    ps.setInt(1, rideId);
                    ps.setInt(2, driverId);
                    if (ps.executeUpdate() != 1) {
                        con.rollback();
                        return 0;
                    }
                }
                String title = switch (nextStatus.toUpperCase()) {
                    case "DRIVER_ON_WAY" -> "Driver is on the way";
                    case "STARTED" -> "Ride started";
                    case "COMPLETED" -> "Ride completed";
                    default -> "Ride status updated";
                };
                new NotificationDAO().insertNotification(con, passengerId, "RIDE",
                        title, "Ride #" + rideId + " is now " + nextStatus.replace('_', ' ').toLowerCase() + ".",
                        "RIDE", rideId);
                con.commit();
                return 1;
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException ignored) {
                }
                System.err.println("Unable to update driver ride status.");
                return -1;
            } finally {
                try {
                    con.setAutoCommit(originalAutoCommit);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            System.err.println("Unable to update driver ride status.");
            return -1;
        }
    }

    /**
     * Adds status notifications for an administrative status change. The
     * administrative ride update is owned by the admin panel, so this method
     * only reads the ride participants and inserts notifications in its own
     * short transaction.
     */
    public boolean notifyRideStatusChange(int rideId, String status) {
        String selectSql = """
                SELECT user_account_id, driver_account_id
                FROM rides WHERE id = ?
                """;
        String title = switch (status == null ? "" : status.toUpperCase()) {
            case "ACCEPTED" -> "Ride accepted";
            case "DRIVER_ON_WAY" -> "Driver is on the way";
            case "STARTED" -> "Ride started";
            case "COMPLETED" -> "Ride completed";
            case "CANCELLED" -> "Ride cancelled";
            default -> "Ride status updated";
        };
        String message = "Ride #" + rideId + " is now "
                + (status == null ? "updated" : status.replace('_', ' ').toLowerCase()) + ".";
        try (Connection con = DatabaseConnection.getConnection()) {
            if (con == null) return false;
            boolean originalAutoCommit = con.getAutoCommit();
            try {
                con.setAutoCommit(false);
                int passengerId;
                int driverId;
                try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                    ps.setInt(1, rideId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { con.rollback(); return false; }
                        passengerId = rs.getInt("user_account_id");
                        driverId = rs.getInt("driver_account_id");
                    }
                }
                NotificationDAO dao = new NotificationDAO();
                if (passengerId > 0) {
                    dao.insertNotification(con, passengerId, "RIDE", title, message, "RIDE", rideId);
                }
                if (driverId > 0 && "CANCELLED".equalsIgnoreCase(status)) {
                    dao.insertNotification(con, driverId, "RIDE", title, message, "RIDE", rideId);
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                try { con.rollback(); } catch (SQLException ignored) { }
                System.err.println("Unable to create ride status notifications.");
                return false;
            } finally {
                try { con.setAutoCommit(originalAutoCommit); } catch (SQLException ignored) { }
            }
        } catch (SQLException e) {
            System.err.println("Unable to create ride status notifications.");
            return false;
        }
    }

    public RideSummary getDriverActiveRide(int driverId) {
        String sql = driverRideSelectSql()
                + " WHERE r.driver_account_id = ? "
                + " AND r.ride_status IN ('ACCEPTED', 'DRIVER_ON_WAY', 'STARTED') "
                + " ORDER BY r.accepted_at DESC, r.id DESC LIMIT 1";
        return getSingleDriverRide(sql, driverId);
    }

    public RideSummary getDriverRideById(int rideId, int driverId) {
        String sql = driverRideSelectSql()
                + " WHERE r.id = ? AND r.driver_account_id = ? LIMIT 1";
        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, rideId);
            ps.setInt(2, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDriverRideSummary(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Unable to load driver ride details.");
        }
        return null;
    }

    public List<RideSummary> getDriverRideHistory(int driverId) {
        List<RideSummary> rides = new ArrayList<>();
        String sql = driverRideSelectSql()
                + " WHERE r.driver_account_id = ? "
                + " AND r.ride_status IN ('COMPLETED', 'CANCELLED') "
                + " ORDER BY r.requested_at DESC, r.id DESC";

        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rides.add(mapDriverRideSummary(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Unable to load driver ride history.");
        }
        return rides;
    }

    private String driverRideSelectSql() {
        return "SELECT r.id, r.pickup_location, r.drop_location, r.vehicle_type, "
                + "COALESCE(NULLIF(r.final_fare, 0), r.estimated_fare, 0) AS fare, "
                + "r.final_fare, r.distance, r.pickup_latitude, r.pickup_longitude, "
                + "r.drop_latitude, r.drop_longitude, r.ride_status, r.requested_at, "
                + "r.accepted_at, r.started_at, r.completed_at, "
                + "a.full_name AS passenger_name, a.phone AS passenger_phone "
                + "FROM rides r JOIN account a ON a.id = r.user_account_id";
    }

    private RideSummary getSingleDriverRide(String sql, int driverId) {
        try (Connection con = DatabaseConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, driverId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDriverRideSummary(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Unable to load driver ride.");
        }
        return null;
    }

    private RideSummary mapDriverRideSummary(ResultSet rs) throws SQLException {
        RideSummary summary = new RideSummary(
                rs.getInt("id"),
                rs.getString("pickup_location"),
                rs.getString("drop_location"),
                rs.getString("vehicle_type"),
                rs.getDouble("fare"),
                rs.getString("ride_status"),
                toLocalDateTime(rs.getTimestamp("requested_at")),
                rs.getString("passenger_name"),
                rs.getString("passenger_phone"),
                rs.getDouble("distance"),
                rs.getDouble("final_fare"),
                toLocalDateTime(rs.getTimestamp("accepted_at")),
                toLocalDateTime(rs.getTimestamp("started_at")),
                toLocalDateTime(rs.getTimestamp("completed_at")));
        summary.setCoordinates(nullableDouble(rs, "pickup_latitude"),
                nullableDouble(rs, "pickup_longitude"),
                nullableDouble(rs, "drop_latitude"),
                nullableDouble(rs, "drop_longitude"));
        return summary;
    }

    private Double nullableDouble(ResultSet rs, String column) throws SQLException {
        double value = rs.getDouble(column);
        return rs.wasNull() ? null : value;
    }

    private LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private boolean isValidDriverTransition(String from, String to) {
        return ("ACCEPTED".equalsIgnoreCase(from) && "DRIVER_ON_WAY".equalsIgnoreCase(to))
                || ("DRIVER_ON_WAY".equalsIgnoreCase(from) && "STARTED".equalsIgnoreCase(to))
                || ("STARTED".equalsIgnoreCase(from) && "COMPLETED".equalsIgnoreCase(to));
    }

    private String transitionUpdateSql(String nextStatus) {
        if ("STARTED".equalsIgnoreCase(nextStatus)) {
            return "UPDATE rides SET ride_status = 'STARTED', started_at = CURRENT_TIMESTAMP "
                    + "WHERE id = ? AND driver_account_id = ?";
        }
        if ("COMPLETED".equalsIgnoreCase(nextStatus)) {
            return "UPDATE rides SET ride_status = 'COMPLETED', completed_at = CURRENT_TIMESTAMP "
                    + "WHERE id = ? AND driver_account_id = ?";
        }
        return "UPDATE rides SET ride_status = 'DRIVER_ON_WAY' "
                + "WHERE id = ? AND driver_account_id = ?";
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
