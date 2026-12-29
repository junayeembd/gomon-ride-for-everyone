package com.gomon.ui.user.panels;

import com.gomon.dao.RideDAO;
import com.gomon.model.RideSummary;
import com.gomon.model.User;
import com.gomon.session.SessionManager;
import com.gomon.ui.components.RoundedButton;
import com.gomon.ui.components.ShadowCard;
import com.gomon.ui.communication.ChatPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MyRidesPanel extends JPanel {

        private final RideDAO rideDAO = new RideDAO();

        private JPanel contentPanel;

        private JLabel activeStatusLabel;

        private JLabel activeRideIdLabel;

        private JLabel activePickupLabel;

        private JLabel activeDestinationLabel;

        private JLabel activeVehicleLabel;

        private JLabel activeFareLabel;

        private JLabel activeTimeLabel;

        private RoundedButton cancelButton;

        private RoundedButton refreshButton;

        private RideSummary activeRide;

        private ChatPanel chatPanel;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public MyRidesPanel() {

                setLayout(
                                new BorderLayout());

                setBackground(
                                new Color(
                                                247,
                                                249,
                                                252));

                setBorder(
                                new EmptyBorder(
                                                20,
                                                25,
                                                20,
                                                25));

                createUI();

                loadRides();
        }

        // =========================================================
        // CREATE UI
        // =========================================================

        private void createUI() {

                // =====================================================
                // HEADER
                // =====================================================

                JPanel header = new JPanel(
                                new BorderLayout());

                header.setOpaque(false);

                JPanel titlePanel = new JPanel();

                titlePanel.setOpaque(false);

                titlePanel.setLayout(
                                new BoxLayout(
                                                titlePanel,
                                                BoxLayout.Y_AXIS));

                JLabel title = new JLabel(
                                "My Rides");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                28));

                JLabel subtitle = new JLabel(
                                "View and manage your rides");

                subtitle.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                14));

                subtitle.setForeground(
                                new Color(
                                                110,
                                                110,
                                                110));

                titlePanel.add(
                                title);

                titlePanel.add(
                                Box.createVerticalStrut(
                                                5));

                titlePanel.add(
                                subtitle);

                refreshButton = new RoundedButton(
                                "Refresh");

                refreshButton.setPreferredSize(
                                new Dimension(
                                                110,
                                                40));

                refreshButton.addActionListener(
                                e -> loadRides());

                header.add(
                                titlePanel,
                                BorderLayout.WEST);

                header.add(
                                refreshButton,
                                BorderLayout.EAST);

                add(
                                header,
                                BorderLayout.NORTH);

                // =====================================================
                // CONTENT
                // =====================================================

                contentPanel = new JPanel();

                contentPanel.setOpaque(false);

                contentPanel.setLayout(
                                new BoxLayout(
                                                contentPanel,
                                                BoxLayout.Y_AXIS));

                JScrollPane scrollPane = new JScrollPane(
                                contentPanel);

                scrollPane.setBorder(null);

                scrollPane.setOpaque(false);

                scrollPane.getViewport()
                                .setOpaque(false);

                scrollPane.getVerticalScrollBar()
                                .setUnitIncrement(
                                                16);

                add(
                                scrollPane,
                                BorderLayout.CENTER);
        }

        // =========================================================
        // LOAD RIDES
        // =========================================================

        public void loadRides() {

                User user = SessionManager.getCurrentUser();

                if (user == null || user.getId() <= 0) {

                        showLoginRequired();
                        return;
                }

                contentPanel.removeAll();

                JLabel loading = new JLabel(
                                "Loading active ride...");

                loading.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                15));

                loading.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                contentPanel.add(
                                Box.createVerticalStrut(30));

                contentPanel.add(loading);

                contentPanel.revalidate();
                contentPanel.repaint();

                int userId = user.getId();

                new SwingWorker<RideSummary, Void>() {

                        @Override
                        protected RideSummary doInBackground() {

                                return rideDAO.getActiveRide(userId);
                        }

                        @Override
                        protected void done() {

                                try {

                                        RideSummary activeRide = get();

                                        displayActiveRide(activeRide);

                                } catch (Exception e) {

                                        e.printStackTrace();

                                        showError(
                                                        "Unable to load active ride.");
                                }
                        }

                }.execute();
        }

        // =========================================================
        // DISPLAY RIDES
        // =========================================================

        private void displayActiveRide(RideSummary active) {

                contentPanel.removeAll();

                activeRide = active;

                // =====================================================
                // ACTIVE RIDE
                // =====================================================

                if (active != null) {

                        contentPanel.add(
                                        createActiveRideCard(active));

                        chatPanel = new ChatPanel();
                        chatPanel.setRide(active);
                        contentPanel.add(Box.createVerticalStrut(16));
                        contentPanel.add(chatPanel);

                } else {

                        chatPanel = null;

                        contentPanel.add(
                                        createEmptyActiveRidePanel());
                }

                contentPanel.revalidate();
                contentPanel.repaint();
        }

        private JPanel createEmptyActiveRidePanel() {

                JPanel panel = new JPanel();

                panel.setOpaque(false);

                panel.setBorder(
                                new EmptyBorder(
                                                60,
                                                30,
                                                60,
                                                30));

                panel.setLayout(
                                new BoxLayout(
                                                panel,
                                                BoxLayout.Y_AXIS));

                JLabel title = new JLabel(
                                "No Active Ride");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                22));

                title.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                JLabel message = new JLabel(
                                "You don't have any active ride right now.");

                message.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                15));

                message.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                message.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                panel.add(title);

                panel.add(
                                Box.createVerticalStrut(10));

                panel.add(message);

                return panel;
        }

        // =========================================================
        // ACTIVE RIDE CARD
        // =========================================================

        private JPanel createActiveRideCard(
                        RideSummary ride) {

                ShadowCard card = new ShadowCard();

                card.setLayout(
                                new BorderLayout(
                                                15,
                                                15));

                card.setBorder(
                                new EmptyBorder(
                                                20,
                                                20,
                                                20,
                                                20));

                card.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                // =====================================================
                // TOP
                // =====================================================

                JPanel top = new JPanel(
                                new BorderLayout());

                top.setOpaque(false);

                JPanel titlePanel = new JPanel();

                titlePanel.setOpaque(false);

                titlePanel.setLayout(
                                new BoxLayout(
                                                titlePanel,
                                                BoxLayout.Y_AXIS));

                JLabel title = new JLabel(
                                "Active Ride");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                20));

                activeRideIdLabel = new JLabel(
                                "Ride #"
                                                + ride.getId());

                activeRideIdLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                activeRideIdLabel.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                titlePanel.add(
                                title);

                titlePanel.add(
                                Box.createVerticalStrut(
                                                3));

                titlePanel.add(
                                activeRideIdLabel);

                activeStatusLabel = createStatusLabel(
                                ride.getRideStatus());

                top.add(
                                titlePanel,
                                BorderLayout.WEST);

                top.add(
                                activeStatusLabel,
                                BorderLayout.EAST);

                card.add(
                                top,
                                BorderLayout.NORTH);

                // =====================================================
                // DETAILS
                // =====================================================

                JPanel details = new JPanel(
                                new GridLayout(
                                                2,
                                                3,
                                                15,
                                                15));

                details.setOpaque(false);

                activePickupLabel = createDetail(
                                details,
                                "Pickup",
                                ride.getPickupLocation());

                activeDestinationLabel = createDetail(
                                details,
                                "Destination",
                                ride.getDropLocation());

                activeVehicleLabel = createDetail(
                                details,
                                "Vehicle",
                                ride.getVehicleType());

                activeFareLabel = createDetail(
                                details,
                                "Fare",
                                formatFare(
                                                ride.getFare()));

                activeTimeLabel = createDetail(
                                details,
                                "Requested",
                                formatDate(
                                                ride.getRequestedAt()));

                card.add(
                                details,
                                BorderLayout.CENTER);

                // =====================================================
                // BOTTOM
                // =====================================================

                JPanel bottom = new JPanel(
                                new FlowLayout(
                                                FlowLayout.RIGHT,
                                                0,
                                                0));

                bottom.setOpaque(false);

                cancelButton = new RoundedButton(
                                "Cancel Ride");

                cancelButton.setPreferredSize(
                                new Dimension(
                                                140,
                                                42));

                cancelButton.addActionListener(
                                e -> cancelActiveRide());

                boolean canCancel = isCancelable(
                                ride.getRideStatus());

                cancelButton.setEnabled(
                                canCancel);

                bottom.add(
                                cancelButton);

                card.add(
                                bottom,
                                BorderLayout.SOUTH);

                return card;
        }

        // =========================================================
        // NORMAL RIDE CARD
        // =========================================================

        private JPanel createRideCard(
                        RideSummary ride) {

                ShadowCard card = new ShadowCard();

                card.setLayout(
                                new BorderLayout(
                                                15,
                                                10));

                card.setBorder(
                                new EmptyBorder(
                                                15,
                                                18,
                                                15,
                                                18));

                card.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                // =====================================================
                // LEFT
                // =====================================================

                JPanel left = new JPanel();

                left.setOpaque(false);

                left.setLayout(
                                new BoxLayout(
                                                left,
                                                BoxLayout.Y_AXIS));

                JLabel rideId = new JLabel(
                                "Ride #"
                                                + ride.getId());

                rideId.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                16));

                JLabel route = new JLabel(
                                safe(
                                                ride.getPickupLocation())
                                                + "  →  "
                                                + safe(
                                                                ride.getDropLocation()));

                route.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                14));

                JLabel vehicle = new JLabel(
                                safe(
                                                ride.getVehicleType())
                                                + "  •  "
                                                + formatFare(
                                                                ride.getFare()));

                vehicle.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                vehicle.setForeground(
                                new Color(
                                                110,
                                                110,
                                                110));

                left.add(
                                rideId);

                left.add(
                                Box.createVerticalStrut(
                                                5));

                left.add(
                                route);

                left.add(
                                Box.createVerticalStrut(
                                                4));

                left.add(
                                vehicle);

                // =====================================================
                // RIGHT
                // =====================================================

                JPanel right = new JPanel();

                right.setOpaque(false);

                right.setLayout(
                                new BoxLayout(
                                                right,
                                                BoxLayout.Y_AXIS));

                JLabel status = createStatusLabel(
                                ride.getRideStatus());

                status.setAlignmentX(
                                Component.RIGHT_ALIGNMENT);

                JLabel date = new JLabel(
                                formatDate(
                                                ride.getRequestedAt()));

                date.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                12));

                date.setForeground(
                                new Color(
                                                130,
                                                130,
                                                130));

                date.setAlignmentX(
                                Component.RIGHT_ALIGNMENT);

                right.add(
                                status);

                right.add(
                                Box.createVerticalStrut(
                                                7));

                right.add(
                                date);

                card.add(
                                left,
                                BorderLayout.CENTER);

                card.add(
                                right,
                                BorderLayout.EAST);

                return card;
        }

        // =========================================================
        // DETAIL
        // =========================================================

        private JLabel createDetail(
                        JPanel parent,
                        String title,
                        String value) {

                JPanel panel = new JPanel();

                panel.setOpaque(false);

                panel.setLayout(
                                new BoxLayout(
                                                panel,
                                                BoxLayout.Y_AXIS));

                JLabel titleLabel = new JLabel(
                                title);

                titleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                12));

                titleLabel.setForeground(
                                new Color(
                                                125,
                                                125,
                                                125));

                JLabel valueLabel = new JLabel(
                                safe(
                                                value));

                valueLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                14));

                panel.add(
                                titleLabel);

                panel.add(
                                Box.createVerticalStrut(
                                                4));

                panel.add(
                                valueLabel);

                parent.add(
                                panel);

                return valueLabel;
        }

        // =========================================================
        // EMPTY PANEL
        // =========================================================

        private JPanel createEmptyPanel() {

                JPanel panel = new JPanel();

                panel.setOpaque(false);

                panel.setBorder(
                                new EmptyBorder(
                                                35,
                                                20,
                                                35,
                                                20));

                panel.setLayout(
                                new BoxLayout(
                                                panel,
                                                BoxLayout.Y_AXIS));

                JLabel title = new JLabel(
                                "No rides yet");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                18));

                title.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                JLabel subtitle = new JLabel(
                                "Your booked rides will appear here.");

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

                subtitle.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                panel.add(
                                title);

                panel.add(
                                Box.createVerticalStrut(
                                                6));

                panel.add(
                                subtitle);

                return panel;
        }

        // =========================================================
        // CANCEL ACTIVE RIDE
        // =========================================================

        private void cancelActiveRide() {

                if (activeRide == null) {

                        return;
                }

                User user = SessionManager.getCurrentUser();

                if (user == null) {

                        showLoginRequired();

                        return;
                }

                int choice = JOptionPane.showConfirmDialog(

                                this,

                                "Are you sure you want to cancel "
                                                + "Ride #"
                                                + activeRide.getId()
                                                + "?",

                                "Cancel Ride",

                                JOptionPane.YES_NO_OPTION,

                                JOptionPane.WARNING_MESSAGE);

                if (choice != JOptionPane.YES_OPTION) {

                        return;
                }

                cancelButton.setEnabled(
                                false);

                cancelButton.setText(
                                "Cancelling...");

                int rideId = activeRide.getId();

                int userId = user.getId();

                new SwingWorker<Boolean, Void>() {

                        @Override
                        protected Boolean doInBackground() {

                                return rideDAO.cancelRide(
                                                rideId,
                                                userId);
                        }

                        @Override
                        protected void done() {

                                try {

                                        boolean success = get();

                                        if (success) {

                                                JOptionPane.showMessageDialog(
                                                                MyRidesPanel.this,

                                                                "Ride #"
                                                                                + rideId
                                                                                + " has been cancelled.",

                                                                "Ride Cancelled",

                                                                JOptionPane.INFORMATION_MESSAGE);

                                                loadRides();

                                                refreshParentDashboard();

                                        } else {

                                                JOptionPane.showMessageDialog(
                                                                MyRidesPanel.this,

                                                                "Unable to cancel this ride.\n"
                                                                                + "The ride may already have "
                                                                                + "changed status.",

                                                                "Cancellation Failed",

                                                                JOptionPane.WARNING_MESSAGE);

                                                cancelButton.setEnabled(
                                                                true);

                                                cancelButton.setText(
                                                                "Cancel Ride");
                                        }

                                } catch (Exception ex) {

                                        ex.printStackTrace();

                                        JOptionPane.showMessageDialog(
                                                        MyRidesPanel.this,

                                                        "An error occurred while cancelling "
                                                                        + "the ride.",

                                                        "Error",

                                                        JOptionPane.ERROR_MESSAGE);

                                        cancelButton.setEnabled(
                                                        true);

                                        cancelButton.setText(
                                                        "Cancel Ride");
                                }
                        }

                }.execute();
        }

        // =========================================================
        // STATUS LABEL
        // =========================================================

        private JLabel createStatusLabel(
                        String status) {

                String text = formatStatus(
                                status);

                JLabel label = new JLabel(
                                text);

                label.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                12));

                label.setBorder(
                                new EmptyBorder(
                                                6,
                                                10,
                                                6,
                                                10));

                return label;
        }

        // =========================================================
        // STATUS TEXT
        // =========================================================

        private String formatStatus(
                        String status) {

                if (status == null
                                ||
                                status.isBlank()) {

                        return "UNKNOWN";
                }

                String formatted = status
                                .replace(
                                                "_",
                                                " ")
                                .toLowerCase();

                String[] words = formatted.split(
                                " ");

                StringBuilder result = new StringBuilder();

                for (String word : words) {

                        if (word.isEmpty()) {

                                continue;
                        }

                        result.append(
                                        Character.toUpperCase(
                                                        word.charAt(0)));

                        if (word.length() > 1) {

                                result.append(
                                                word.substring(
                                                                1));
                        }

                        result.append(
                                        " ");
                }

                return result
                                .toString()
                                .trim();
        }

        // =========================================================
        // CANCEL CHECK
        // =========================================================

        private boolean isCancelable(
                        String status) {

                if (status == null) {

                        return false;
                }

                return status.equalsIgnoreCase(
                                "REQUESTED")
                                ||
                                status.equalsIgnoreCase(
                                                "ACCEPTED")
                                ||
                                status.equalsIgnoreCase(
                                                "DRIVER_ON_WAY");
        }

        // =========================================================
        // FORMAT FARE
        // =========================================================

        private String formatFare(
                        double fare) {

                return String.format(
                                "৳%.2f",
                                fare);
        }

        // =========================================================
        // FORMAT DATE
        // =========================================================

        private String formatDate(
                        LocalDateTime dateTime) {

                if (dateTime == null) {

                        return "—";
                }

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                                "dd MMM yyyy, hh:mm a");

                return dateTime.format(
                                formatter);
        }

        // =========================================================
        // SAFE STRING
        // =========================================================

        private String safe(
                        String value) {

                if (value == null
                                ||
                                value.isBlank()) {

                        return "—";
                }

                return value;
        }

        // =========================================================
        // LOGIN REQUIRED
        // =========================================================

        private void showLoginRequired() {

                contentPanel.removeAll();

                JLabel title = new JLabel(
                                "Please login to view your rides.");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                17));

                title.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                contentPanel.add(
                                Box.createVerticalStrut(
                                                50));

                contentPanel.add(
                                title);

                contentPanel.revalidate();

                contentPanel.repaint();
        }

        // =========================================================
        // ERROR
        // =========================================================

        private void showError(
                        String message) {

                contentPanel.removeAll();

                JLabel label = new JLabel(
                                message);

                label.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                15));

                label.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                contentPanel.add(
                                Box.createVerticalStrut(
                                                50));

                contentPanel.add(
                                label);

                contentPanel.revalidate();

                contentPanel.repaint();
        }

        // =========================================================
        // REFRESH
        // =========================================================

    public void refresh() {

        loadRides();
    }

    private void refreshParentDashboard() {

        java.awt.Window window = SwingUtilities.getWindowAncestor(this);

        if (window instanceof com.gomon.ui.user.UserDashboard userDashboard) {
            userDashboard.refreshDashboardData();
        }
    }

        // =========================================================
        // INTERNAL DATA CLASS
        // =========================================================

}
