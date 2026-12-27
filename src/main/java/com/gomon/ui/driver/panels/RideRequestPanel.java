package com.gomon.ui.driver.panels;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.gomon.model.RideSummary;
import com.gomon.model.User;
import com.gomon.session.SessionManager;
import com.gomon.service.DriverRideService;
import com.gomon.ui.components.ShadowCard;

public class RideRequestPanel extends JPanel {

        // =========================================================
        // MAIN CONTAINER
        // =========================================================

        private JPanel requestContainer;
        private JScrollPane scrollPane;
        private final DriverRideService rideService = new DriverRideService();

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

                User currentUser = SessionManager.getCurrentUser();

                if (currentUser == null ||
                                currentUser.getId() <= 0) {

                        showEmptyMessage(
                                        "Driver session not found.");

                        refreshUI();

                        return;
                }

                int driverId = currentUser.getId();

                requestContainer.removeAll();
                showEmptyMessage("Loading ride requests...");
                refreshUI();

                new SwingWorker<java.util.List<RideSummary>, Void>() {
                        @Override
                        protected java.util.List<RideSummary> doInBackground() {
                                return rideService.getAvailableRideRequests(driverId);
                        }

                        @Override
                        protected void done() {
                                try {
                                        renderRideRequests(get());
                                } catch (Exception e) {
                                        showEmptyMessage("Unable to load ride requests.");
                                        refreshUI();
                                }
                        }
                }.execute();
        }

        private void renderRideRequests(java.util.List<RideSummary> rides) {
                requestContainer.removeAll();
                if (rides.isEmpty()) {
                        showEmptyMessage("No ride requests available for your vehicle.");
                } else {
                        for (RideSummary ride : rides) {
                                JPanel card = createRequestCard(
                                                ride.getId(),
                                                ride.getPassengerName(),
                                                ride.getPassengerPhone(),
                                                ride.getPickupLocation(),
                                                ride.getDropLocation(),
                                                ride.getVehicleType(),
                                                ride.getFare(),
                                                ride.getFinalFare(),
                                                ride.getDistance(),
                                                ride.getRequestedAt() == null
                                                                ? ""
                                                                : ride.getRequestedAt().toString());
                                card.setAlignmentX(Component.LEFT_ALIGNMENT);
                                requestContainer.add(card);
                                requestContainer.add(Box.createVerticalStrut(15));
                        }
                }
                refreshUI();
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

                acceptButton.setEnabled(false);
                viewButton.setEnabled(false);

                new SwingWorker<DriverRideService.ActionResult, Void>() {
                        @Override
                        protected DriverRideService.ActionResult doInBackground() {
                                return rideService.acceptRide(rideId, driverId);
                        }

                        @Override
                        protected void done() {
                                try {
                                        DriverRideService.ActionResult result = get();
                                        JOptionPane.showMessageDialog(
                                                        RideRequestPanel.this,
                                                        result.getMessage(),
                                                        result.isSuccess() ? "Ride Accepted" : "Ride Request",
                                                        result.isSuccess()
                                                                        ? JOptionPane.INFORMATION_MESSAGE
                                                                        : JOptionPane.WARNING_MESSAGE);
                                        loadRideRequests();
                                } catch (Exception e) {
                                        acceptButton.setEnabled(true);
                                        viewButton.setEnabled(true);
                                        JOptionPane.showMessageDialog(
                                                        RideRequestPanel.this,
                                                        "Unable to accept ride. Please try again.",
                                                        "Database Error",
                                                        JOptionPane.ERROR_MESSAGE);
                                }
                        }
                }.execute();
        }

        // =========================================================
        // VIEW RIDE DETAILS
        // =========================================================

        private void showRideDetails(
                        int rideId) {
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
                                                                RideRequestPanel.this,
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
                                                        + "\nEstimated Fare: ৳"
                                                        + String.format("%.0f", ride.getFare())
                                                        + "\nDistance: "
                                                        + String.format("%.1f km", ride.getDistance())
                                                        + "\nStatus: "
                                                        + safeText(ride.getRideStatus(), "—");
                                        JOptionPane.showMessageDialog(
                                                        RideRequestPanel.this,
                                                        message,
                                                        "Ride Details",
                                                        JOptionPane.INFORMATION_MESSAGE);
                                } catch (Exception e) {
                                        JOptionPane.showMessageDialog(
                                                        RideRequestPanel.this,
                                                        "Unable to load ride details.",
                                                        "Database Error",
                                                        JOptionPane.ERROR_MESSAGE);
                                }
                        }
                }.execute();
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
