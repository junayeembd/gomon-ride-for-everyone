package com.gomon.ui.driver.panels;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.gomon.database.DatabaseConnection;
import com.gomon.model.RideSummary;
import com.gomon.model.User;
import com.gomon.session.SessionManager;
import com.gomon.service.DriverRideService;

public class RideHistoryPanel extends JPanel {

    private final DriverRideService rideService = new DriverRideService();

    private JPanel rideContainer;
    private JScrollPane scrollPane;

    private JLabel totalRidesLabel;
    private JLabel totalEarningsLabel;

    public RideHistoryPanel() {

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

        JPanel header = new JPanel(new BorderLayout());

        header.setOpaque(false);

        header.setBorder(
                new EmptyBorder(
                        5,
                        5,
                        15,
                        5));

        JPanel titleBox = new JPanel();

        titleBox.setOpaque(false);

        titleBox.setLayout(
                new BoxLayout(
                        titleBox,
                        BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Ride History");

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
                "View your completed and cancelled rides");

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

        titleBox.add(title);

        titleBox.add(
                Box.createVerticalStrut(4));

        titleBox.add(subtitle);

        header.add(
                titleBox,
                BorderLayout.WEST);

        // =====================================================
        // REFRESH
        // =====================================================

        JButton refreshButton = new JButton("↻ Refresh");

        refreshButton.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        13));

        refreshButton.setFocusPainted(false);

        refreshButton.setBorderPainted(false);

        refreshButton.setBackground(
                new Color(
                        98,
                        71,
                        255));

        refreshButton.setForeground(
                Color.WHITE);

        refreshButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        refreshButton.setPreferredSize(
                new Dimension(
                        110,
                        38));

        refreshButton.addActionListener(
                e -> loadRideHistory());

        header.add(
                refreshButton,
                BorderLayout.EAST);

        add(
                header,
                BorderLayout.NORTH);

        // =====================================================
        // SUMMARY
        // =====================================================

        JPanel summary = new JPanel(
                new GridLayout(
                        1,
                        2,
                        15,
                        0));

        summary.setOpaque(false);

        summary.setBorder(
                new EmptyBorder(
                        0,
                        5,
                        15,
                        5));

        totalRidesLabel = new JLabel("0");

        totalEarningsLabel = new JLabel("৳0");

        summary.add(
                createSummaryCard(
                        "Total Rides",
                        totalRidesLabel,
                        new Color(
                                98,
                                71,
                                255)));

        summary.add(
                createSummaryCard(
                        "Total Earnings",
                        totalEarningsLabel,
                        new Color(
                                34,
                                197,
                                94)));

        // =====================================================
        // RIDE CONTAINER
        // =====================================================

        rideContainer = new JPanel();

        rideContainer.setOpaque(false);

        rideContainer.setLayout(
                new BoxLayout(
                        rideContainer,
                        BoxLayout.Y_AXIS));

        rideContainer.setBorder(
                new EmptyBorder(
                        5,
                        5,
                        20,
                        5));

        scrollPane = new JScrollPane(
                rideContainer);

        scrollPane.setBorder(null);

        scrollPane.setOpaque(false);

        scrollPane.getViewport()
                .setOpaque(false);

        scrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        scrollPane.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        // =====================================================
        // CENTER
        // =====================================================

        JPanel center = new JPanel(
                new BorderLayout());

        center.setOpaque(false);

        center.add(
                summary,
                BorderLayout.NORTH);

        center.add(
                scrollPane,
                BorderLayout.CENTER);

        add(
                center,
                BorderLayout.CENTER);

        // =====================================================
        // LOAD
        // =====================================================

