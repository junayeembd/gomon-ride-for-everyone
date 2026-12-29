package com.gomon.ui.driver.panels;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.gomon.model.RideSummary;
import com.gomon.model.User;
import com.gomon.service.DriverRideService;
import com.gomon.service.map.GeoPoint;
import com.gomon.service.map.MapService;
import com.gomon.service.map.RouteResult;
import com.gomon.session.SessionManager;
import com.gomon.ui.communication.ChatPanel;

public class ActiveRidePanel extends JPanel {

    private static final Color BACKGROUND_COLOR = new Color(245, 247, 252);

    private static final Color CARD_COLOR = Color.WHITE;

    private static final Color TEXT_COLOR = new Color(30, 30, 30);

    private static final Color SECONDARY_TEXT = new Color(120, 120, 120);

    private final DriverRideService rideService = new DriverRideService();

    private final MapService mapService = new MapService();

    private JLabel liveTitle;
    private JLabel liveStatus;
    private JLabel liveMessage;
    private JPanel liveActions;

    private RouteMapPanel routeMapPanel;

    private ChatPanel chatPanel;

    public ActiveRidePanel() {

        setLayout(new BorderLayout());

        setBackground(BACKGROUND_COLOR);

        setBorder(
                new EmptyBorder(
                        25,
                        25,
                        25,
                        25));

        add(
                createFunctionalContent(),
                BorderLayout.CENTER);

        refreshActiveRide();
    }

