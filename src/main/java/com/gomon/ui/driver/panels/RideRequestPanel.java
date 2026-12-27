package com.gomon.ui.driver.panels;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.gomon.database.DatabaseConnection;
import com.gomon.model.User;
import com.gomon.session.SessionManager;
import com.gomon.ui.components.ShadowCard;

public class RideRequestPanel extends JPanel {

        // =========================================================
        // MAIN CONTAINER
        // =========================================================

        private JPanel requestContainer;
        private JScrollPane scrollPane;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public RideRequestPanel() {

                setOpaque(false);

                setLayout(new BorderLayout());

                setBorder(
                                new EmptyBorder(
                                                10,
                                                10,
                                                20,
                                                20));

                // =====================================================
                // HEADER
                // =====================================================

                JPanel header = new JPanel(
                                new BorderLayout());

                header.setOpaque(false);

                header.setBorder(
                                new EmptyBorder(
                                                5,
                                                5,
                                                15,
                                                5));

                JLabel title = new JLabel("Ride Requests");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                24));

                title.setForeground(
                                new Color(
                                                35,
                                                35,
                                                35));

                JLabel subtitle = new JLabel(
                                "Available rides matching your vehicle");

                subtitle.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                subtitle.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                JPanel titleBox = new JPanel();

                titleBox.setOpaque(false);

                titleBox.setLayout(
                                new BoxLayout(
                                                titleBox,
                                                BoxLayout.Y_AXIS));

                titleBox.add(title);

                titleBox.add(
                                Box.createVerticalStrut(4));

                titleBox.add(subtitle);

                header.add(
                                titleBox,
                                BorderLayout.WEST);

                // =====================================================
                // REFRESH BUTTON
                // =====================================================

                JButton refreshButton = new JButton("↻ Refresh");

                refreshButton.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                13));

                refreshButton.setFocusPainted(false);

                refreshButton.setCursor(
                                Cursor.getPredefinedCursor(
                                                Cursor.HAND_CURSOR));

                refreshButton.setBackground(
                                new Color(
                                                98,
                                                71,
                                                255));

                refreshButton.setForeground(
                                Color.WHITE);

                refreshButton.setBorderPainted(false);

                refreshButton.setPreferredSize(
                                new Dimension(
                                                110,
                                                38));

                refreshButton.addActionListener(
                                e -> loadRideRequests());

                header.add(
                                refreshButton,
                                BorderLayout.EAST);

                add(
                                header,
                                BorderLayout.NORTH);

                // =====================================================
                // REQUEST CONTAINER
                // =====================================================

                requestContainer = new JPanel();

                requestContainer.setOpaque(false);

                requestContainer.setLayout(
                                new BoxLayout(
                                                requestContainer,
                                                BoxLayout.Y_AXIS));

                requestContainer.setBorder(
                                new EmptyBorder(
                                                5,
                                                5,
                                                20,
                                                5));

                // =====================================================
                // SCROLL
                // =====================================================

                scrollPane = new JScrollPane(
                                requestContainer);

                scrollPane.setBorder(null);

                scrollPane.setOpaque(false);

                scrollPane.getViewport()
                                .setOpaque(false);

                scrollPane.setHorizontalScrollBarPolicy(
                                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

                scrollPane.setVerticalScrollBarPolicy(
                                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

                add(
                                scrollPane,
                                BorderLayout.CENTER);

                // =====================================================
                // LOAD
                // =====================================================

                loadRideRequests();
        }

        // =========================================================
        // LOAD ALL REQUESTS
        // =========================================================

        private void loadRideRequests() {

                requestContainer.removeAll();

                User currentUser = SessionManager.getCurrentUser();

                if (currentUser == null ||
                                currentUser.getId() <= 0) {

                        showEmptyMessage(
                                        "Driver session not found.");

                        refreshUI();

                        return;
                }

                int driverId = currentUser.getId();

                // =====================================================
                // FIRST GET DRIVER VEHICLE TYPE
                // =====================================================

                String vehicleType = getDriverVehicleType(
                                driverId);

                if (vehicleType == null ||
                                vehicleType.isBlank()) {

                        showEmptyMessage(
                                        "Vehicle information not found.");

                        refreshUI();

                        return;
                }

                // =====================================================
                // LOAD MATCHING REQUESTS
                // =====================================================

                String sql = "SELECT " +
                                "r.id, " +
                                "r.user_account_id, " +
                                "a.full_name, " +
                                "a.phone, " +
                                "r.pickup_location, " +
                                "r.drop_location, " +
                                "r.vehicle_type, " +
                                "r.estimated_fare, " +
                                "r.final_fare, " +
                                "r.distance, " +
                                "r.requested_at " +
                                "FROM rides r " +
                                "JOIN account a " +
                                "ON r.user_account_id = a.id " +
                                "WHERE r.ride_status = 'REQUESTED' " +
                                "AND r.driver_account_id IS NULL " +
                                "AND UPPER(r.vehicle_type) = UPPER(?) " +
                                "ORDER BY r.requested_at DESC";

                int count = 0;

                try (
                                Connection con = DatabaseConnection.getConnection();

                                PreparedStatement ps = con.prepareStatement(sql)) {

                        ps.setString(
                                        1,
                                        vehicleType);

                        try (
                                        ResultSet rs = ps.executeQuery()) {

                                while (rs.next()) {

                                        count++;

                                        int rideId = rs.getInt("id");

                                        String riderName = rs.getString(
                                                        "full_name");

                                        String phone = rs.getString(
                                                        "phone");

                                        String pickup = rs.getString(
                                                        "pickup_location");

                                        String drop = rs.getString(
                                                        "drop_location");

                                        String rideVehicle = rs.getString(
                                                        "vehicle_type");

                                        double estimatedFare = rs.getDouble(
                                                        "estimated_fare");

                                        double finalFare = rs.getDouble(
                                                        "final_fare");

                                        double distance = rs.getDouble(
                                                        "distance");

                                        TimestampData timestamp = new TimestampData(
                                                        rs.getString(
                                                                        "requested_at"));

                                        JPanel card = createRequestCard(
                                                        rideId,
                                                        riderName,
                                                        phone,
                                                        pickup,
                                                        drop,
                                                        rideVehicle,
                                                        estimatedFare,
                                                        finalFare,
                                                        distance,
                                                        timestamp.value);

                                        card.setAlignmentX(
                                                        Component.LEFT_ALIGNMENT);

                                        requestContainer.add(card);

                                        requestContainer.add(
                                                        Box.createVerticalStrut(
                                                                        15));
                                }
                        }

                } catch (Exception e) {

                        e.printStackTrace();

                        showEmptyMessage(
                                        "Unable to load ride requests.\n"
                                                        + e.getMessage());
                }

                // =====================================================
                // NO REQUEST
                // =====================================================

                if (count == 0) {

                        showEmptyMessage(
                                        "No ride requests available for your vehicle.");
                }

                refreshUI();
        }

        // =========================================================
        // GET DRIVER VEHICLE TYPE
        // =========================================================

        private String getDriverVehicleType(
                        int driverId) {

                String sql = "SELECT di.vehicle_type " +
                                "FROM driver_info di " +
                                "WHERE di.account_id = ? " +
                                "LIMIT 1";

                try (
                                Connection con = DatabaseConnection.getConnection();

                                PreparedStatement ps = con.prepareStatement(sql)) {

                        ps.setInt(
                                        1,
                                        driverId);

                        try (
                                        ResultSet rs = ps.executeQuery()) {

                                if (rs.next()) {

                                        return rs.getString(
                                                        "vehicle_type");
                                }
                        }

                } catch (Exception e) {

                        e.printStackTrace();
                }

                return null;
        }

        // =========================================================
        // CREATE REQUEST CARD
        // =========================================================

        private JPanel createRequestCard(
                        int rideId,
                        String riderName,
                        String phone,
                        String pickup,
                        String drop,
                        String vehicle,
                        double estimatedFare,
                        double finalFare,
                        double distance,
                        String requestedAt) {

                ShadowCard card = new ShadowCard();

                card.setLayout(
                                new BorderLayout());

                card.setCardColor(
                                Color.WHITE);

                card.setBorder(
                                new EmptyBorder(
                                                18,
                                                20,
                                                18,
                                                20));

                card.setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                225));

                // =====================================================
                // HEADER
                // =====================================================

                JPanel header = new JPanel(
                                new BorderLayout(
                                                12,
                                                0));

                header.setOpaque(false);

                // -----------------------------------------------------
                // Avatar
                // -----------------------------------------------------

                JLabel avatar = new JLabel(
                                getInitial(
                                                riderName),
                                SwingConstants.CENTER);

                avatar.setPreferredSize(
                                new Dimension(
                                                52,
                                                52));

                avatar.setMinimumSize(
                                new Dimension(
                                                52,
                                                52));

                avatar.setMaximumSize(
                                new Dimension(
                                                52,
                                                52));

                avatar.setOpaque(true);

                avatar.setBackground(
                                new Color(
                                                98,
                                                71,
                                                255));

                avatar.setForeground(
                                Color.WHITE);

                avatar.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                20));

                header.add(
                                avatar,
                                BorderLayout.WEST);

                // -----------------------------------------------------
                // Rider Info
                // -----------------------------------------------------

                JPanel riderInfo = new JPanel();

                riderInfo.setOpaque(false);

                riderInfo.setLayout(
                                new BoxLayout(
                                                riderInfo,
                                                BoxLayout.Y_AXIS));

                JLabel name = new JLabel(
                                safeText(
                                                riderName,
                                                "Passenger"));

                name.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                16));

                name.setForeground(
                                new Color(
                                                35,
                                                35,
                                                35));

                JLabel phoneLabel = new JLabel(
                                safeText(
                                                phone,
                                                "Phone unavailable"));

                phoneLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                12));

                phoneLabel.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                riderInfo.add(name);

                riderInfo.add(
                                Box.createVerticalStrut(
                                                4));

                riderInfo.add(phoneLabel);

                header.add(
                                riderInfo,
                                BorderLayout.CENTER);

                // -----------------------------------------------------
                // Vehicle
                // -----------------------------------------------------

                JLabel vehicleLabel = new JLabel(
                                safeText(
                                                vehicle,
                                                "Vehicle"));

                vehicleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                12));

                vehicleLabel.setForeground(
                                new Color(
                                                98,
                                                71,
                                                255));

                header.add(
                                vehicleLabel,
                                BorderLayout.EAST);

                // =====================================================
                // DETAILS
                // =====================================================

                JPanel details = new JPanel();

                details.setOpaque(false);

                details.setBorder(
                                new EmptyBorder(
                                                15,
                                                64,
                                                10,
                                                0));

                details.setLayout(
                                new BoxLayout(
                                                details,
                                                BoxLayout.Y_AXIS));

                details.add(
                                createInfoRow(
                                                "📍 Pickup",
                                                pickup));

                details.add(
                                Box.createVerticalStrut(
                                                6));

                details.add(
                                createInfoRow(
                                                "🏁 Drop",
                                                drop));

                details.add(
                                Box.createVerticalStrut(
                                                6));

                details.add(
                                createInfoRow(
                                                "💰 Fare",
                                                String.format(
                                                                "৳%.0f",
                                                                estimatedFare)));

                details.add(
                                Box.createVerticalStrut(
                                                6));

                details.add(
                                createInfoRow(
                                                "📏 Distance",
                                                String.format(
                                                                "%.1f km",
                                                                distance)));

                // =====================================================
                // BOTTOM
                // =====================================================

                JPanel bottom = new JPanel(
                                new BorderLayout());

                bottom.setOpaque(false);

                bottom.setBorder(
                                new EmptyBorder(
                                                8,
                                                64,
                                                0,
                                                0));

                JLabel time = new JLabel(
                                safeText(
                                                requestedAt,
                                                ""));

                time.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                11));

                time.setForeground(
                                new Color(
                                                145,
                                                145,
                                                145));

                bottom.add(
                                time,
                                BorderLayout.WEST);

                JPanel buttons = new JPanel(
                                new GridLayout(
                                                1,
                                                2,
                                                10,
                                                0));

                buttons.setOpaque(false);

                JButton accept = createAcceptButton();

                JButton view = createViewButton();

                buttons.add(accept);
                buttons.add(view);

                bottom.add(
                                buttons,
                                BorderLayout.EAST);

                // =====================================================
                // ACTIONS
                // =====================================================

                accept.addActionListener(
                                e -> acceptRide(
                                                rideId,
                                                accept,
                                                view));

                view.addActionListener(
                                e -> showRideDetails(
                                                rideId));

                // =====================================================
                // ADD
                // =====================================================

                JPanel center = new JPanel(
                                new BorderLayout());

                center.setOpaque(false);

                center.add(
                                header,
                                BorderLayout.NORTH);

                center.add(
                                details,
                                BorderLayout.CENTER);

                center.add(
                                bottom,
                                BorderLayout.SOUTH);

                card.add(
                                center,
                                BorderLayout.CENTER);

                return card;
        }

        // =========================================================
        // ACCEPT BUTTON
        // =========================================================

        private JButton createAcceptButton() {

                JButton button = new JButton("Accept");

                button.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                12));

                button.setBackground(
                                new Color(
                                                34,
                                                197,
                                                94));

                button.setForeground(
                                Color.WHITE);

                button.setFocusPainted(false);

                button.setBorderPainted(false);

                button.setCursor(
                                Cursor.getPredefinedCursor(
                                                Cursor.HAND_CURSOR));

                button.setPreferredSize(
                                new Dimension(
                                                95,
                                                36));

                return button;
        }

        // =========================================================
        // VIEW BUTTON
        // =========================================================

        private JButton createViewButton() {

                JButton button = new JButton("View");

                button.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                12));

                button.setFocusPainted(false);

                button.setCursor(
                                Cursor.getPredefinedCursor(
                                                Cursor.HAND_CURSOR));

                button.setPreferredSize(
                                new Dimension(
                                                80,
                                                36));

                return button;
        }

        // =========================================================
        // ACCEPT RIDE
        // =========================================================

        private void acceptRide(
                        int rideId,
                        JButton acceptButton,
                        JButton viewButton) {

                User currentUser = SessionManager.getCurrentUser();

                if (currentUser == null ||
                                currentUser.getId() <= 0) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Driver session not found.",
                                        "Error",
                                        JOptionPane.ERROR_MESSAGE);

                        return;
                }

                int driverId = currentUser.getId();

                String sql = "UPDATE rides " +
                                "SET driver_account_id = ?, " +
                                "ride_status = 'ACCEPTED', " +
                                "accepted_at = CURRENT_TIMESTAMP " +
                                "WHERE id = ? " +
                                "AND ride_status = 'REQUESTED' " +
                                "AND driver_account_id IS NULL";

                try (
                                Connection con = DatabaseConnection.getConnection();

                                PreparedStatement ps = con.prepareStatement(sql)) {

                        ps.setInt(
                                        1,
                                        driverId);

                        ps.setInt(
                                        2,
                                        rideId);

                        int updated = ps.executeUpdate();

                        if (updated == 1) {

                                JOptionPane.showMessageDialog(
                                                this,
                                                "Ride accepted successfully!",
                                                "Ride Accepted",
                                                JOptionPane.INFORMATION_MESSAGE);

                                loadRideRequests();

                        } else {

                                JOptionPane.showMessageDialog(
                                                this,
                                                "This ride is no longer available.",
                                                "Ride Request",
                                                JOptionPane.WARNING_MESSAGE);

                                loadRideRequests();
                        }

                } catch (Exception e) {

                        e.printStackTrace();

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Failed to accept ride.\n"
                                                        + e.getMessage(),
                                        "Database Error",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }

        // =========================================================
        // VIEW RIDE DETAILS
        // =========================================================

        private void showRideDetails(
                        int rideId) {

                String sql = "SELECT " +
                                "a.full_name, " +
                                "a.phone, " +
                                "r.pickup_location, " +
                                "r.drop_location, " +
                                "r.vehicle_type, " +
                                "r.estimated_fare, " +
                                "r.final_fare, " +
                                "r.distance, " +
                                "r.ride_status, " +
                                "r.requested_at " +
                                "FROM rides r " +
                                "JOIN account a " +
                                "ON r.user_account_id = a.id " +
                                "WHERE r.id = ?";

                try (
                                Connection con = DatabaseConnection.getConnection();

                                PreparedStatement ps = con.prepareStatement(sql)) {

                        ps.setInt(
                                        1,
                                        rideId);

                        try (
                                        ResultSet rs = ps.executeQuery()) {

                                if (rs.next()) {

                                        String message = "Passenger: "
                                                        + safeText(
                                                                        rs.getString(
                                                                                        "full_name"),
                                                                        "Passenger")
                                                        + "\n"
                                                        + "Phone: "
                                                        + safeText(
                                                                        rs.getString(
                                                                                        "phone"),
                                                                        "Unavailable")
                                                        + "\n\n"
                                                        + "Pickup: "
                                                        + safeText(
                                                                        rs.getString(
                                                                                        "pickup_location"),
                                                                        "—")
                                                        + "\n"
                                                        + "Drop: "
                                                        + safeText(
                                                                        rs.getString(
                                                                                        "drop_location"),
                                                                        "—")
                                                        + "\n"
                                                        + "Vehicle: "
                                                        + safeText(
                                                                        rs.getString(
                                                                                        "vehicle_type"),
                                                                        "—")
                                                        + "\n"
                                                        + "Estimated Fare: ৳"
                                                        + String.format(
                                                                        "%.0f",
                                                                        rs.getDouble(
                                                                                        "estimated_fare"))
                                                        + "\n"
                                                        + "Distance: "
                                                        + String.format(
                                                                        "%.1f km",
                                                                        rs.getDouble(
                                                                                        "distance"))
                                                        + "\n"
                                                        + "Status: "
                                                        + safeText(
                                                                        rs.getString(
                                                                                        "ride_status"),
                                                                        "—");

                                        JOptionPane.showMessageDialog(
                                                        this,
                                                        message,
                                                        "Ride Details",
                                                        JOptionPane.INFORMATION_MESSAGE);

                                } else {

                                        JOptionPane.showMessageDialog(
                                                        this,
                                                        "Ride not found.",
                                                        "Ride Details",
                                                        JOptionPane.WARNING_MESSAGE);
                                }
                        }

                } catch (Exception e) {

                        e.printStackTrace();

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Unable to load ride details.\n"
                                                        + e.getMessage(),
                                        "Database Error",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }

        // =========================================================
        // INFO ROW
        // =========================================================

        private JPanel createInfoRow(
                        String title,
                        String value) {

                JPanel row = new JPanel(
                                new BorderLayout(
                                                10,
                                                0));

                row.setOpaque(false);

                JLabel left = new JLabel(title);

                left.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                12));

                left.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                JLabel right = new JLabel(
                                safeText(
                                                value,
                                                "—"));

                right.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                12));

                right.setForeground(
                                new Color(
                                                45,
                                                45,
                                                45));

                row.add(
                                left,
                                BorderLayout.WEST);

                row.add(
                                right,
                                BorderLayout.CENTER);

                return row;
        }

        // =========================================================
        // EMPTY MESSAGE
        // =========================================================

        private void showEmptyMessage(
                        String message) {

                JPanel empty = new JPanel();

                empty.setOpaque(false);

                empty.setLayout(
                                new BoxLayout(
                                                empty,
                                                BoxLayout.Y_AXIS));

                empty.setBorder(
                                new EmptyBorder(
                                                70,
                                                20,
                                                70,
                                                20));

                JLabel icon = new JLabel(
                                "🚕",
                                SwingConstants.CENTER);

                icon.setFont(
                                new Font(
                                                "Segoe UI Emoji",
                                                Font.PLAIN,
                                                42));

                icon.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                JLabel label = new JLabel(
                                message,
                                SwingConstants.CENTER);

                label.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                16));

                label.setForeground(
                                new Color(
                                                100,
                                                100,
                                                100));

                label.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                empty.add(icon);

                empty.add(
                                Box.createVerticalStrut(
                                                12));

                empty.add(label);

                requestContainer.add(empty);
        }

        // =========================================================
        // INITIAL
        // =========================================================

        private String getInitial(
                        String name) {

                if (name == null ||
                                name.isBlank()) {

                        return "P";
                }

                return name
                                .substring(
                                                0,
                                                1)
                                .toUpperCase();
        }

        // =========================================================
        // SAFE TEXT
        // =========================================================

        private String safeText(
                        String value,
                        String fallback) {

                if (value == null ||
                                value.isBlank()) {

                        return fallback;
                }

                return value;
        }

        // =========================================================
        // REFRESH
        // =========================================================

        public void refreshRideRequests() {

                loadRideRequests();
        }

        // =========================================================
        // UI REFRESH
        // =========================================================

        private void refreshUI() {

                requestContainer.revalidate();
                requestContainer.repaint();

                scrollPane.revalidate();
                scrollPane.repaint();
        }

        // =========================================================
        // SIMPLE TIMESTAMP HOLDER
        // =========================================================

        private static class TimestampData {

                private final String value;

                TimestampData(String value) {

                        this.value = value == null
                                        ? ""
                                        : value;
                }
        }
}