        loadRideHistoryAsync();
    }

    // =========================================================
    // LOAD HISTORY
    // =========================================================

    private void loadRideHistory() {

        if (SwingUtilities.isEventDispatchThread()) {
            loadRideHistoryAsync();
            return;
        }

        rideContainer.removeAll();

        User user = SessionManager.getCurrentUser();

        if (user == null ||
                user.getId() <= 0) {

            showEmptyMessage(
                    "Driver session not found.");

            refreshUI();

            return;
        }

        int driverId = user.getId();

        String sql = "SELECT " +
                "r.id, " +
                "a.full_name, " +
                "a.phone, " +
                "r.pickup_location, " +
                "r.drop_location, " +
                "r.vehicle_type, " +
                "r.estimated_fare, " +
                "r.final_fare, " +
                "r.distance, " +
                "r.ride_status, " +
                "r.requested_at, " +
                "r.completed_at " +
                "FROM rides r " +
                "JOIN account a " +
                "ON r.user_account_id = a.id " +
                "WHERE r.driver_account_id = ? " +
                "ORDER BY r.requested_at DESC";

        int count = 0;

        double totalEarnings = 0;

        try (
                Connection con = DatabaseConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(
                    1,
                    driverId);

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

                    String vehicle = rs.getString(
                            "vehicle_type");

                    double estimatedFare = rs.getDouble(
                            "estimated_fare");

                    double finalFare = rs.getDouble(
                            "final_fare");

                    double distance = rs.getDouble(
                            "distance");

                    String status = rs.getString(
                            "ride_status");

                    String requestedAt = rs.getString(
                            "requested_at");

                    String completedAt = rs.getString(
                            "completed_at");

                    if ("COMPLETED".equalsIgnoreCase(
                            status)) {

                        totalEarnings += finalFare > 0
                                ? finalFare
                                : estimatedFare;
                    }

                    JPanel card = createRideCard(
                            rideId,
                            riderName,
                            phone,
                            pickup,
                            drop,
                            vehicle,
                            estimatedFare,
                            finalFare,
                            distance,
                            status,
                            requestedAt,
                            completedAt);

                    card.setAlignmentX(
                            Component.LEFT_ALIGNMENT);

                    rideContainer.add(card);

                    rideContainer.add(
                            Box.createVerticalStrut(
                                    15));
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            showEmptyMessage(
                    "Unable to load ride history.\n"
                            + e.getMessage());
        }

        totalRidesLabel.setText(
                String.valueOf(count));

        totalEarningsLabel.setText(
                String.format(
                        "৳%.0f",
                        totalEarnings));

        if (count == 0) {

            showEmptyMessage(
                    "No ride history found.");
        }

        refreshUI();
    }

    // =========================================================
    // RIDE CARD
    // =========================================================

    private void loadRideHistoryAsync() {
        User user = SessionManager.getCurrentUser();
        if (user == null || user.getId() <= 0) {
            showEmptyMessage("Driver session not found.");
            refreshUI();
            return;
        }

        rideContainer.removeAll();
        showEmptyMessage("Loading ride history...");
        refreshUI();
        final int driverId = user.getId();

        new SwingWorker<java.util.List<RideSummary>, Void>() {
            @Override
            protected java.util.List<RideSummary> doInBackground() {
                return rideService.getRideHistory(driverId);
            }

            @Override
            protected void done() {
                try {
                    renderRideHistory(get());
                } catch (Exception e) {
                    showEmptyMessage("Unable to load ride history.");
                    refreshUI();
                }
            }
        }.execute();
    }

    private void renderRideHistory(java.util.List<RideSummary> rides) {
        rideContainer.removeAll();
        double totalEarnings = 0;
        for (RideSummary ride : rides) {
            if (ride.isCompleted()) {
                totalEarnings += ride.getFinalFare() > 0
                        ? ride.getFinalFare()
                        : ride.getFare();
            }
            JPanel card = createRideCard(
                    ride.getId(),
                    ride.getPassengerName(),
                    ride.getPassengerPhone(),
                    ride.getPickupLocation(),
                    ride.getDropLocation(),
                    ride.getVehicleType(),
                    ride.getFare(),
                    ride.getFinalFare(),
                    ride.getDistance(),
                    ride.getRideStatus(),
                    ride.getRequestedAt() == null ? "" : ride.getRequestedAt().toString(),
                    ride.getCompletedAt() == null ? "" : ride.getCompletedAt().toString());
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            rideContainer.add(card);
            rideContainer.add(Box.createVerticalStrut(15));
        }
        totalRidesLabel.setText(String.valueOf(rides.size()));
        totalEarningsLabel.setText(String.format("৳%.0f", totalEarnings));
        if (rides.isEmpty()) {
            showEmptyMessage("No completed or cancelled rides found.");
        }
        refreshUI();
    }

    private JPanel createRideCard(
            int rideId,
            String riderName,
            String phone,
            String pickup,
            String drop,
            String vehicle,
            double estimatedFare,
            double finalFare,
            double distance,
            String status,
            String requestedAt,
            String completedAt) {

        JPanel card = new JPanel(
                new BorderLayout());

        card.setBackground(
                Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        230,
                                        235,
                                        242),
                                1,
                                true),
                        new EmptyBorder(
                                16,
                                18,
                                16,
                                18)));

        card.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        220));

        // =====================================================
        // TOP
        // =====================================================

        JPanel top = new JPanel(
                new BorderLayout(
                        12,
                        0));

        top.setOpaque(false);

        JLabel avatar = new JLabel(
                getInitial(
                        riderName),
                SwingConstants.CENTER);

        avatar.setPreferredSize(
                new Dimension(
                        50,
                        50));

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
                        19));

        top.add(
                avatar,
                BorderLayout.WEST);

        JPanel passenger = new JPanel();

        passenger.setOpaque(false);

        passenger.setLayout(
                new BoxLayout(
                        passenger,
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

        passenger.add(name);

        passenger.add(
                Box.createVerticalStrut(4));

        passenger.add(phoneLabel);

        top.add(
                passenger,
                BorderLayout.CENTER);

        // =====================================================
        // STATUS
        // =====================================================

        JLabel statusLabel = new JLabel(
                formatStatus(
                        status),
                SwingConstants.CENTER);

        statusLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12));

        statusLabel.setOpaque(true);

        statusLabel.setBorder(
                new EmptyBorder(
                        6,
                        10,
                        6,
                        10));

        if ("COMPLETED".equalsIgnoreCase(
                status)) {

            statusLabel.setBackground(
                    new Color(
                            220,
                            252,
                            231));

            statusLabel.setForeground(
                    new Color(
                            22,
                            101,
                            52));

        } else if ("CANCELLED".equalsIgnoreCase(
                status)) {

            statusLabel.setBackground(
                    new Color(
                            254,
                            226,
                            226));

            statusLabel.setForeground(
                    new Color(
                            153,
                            27,
                            27));

        } else {

            statusLabel.setBackground(
                    new Color(
                            239,
                            246,
                            255));

            statusLabel.setForeground(
                    new Color(
                            30,
                            64,
                            175));
        }

        top.add(
                statusLabel,
                BorderLayout.EAST);

        // =====================================================
        // DETAILS
        // =====================================================

        JPanel details = new JPanel();

        details.setOpaque(false);

        details.setBorder(
                new EmptyBorder(
                        14,
                        62,
                        8,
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
                        "🚗 Vehicle",
                        vehicle));

        details.add(
                Box.createVerticalStrut(
                        6));

        double fare = finalFare > 0
                ? finalFare
                : estimatedFare;

        details.add(
                createInfoRow(
                        "💰 Fare",
                        String.format(
                                "৳%.0f",
                                fare)));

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
                        62,
                        0,
                        0));

        String dateText = completedAt != null &&
                !completedAt.isBlank()
                        ? completedAt
                        : requestedAt;

        JLabel date = new JLabel(
                safeText(
                        dateText,
                        ""));

        date.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        11));

        date.setForeground(
                new Color(
                        145,
                        145,
                        145));

        bottom.add(
                date,
                BorderLayout.WEST);

        JButton view = new JButton("View");

        view.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12));

        view.setFocusPainted(false);

        view.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        view.setPreferredSize(
                new Dimension(
                        80,
                        34));

        view.addActionListener(
                e -> showRideDetails(
                        rideId));

        bottom.add(
                view,
                BorderLayout.EAST);

        // =====================================================
        // CENTER
        // =====================================================

        JPanel center = new JPanel(
                new BorderLayout());

        center.setOpaque(false);

        center.add(
                top,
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
    // SUMMARY CARD
    // =========================================================

    private JPanel createSummaryCard(
            String title,
            JLabel value,
            Color color) {

        JPanel card = new JPanel(
                new BorderLayout());

        card.setBackground(
                Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        232,
                                        235,
                                        240),
                                1,
                                true),
                        new EmptyBorder(
                                14,
                                18,
                                14,
                                18)));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        13));

        titleLabel.setForeground(
                new Color(
                        120,
                        120,
                        120));

        value.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        21));

        value.setForeground(color);

        card.add(
                titleLabel,
                BorderLayout.NORTH);

        card.add(
                value,
                BorderLayout.CENTER);

        return card;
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
    // VIEW DETAILS
    // =========================================================

    private void showRideDetails(
            int rideId) {

        if (SwingUtilities.isEventDispatchThread()) {
            User currentUser = SessionManager.getCurrentUser();
            if (currentUser == null || currentUser.getId() <= 0) {
                return;
            }
            final int driverId = currentUser.getId();
            new SwingWorker<RideSummary, Void>() {
                @Override
                protected RideSummary doInBackground() {
                    return rideService.getRideById(rideId, driverId);
                }

                @Override
                protected void done() {
                    try {
                        RideSummary ride = get();
                        if (ride == null) {
                            JOptionPane.showMessageDialog(
                                    RideHistoryPanel.this,
                                    "Ride not found.",
                                    "Ride Details",
                                    JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        String message = "Passenger: "
                                + safeText(ride.getPassengerName(), "Passenger")
                                + "\nPhone: "
                                + safeText(ride.getPassengerPhone(), "Unavailable")
                                + "\n\nPickup: "
                                + safeText(ride.getPickupLocation(), "—")
                                + "\nDrop: "
                                + safeText(ride.getDropLocation(), "—")
                                + "\nVehicle: "
                                + safeText(ride.getVehicleType(), "—")
                                + "\nFare: ৳"
                                + String.format("%.0f", ride.getFare())
                                + "\nDistance: "
                                + String.format("%.1f km", ride.getDistance())
                                + "\nStatus: "
                                + safeText(ride.getRideStatus(), "—");
                        JOptionPane.showMessageDialog(
                                RideHistoryPanel.this,
                                message,
                                "Ride Details",
                                JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(
                                RideHistoryPanel.this,
                                "Unable to load ride details.",
                                "Database Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
            return;
        }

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
                "r.requested_at, " +
                "r.completed_at " +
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

                    double finalFare = rs.getDouble(
                            "final_fare");

                    double estimatedFare = rs.getDouble(
                            "estimated_fare");

                    double fare = finalFare > 0
                            ? finalFare
                            : estimatedFare;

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
                            + "Fare: ৳"
                            + String.format(
                                    "%.0f",
                                    fare)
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
    // EMPTY STATE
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
                        60,
                        20,
                        60,
                        20));

        JLabel icon = new JLabel(
                "🚕",
                SwingConstants.CENTER);

        icon.setFont(
                new Font(
                        "Segoe UI Emoji",
                        Font.PLAIN,
                        40));

        icon.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(
                message,
                SwingConstants.CENTER);

        label.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        15));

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
                        10));

        empty.add(label);

        rideContainer.add(empty);
    }

    // =========================================================
    // REFRESH
    // =========================================================

    public void refreshRideHistory() {
        loadRideHistoryAsync();
    }

    private void refreshUI() {

        rideContainer.revalidate();
        rideContainer.repaint();

        scrollPane.revalidate();
        scrollPane.repaint();
    }

    // =========================================================
    // HELPERS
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

    private String safeText(
            String value,
            String fallback) {

        if (value == null ||
                value.isBlank()) {

            return fallback;
        }

        return value;
    }

    private String formatStatus(
            String status) {

        if (status == null ||
                status.isBlank()) {

            return "UNKNOWN";
        }

        return status
                .replace(
                        "_",
                        " ")
                .toUpperCase();
    }
}