    private JPanel createFunctionalContent() {
        JPanel root = new JPanel();
        root.setOpaque(false);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Active Ride");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(TEXT_COLOR);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(title);
        root.add(Box.createVerticalStrut(5));

        JLabel subtitle = new JLabel("Manage your current trip");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(SECONDARY_TEXT);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(subtitle);
        root.add(Box.createVerticalStrut(20));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                new EmptyBorder(25, 25, 25, 25)));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        liveTitle = new JLabel("Loading active ride...");
        liveTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        liveTitle.setForeground(TEXT_COLOR);
        liveStatus = new JLabel("Loading");
        liveStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        liveStatus.setForeground(SECONDARY_TEXT);
        top.add(liveTitle, BorderLayout.WEST);
        top.add(liveStatus, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        liveMessage = new JLabel("Checking the database...");
        liveMessage.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        liveMessage.setForeground(SECONDARY_TEXT);
        center.add(liveMessage);
        center.add(Box.createVerticalStrut(20));
        liveActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        liveActions.setOpaque(false);
        center.add(liveActions);
        card.add(center, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(card);

        routeMapPanel = new RouteMapPanel();
        routeMapPanel.setPreferredSize(new Dimension(760, 430));
        routeMapPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        root.add(Box.createVerticalStrut(18));
        root.add(routeMapPanel);
        chatPanel = new ChatPanel();
        root.add(Box.createVerticalStrut(18));
        root.add(chatPanel);
        return root;
    }

    // =========================================================
    // CONTENT
    // =========================================================

    private JPanel createContent() {

        JPanel root = new JPanel();

        root.setOpaque(false);

        root.setLayout(
                new BoxLayout(
                        root,
                        BoxLayout.Y_AXIS));

        // =====================================================
        // TITLE
        // =====================================================

        JLabel title = new JLabel("Active Ride");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        28));

        title.setForeground(
                TEXT_COLOR);

        title.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        root.add(title);

        root.add(
                Box.createVerticalStrut(5));

        // =====================================================
        // SUBTITLE
        // =====================================================

        JLabel subtitle = new JLabel(
                "Manage your current trip");

        subtitle.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        15));

        subtitle.setForeground(
                SECONDARY_TEXT);

        subtitle.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        root.add(subtitle);

        root.add(
                Box.createVerticalStrut(20));

        // =====================================================
        // ACTIVE RIDE CARD
        // =====================================================

        JPanel card = createRideCard();

        card.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        root.add(card);

        return root;
    }

    // =========================================================
    // RIDE CARD
    // =========================================================

    private JPanel createRideCard() {

        JPanel card = new JPanel(
                new BorderLayout());

        card.setBackground(
                CARD_COLOR);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        225,
                                        230,
                                        238)),
                        new EmptyBorder(
                                25,
                                25,
                                25,
                                25)));

        // =====================================================
        // TOP
        // =====================================================

        JPanel top = new JPanel(
                new BorderLayout());

        top.setOpaque(false);

        JLabel rideTitle = new JLabel(
                "No Active Ride");

        rideTitle.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        20));

        rideTitle.setForeground(
                TEXT_COLOR);

        JLabel status = new JLabel(
                "● Waiting");

        status.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        13));

        status.setForeground(
                new Color(
                        120,
                        120,
                        120));

        top.add(
                rideTitle,
                BorderLayout.WEST);

        top.add(
                status,
                BorderLayout.EAST);

        // =====================================================
        // CENTER
        // =====================================================

        JPanel center = new JPanel();

        center.setOpaque(false);

        center.setLayout(
                new BoxLayout(
                        center,
                        BoxLayout.Y_AXIS));

        JLabel message = new JLabel(
                "You currently don't have an active ride.");

        message.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        15));

        message.setForeground(
                SECONDARY_TEXT);

        center.add(message);

        center.add(
                Box.createVerticalStrut(20));

        // =====================================================
        // BUTTON
        // =====================================================

        JButton refreshButton = new JButton(
                "Refresh");

        refreshButton.setFocusPainted(false);

        refreshButton.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        13));

        refreshButton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        refreshButton.addActionListener(
                e -> refreshActiveRide());

        center.add(refreshButton);

        // =====================================================
        // ADD
        // =====================================================

        card.add(
                top,
                BorderLayout.NORTH);

        card.add(
                center,
                BorderLayout.CENTER);

        return card;
    }

    // =========================================================
    // REFRESH
    // =========================================================

    public void refreshActiveRide() {
        if (liveTitle == null) {
            return;
        }
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null || currentUser.getId() <= 0) {
            renderRide(null, "Driver session not found.");
            return;
        }
        liveTitle.setText("Loading active ride...");
        liveStatus.setText("Loading");
        liveMessage.setText("Checking the database...");
        final int driverId = currentUser.getId();
        new SwingWorker<ActiveRideData, Void>() {
            @Override
            protected ActiveRideData doInBackground() {
                RideSummary ride = rideService.getActiveRide(driverId);
                if (ride == null || !hasCoordinates(ride)) {
                    return new ActiveRideData(ride, null);
                }
                try {
                    GeoPoint pickup = new GeoPoint(ride.getPickupLatitude(),
                            ride.getPickupLongitude());
                    GeoPoint drop = new GeoPoint(ride.getDropLatitude(),
                            ride.getDropLongitude());
                    return new ActiveRideData(ride, mapService.route(pickup, drop));
                } catch (Exception ex) {
                    return new ActiveRideData(ride, null);
                }
            }

            @Override
            protected void done() {
                try {
                    ActiveRideData data = get();
                    renderRide(data.ride(), null);
                    if (data.route() != null) {
                        routeMapPanel.displayTrip(
                                new GeoPoint(data.ride().getPickupLatitude(),
                                        data.ride().getPickupLongitude()),
                                new GeoPoint(data.ride().getDropLatitude(),
                                        data.ride().getDropLongitude()),
                                data.route());
                        routeMapPanel.setRouteInfo(data.ride().getPickupLocation(),
                                data.ride().getDropLocation(),
                                data.route().distanceKm(),
                                data.route().durationMinutes());
                    }
                } catch (Exception e) {
                    renderRide(null, "Unable to load the active ride.");
                }
            }
        }.execute();
    }

    private void renderRide(RideSummary ride, String errorMessage) {
        liveActions.removeAll();
        if (ride == null) {
            chatPanel.setRide(null);
            liveTitle.setText("No Active Ride");
            liveStatus.setText("Waiting");
            liveMessage.setText(errorMessage == null
                    ? "You currently don't have an active ride."
                    : errorMessage);
            addRefreshButton();
        } else {
            chatPanel.setRide(ride);
            liveTitle.setText("Ride #" + ride.getId());
            liveStatus.setText(formatStatus(ride.getRideStatus()));
            liveMessage.setText("Pickup: " + safe(ride.getPickupLocation())
                    + "  →  Drop: " + safe(ride.getDropLocation())
                    + "  |  Passenger: " + safe(ride.getPassengerName()));
            addTransitionButton(ride);
            addRefreshButton();
        }
        liveActions.revalidate();
        liveActions.repaint();
        revalidate();
        repaint();
    }

    private boolean hasCoordinates(RideSummary ride) {
        return ride.getPickupLatitude() != null
                && ride.getPickupLongitude() != null
                && ride.getDropLatitude() != null
                && ride.getDropLongitude() != null;
    }

    private record ActiveRideData(RideSummary ride, RouteResult route) {
    }

    private void addRefreshButton() {
        JButton button = new JButton("Refresh");
        button.setFocusPainted(false);
        button.addActionListener(e -> refreshActiveRide());
        liveActions.add(button);
    }

    private void addTransitionButton(RideSummary ride) {
        String status = ride.getRideStatus();
        String label;
        if ("ACCEPTED".equalsIgnoreCase(status)) {
            label = "Driver On Way";
        } else if ("DRIVER_ON_WAY".equalsIgnoreCase(status)) {
            label = "Start Ride";
        } else if ("STARTED".equalsIgnoreCase(status)) {
            label = "Complete Ride";
        } else {
            return;
        }
        JButton button = new JButton(label);
        button.setFocusPainted(false);
        button.addActionListener(e -> advanceRide(ride, button));
        liveActions.add(button);
    }

    private void advanceRide(RideSummary ride, JButton button) {
        User currentUser = SessionManager.getCurrentUser();
        if (currentUser == null) {
            renderRide(null, "Driver session not found.");
            return;
        }
        button.setEnabled(false);
        final int driverId = currentUser.getId();
        new SwingWorker<DriverRideService.ActionResult, Void>() {
            @Override
            protected DriverRideService.ActionResult doInBackground() {
                if ("ACCEPTED".equalsIgnoreCase(ride.getRideStatus())) {
                    return rideService.moveDriverOnWay(ride.getId(), driverId);
                }
                if ("DRIVER_ON_WAY".equalsIgnoreCase(ride.getRideStatus())) {
                    return rideService.startRide(ride.getId(), driverId);
                }
                return rideService.completeRide(ride.getId(), driverId);
            }

            @Override
            protected void done() {
                try {
                    DriverRideService.ActionResult result = get();
                    JOptionPane.showMessageDialog(
                            ActiveRidePanel.this,
                            result.getMessage(),
                            result.isSuccess() ? "Ride Updated" : "Ride Update",
                            result.isSuccess()
                                    ? JOptionPane.INFORMATION_MESSAGE
                                    : JOptionPane.WARNING_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                            ActiveRidePanel.this,
                            "Unable to update the ride.",
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE);
                }
                refreshActiveRide();
            }
        }.execute();
    }

    private String formatStatus(String status) {
        return status == null ? "Unknown" : status.replace('_', ' ');
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "Unavailable" : value;
    }
}
