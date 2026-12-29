package com.gomon.dao;

import com.gomon.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Database access for vehicles using the documented vehicles schema. */
public class VehicleDAO {

    private static final String[] VALID_STATUSES = {"ACTIVE", "INACTIVE", "SUSPENDED"};

    public List<VehicleRecord> findVehicles(String search, String type, String status)
            throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT v.id,
                       v.driver_account_id,
                       v.vehicle_type,
                       v.vehicle_number,
                       v.vehicle_model,
                       v.vehicle_color,
                       v.status,
                       v.created_at,
                       a.full_name AS driver_name,
                       a.username AS driver_username
                FROM vehicles v
                INNER JOIN account a ON a.id = v.driver_account_id
                LEFT JOIN driver_info di ON di.account_id = a.id
                WHERE a.role = 'DRIVER'
                """);
        List<Object> parameters = new ArrayList<>();
        String normalizedSearch = search == null ? "" : search.trim();
        if (!normalizedSearch.isEmpty()) {
            sql.append(" AND (v.vehicle_number LIKE ? OR a.full_name LIKE ? OR a.username LIKE ?) ");
            String value = "%" + normalizedSearch + "%";
            parameters.add(value);
            parameters.add(value);
            parameters.add(value);
        }
        if (type != null && !type.isBlank() && !"All Types".equals(type)) {
            sql.append(" AND v.vehicle_type = ? ");
            parameters.add(type);
        }
        if (status != null && !status.isBlank() && !"All Statuses".equals(status)) {
            sql.append(" AND v.status = ? ");
            parameters.add(status);
        }
        sql.append(" ORDER BY v.created_at DESC, v.id DESC");

        List<VehicleRecord> vehicles = new ArrayList<>();
        Connection connection = DatabaseConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }
        try (Connection con = connection;
                PreparedStatement ps = con.prepareStatement(sql.toString())) {
            bind(ps, parameters);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vehicles.add(mapVehicle(rs));
                }
            }
        }
        return vehicles;
    }

    public List<String> findVehicleTypes() throws SQLException {
        List<String> types = new ArrayList<>();
        String sql = "SELECT DISTINCT vehicle_type FROM vehicles "
                + "WHERE vehicle_type IS NOT NULL AND vehicle_type <> '' ORDER BY vehicle_type";
        Connection connection = DatabaseConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }
        try (Connection con = connection;
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                types.add(rs.getString("vehicle_type"));
            }
        }
        return types;
    }

    public List<DriverOption> findActiveDrivers() throws SQLException {
        String sql = """
                SELECT a.id, a.full_name, a.username
                FROM account a
                INNER JOIN driver_info di ON di.account_id = a.id
                WHERE a.role = 'DRIVER' AND a.status = 'ACTIVE'
                ORDER BY a.full_name, a.username
                """;
        List<DriverOption> drivers = new ArrayList<>();
        Connection connection = DatabaseConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }
        try (Connection con = connection;
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                drivers.add(new DriverOption(
                        rs.getInt("id"),
                        rs.getString("full_name"),
                        rs.getString("username")));
            }
        }
        return drivers;
    }

    public VehicleRecord findById(int vehicleId) throws SQLException {
        String sql = """
                SELECT v.id,
                       v.driver_account_id,
                       v.vehicle_type,
                       v.vehicle_number,
                       v.vehicle_model,
                       v.vehicle_color,
                       v.status,
                       v.created_at,
                       a.full_name AS driver_name,
                       a.username AS driver_username
                FROM vehicles v
                INNER JOIN account a ON a.id = v.driver_account_id
                WHERE v.id = ? AND a.role = 'DRIVER'
                """;
        Connection connection = DatabaseConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }
        try (Connection con = connection;
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, vehicleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapVehicle(rs) : null;
            }
        }
    }

    public int save(VehicleInput input) throws SQLException {
        validateInput(input);
        Connection connection = DatabaseConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }
        try (Connection con = connection) {
            con.setAutoCommit(false);
            try {
                validateDriver(con, input);
                ensureUniqueVehicleNumber(con, input.vehicleNumber(), input.id());
                int affected;
                if (input.id() == null) {
                    String sql = """
                            INSERT INTO vehicles
                                (driver_account_id, vehicle_type, vehicle_number,
                                 vehicle_model, vehicle_color, status)
                            VALUES (?, ?, ?, ?, ?, ?)
                            """;
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        bindInput(ps, input, false);
                        affected = ps.executeUpdate();
                    }
                } else {
                    String sql = """
                            UPDATE vehicles
                            SET driver_account_id=?, vehicle_type=?, vehicle_number=?,
                                vehicle_model=?, vehicle_color=?, status=?
                            WHERE id=?
                            """;
                    try (PreparedStatement ps = con.prepareStatement(sql)) {
                        bindInput(ps, input, true);
                        affected = ps.executeUpdate();
                    }
                }
                if (affected != 1) {
                    throw new SQLException("Vehicle record was not found or was not changed.");
                }
                con.commit();
                return affected;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public int updateStatus(int vehicleId, String status) throws SQLException {
        if (!isValidStatus(status)) {
            throw new SQLException("Invalid vehicle status.");
        }
        String sql = "UPDATE vehicles SET status=? WHERE id=?";
        Connection connection = DatabaseConnection.getConnection();
        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }
        try (Connection con = connection;
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, vehicleId);
            return ps.executeUpdate();
        }
    }

    private void validateInput(VehicleInput input) throws SQLException {
        if (input == null || input.driverAccountId() <= 0
                || blank(input.vehicleType()) || blank(input.vehicleNumber())
                || blank(input.vehicleModel()) || blank(input.vehicleColor())
                || !isValidStatus(input.status())) {
            throw new SQLException("Complete all vehicle fields with a valid status.");
        }
    }

    private void validateDriver(Connection con, VehicleInput input) throws SQLException {
        String sql = """
                SELECT di.vehicle_type, di.vehicle_number
                FROM account a
                INNER JOIN driver_info di ON di.account_id = a.id
                WHERE a.id=? AND a.role='DRIVER' AND a.status='ACTIVE'
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, input.driverAccountId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("The selected driver is not an active registered driver.");
                }
                String registeredType = rs.getString("vehicle_type");
                String registeredNumber = rs.getString("vehicle_number");
                if (registeredType != null && !registeredType.isBlank()
                        && !registeredType.equalsIgnoreCase(input.vehicleType().trim())) {
                    throw new SQLException("Vehicle type must match the driver's driver_info record.");
                }
                if (registeredNumber != null && !registeredNumber.isBlank()
                        && !registeredNumber.equalsIgnoreCase(input.vehicleNumber().trim())) {
                    throw new SQLException("Vehicle number must match the driver's driver_info record.");
                }
            }
        }
    }

    private void ensureUniqueVehicleNumber(Connection con, String vehicleNumber, Integer vehicleId)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM vehicles WHERE UPPER(vehicle_number)=UPPER(?)"
                + (vehicleId == null ? "" : " AND id<>?");
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, vehicleNumber.trim());
            if (vehicleId != null) {
                ps.setInt(2, vehicleId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException("Vehicle number already exists.");
                }
            }
        }
    }

    private void bindInput(PreparedStatement ps, VehicleInput input, boolean update)
            throws SQLException {
        ps.setInt(1, input.driverAccountId());
        ps.setString(2, input.vehicleType().trim());
        ps.setString(3, input.vehicleNumber().trim());
        ps.setString(4, input.vehicleModel().trim());
        ps.setString(5, input.vehicleColor().trim());
        ps.setString(6, input.status());
        if (update) {
            ps.setInt(7, input.id());
        }
    }

    private VehicleRecord mapVehicle(ResultSet rs) throws SQLException {
        return new VehicleRecord(
                rs.getInt("id"),
                rs.getInt("driver_account_id"),
                rs.getString("driver_name"),
                rs.getString("driver_username"),
                rs.getString("vehicle_type"),
                rs.getString("vehicle_number"),
                rs.getString("vehicle_model"),
                rs.getString("vehicle_color"),
                rs.getString("status"),
                rs.getTimestamp("created_at"));
    }

    private void bind(PreparedStatement ps, List<Object> values) throws SQLException {
        for (int i = 0; i < values.size(); i++) {
            ps.setObject(i + 1, values.get(i));
        }
    }

    private boolean isValidStatus(String status) {
        for (String valid : VALID_STATUSES) {
            if (valid.equals(status)) {
                return true;
            }
        }
        return false;
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    public record VehicleInput(Integer id, int driverAccountId, String vehicleType,
            String vehicleNumber, String vehicleModel, String vehicleColor, String status) {
    }

    public record VehicleRecord(int id, int driverAccountId, String driverName,
            String driverUsername, String vehicleType, String vehicleNumber,
            String vehicleModel, String vehicleColor, String status, Timestamp createdAt) {
    }

    public record DriverOption(int id, String fullName, String username) {
        @Override
        public String toString() {
            return fullName + " (" + username + ") [" + id + "]";
        }
    }
}
