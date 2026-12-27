package com.gomon.ui.user.panels;

import java.awt.*;
import java.awt.event.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.gomon.model.RideSummary;
import com.gomon.ui.components.ShadowCard;

public class RecentRidePanel extends ShadowCard {

        private final JPanel list;
        private final JLabel emptyLabel;

        // Action supplied by UserDashboard
        private Runnable viewAllAction;

        private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(
                        "dd MMM yyyy • hh:mm a");

        // =========================================================
        // SIZE
        // =========================================================

        private static final int PANEL_WIDTH = 390;
        private static final int PANEL_HEIGHT = 220;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public RecentRidePanel() {

                setLayout(new BorderLayout());

                setCardColor(Color.WHITE);

                // -----------------------------------------------------
                // Fixed / controlled height
                // -----------------------------------------------------

                setPreferredSize(
                                new Dimension(
                                                PANEL_WIDTH,
                                                PANEL_HEIGHT));

                setMinimumSize(
                                new Dimension(
                                                280,
                                                PANEL_HEIGHT));

                setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                PANEL_HEIGHT));

                setAlignmentY(
                                Component.TOP_ALIGNMENT);

                // =====================================================
                // ROOT
                // =====================================================

                JPanel root = new JPanel(
                                new BorderLayout(
                                                0,
                                                10));

                root.setOpaque(false);

                root.setBorder(
                                new EmptyBorder(
                                                16,
                                                16,
                                                16,
                                                16));

                // =====================================================
                // HEADER
                // =====================================================

                JPanel header = new JPanel(
                                new BorderLayout());

                header.setOpaque(false);

                // -----------------------------------------------------
                // Title
                // -----------------------------------------------------

                JLabel title = new JLabel(
                                "Recent Rides");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                20));

                title.setForeground(
                                new Color(
                                                35,
                                                35,
                                                35));

                // -----------------------------------------------------
                // View All
                // -----------------------------------------------------

                JLabel viewAll = new JLabel(
                                "View All");

                viewAll.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                12));

                viewAll.setForeground(
                                new Color(
                                                98,
                                                71,
                                                255));

                viewAll.setCursor(
                                Cursor.getPredefinedCursor(
                                                Cursor.HAND_CURSOR));

                // =====================================================
                // VIEW ALL CLICK
                // =====================================================

                viewAll.addMouseListener(
                                new MouseAdapter() {

                                        @Override
                                        public void mouseEntered(
                                                        MouseEvent e) {

                                                viewAll.setForeground(
                                                                new Color(
                                                                                70,
                                                                                45,
                                                                                220));
                                        }

                                        @Override
                                        public void mouseExited(
                                                        MouseEvent e) {

                                                viewAll.setForeground(
                                                                new Color(
                                                                                98,
                                                                                71,
                                                                                255));
                                        }

                                        @Override
                                        public void mouseClicked(
                                                        MouseEvent e) {

                                                if (viewAllAction != null) {

                                                        viewAllAction.run();
                                                }
                                        }
                                });

                header.add(
                                title,
                                BorderLayout.WEST);

                header.add(
                                viewAll,
                                BorderLayout.EAST);

                // =====================================================
                // RIDE LIST
                // =====================================================

                list = new JPanel();

                list.setOpaque(false);

                list.setLayout(
                                new BoxLayout(
                                                list,
                                                BoxLayout.Y_AXIS));

                list.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                // =====================================================
                // EMPTY LABEL
                // =====================================================

                emptyLabel = new JLabel(
                                "No rides found yet.");

                emptyLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                emptyLabel.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                emptyLabel.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                // =====================================================
                // ADD
                // =====================================================

                root.add(
                                header,
                                BorderLayout.NORTH);

                root.add(
                                list,
                                BorderLayout.CENTER);

                add(
                                root,
                                BorderLayout.CENTER);

                // =====================================================
                // INITIAL STATE
                // =====================================================

                showEmpty();
        }

        // =========================================================
        // VIEW ALL ACTION
        // =========================================================

        public void setViewAllAction(
                        Runnable action) {

                this.viewAllAction = action;
        }

        // =========================================================
        // EMPTY STATE
        // =========================================================

        private void showEmpty() {

                list.removeAll();

                list.add(
                                emptyLabel);

                list.revalidate();
                list.repaint();
        }

        // =========================================================
        // UPDATE RIDES
        // =========================================================

        public void updateRides(
                        List<RideSummary> rides) {

                list.removeAll();

                if (rides == null ||
                                rides.isEmpty()) {

                        showEmpty();

                        return;
                }

                // -----------------------------------------------------
                // Dashboard shows maximum 3 recent rides
                // -----------------------------------------------------

                int count = Math.min(
                                rides.size(),
                                3);

                for (int i = 0; i < count; i++) {

                        JPanel rideCard = createRide(
                                        rides.get(i));

                        rideCard.setAlignmentX(
                                        Component.LEFT_ALIGNMENT);

                        list.add(
                                        rideCard);

                        if (i < count - 1) {

                                list.add(
                                                Box.createVerticalStrut(
                                                                6));
                        }
                }

                list.revalidate();
                list.repaint();
        }

        // =========================================================
        // CREATE RIDE CARD
        // =========================================================

        private JPanel createRide(
                        RideSummary ride) {

                JPanel panel = new JPanel(
                                new BorderLayout(
                                                10,
                                                0));

                panel.setOpaque(true);

                panel.setBackground(
                                new Color(
                                                247,
                                                249,
                                                252));

                // -----------------------------------------------------
                // Fixed ride card height
                // -----------------------------------------------------

                Dimension cardSize = new Dimension(
                                PANEL_WIDTH - 32,
                                68);

                panel.setPreferredSize(
                                cardSize);

                panel.setMinimumSize(
                                cardSize);

                panel.setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                68));

                panel.setBorder(
                                BorderFactory.createCompoundBorder(

                                                BorderFactory.createLineBorder(
                                                                new Color(
                                                                                230,
                                                                                235,
                                                                                242),
                                                                1,
                                                                true),

                                                new EmptyBorder(
                                                                7,
                                                                10,
                                                                7,
                                                                10)));

                panel.setCursor(
                                Cursor.getPredefinedCursor(
                                                Cursor.HAND_CURSOR));

                // =====================================================
                // VEHICLE ICON
                // =====================================================

                JLabel iconLabel = new JLabel(
                                vehicleIcon(
                                                ride.getVehicleType()));

                iconLabel.setFont(
                                new Font(
                                                "Segoe UI Emoji",
                                                Font.PLAIN,
                                                23));

                iconLabel.setHorizontalAlignment(
                                SwingConstants.CENTER);

                iconLabel.setPreferredSize(
                                new Dimension(
                                                40,
                                                45));

                // =====================================================
                // CENTER
                // =====================================================

                JPanel center = new JPanel();

                center.setOpaque(false);

                center.setLayout(
                                new BoxLayout(
                                                center,
                                                BoxLayout.Y_AXIS));

                // -----------------------------------------------------
                // Pickup
                // -----------------------------------------------------

                String pickup = ride.getPickupLocation();

                if (pickup == null ||
                                pickup.isBlank()) {

                        pickup = "Unknown";
                }

                // -----------------------------------------------------
                // Destination
                // -----------------------------------------------------

                String drop = ride.getDropLocation();

                if (drop == null ||
                                drop.isBlank()) {

                        drop = "Unknown";
                }

                JLabel route = new JLabel(
                                pickup +
                                                " → " +
                                                drop);

                route.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                13));

                route.setForeground(
                                new Color(
                                                35,
                                                35,
                                                35));

                // -----------------------------------------------------
                // Date
                // -----------------------------------------------------

                String date = "";

                if (ride.getRequestedAt() != null) {

                        date = ride.getRequestedAt()
                                        .format(
                                                        FORMATTER);
                }

                JLabel time = new JLabel(
                                date);

                time.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                11));

                time.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                // -----------------------------------------------------
                // Status
                // -----------------------------------------------------

                JLabel status = new JLabel(
                                formatStatus(
                                                ride.getStatus()));

                status.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                10));

                status.setForeground(
                                statusColor(
                                                ride.getStatus()));

                // -----------------------------------------------------
                // CENTER CONTENT
                // -----------------------------------------------------

                center.add(
                                route);

                center.add(
                                Box.createVerticalStrut(
                                                2));

                center.add(
                                time);

                center.add(
                                Box.createVerticalStrut(
                                                2));

                center.add(
                                status);

                // =====================================================
                // FARE
                // =====================================================

                JLabel fare = new JLabel(
                                String.format(
                                                "৳%.2f",
                                                ride.getFare()));

                fare.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                14));

                fare.setForeground(
                                new Color(
                                                98,
                                                71,
                                                255));

                fare.setHorizontalAlignment(
                                SwingConstants.RIGHT);

                fare.setVerticalAlignment(
                                SwingConstants.CENTER);

                fare.setPreferredSize(
                                new Dimension(
                                                65,
                                                45));

                // =====================================================
                // ADD COMPONENTS
                // =====================================================

                panel.add(
                                iconLabel,
                                BorderLayout.WEST);

                panel.add(
                                center,
                                BorderLayout.CENTER);

                panel.add(
                                fare,
                                BorderLayout.EAST);

                // =====================================================
                // HOVER
                // =====================================================

                panel.addMouseListener(
                                new MouseAdapter() {

                                        @Override
                                        public void mouseEntered(
                                                        MouseEvent e) {

                                                panel.setBackground(
                                                                new Color(
                                                                                240,
                                                                                244,
                                                                                255));

                                                panel.setBorder(
                                                                BorderFactory.createCompoundBorder(

                                                                                BorderFactory.createLineBorder(
                                                                                                new Color(
                                                                                                                98,
                                                                                                                71,
                                                                                                                255),
                                                                                                1,
                                                                                                true),

                                                                                new EmptyBorder(
                                                                                                7,
                                                                                                10,
                                                                                                7,
                                                                                                10)));
                                        }

                                        @Override
                                        public void mouseExited(
                                                        MouseEvent e) {

                                                panel.setBackground(
                                                                new Color(
                                                                                247,
                                                                                249,
                                                                                252));

                                                panel.setBorder(
                                                                BorderFactory.createCompoundBorder(

                                                                                BorderFactory.createLineBorder(
                                                                                                new Color(
                                                                                                                230,
                                                                                                                235,
                                                                                                                242),
                                                                                                1,
                                                                                                true),

                                                                                new EmptyBorder(
                                                                                                7,
                                                                                                10,
                                                                                                7,
                                                                                                10)));
                                        }
                                });

                return panel;
        }

        // =========================================================
        // VEHICLE ICON
        // =========================================================

        private String vehicleIcon(
                        String type) {

                if (type == null) {

                        return "🚕";
                }

                return switch (type.toUpperCase()) {

                        case "BIKE" ->
                                "🏍";

                        case "CAR" ->
                                "🚗";

                        case "CNG",
                                        "AUTO" ->
                                "🛺";

                        case "MICROBUS" ->
                                "🚐";

                        case "TRUCK",
                                        "PICKUP" ->
                                "🚚";

                        default ->
                                "🚕";
                };
        }

        // =========================================================
        // STATUS TEXT
        // =========================================================

        private String formatStatus(
                        String status) {

                if (status == null ||
                                status.isBlank()) {

                        return "UNKNOWN";
                }

                return status
                                .replace(
                                                '_',
                                                ' ')
                                .toUpperCase();
        }

        // =========================================================
        // STATUS COLOR
        // =========================================================

        private Color statusColor(
                        String status) {

                if (status == null) {

                        return Color.GRAY;
                }

                return switch (status.toUpperCase()) {

                        case "COMPLETED" ->
                                new Color(
                                                34,
                                                197,
                                                94);

                        case "CANCELLED" ->
                                new Color(
                                                239,
                                                68,
                                                68);

                        case "REQUESTED",
                                        "ACCEPTED",
                                        "DRIVER_ON_WAY",
                                        "STARTED" ->
                                new Color(
                                                59,
                                                130,
                                                246);

                        default ->
                                Color.GRAY;
                };
        }
}