package com.gomon.ui.user.panels;

import com.gomon.dao.RideDAO;
import com.gomon.model.RideSummary;
import com.gomon.model.User;
import com.gomon.session.SessionManager;
import com.gomon.ui.components.RoundedButton;
import com.gomon.ui.components.ShadowCard;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RideHistoryPanel extends JPanel {

    private final RideDAO rideDAO = new RideDAO();

    private JPanel contentPanel;

    private RoundedButton refreshButton;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public RideHistoryPanel() {

        setLayout(
                new BorderLayout());

        setBackground(
                new Color(
                        247,
                        249,
                        252));

        setBorder(
                new EmptyBorder(
                        25,
                        25,
                        25,
                        25));

        createUI();

        loadHistory();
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
                "Ride History");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        28));

        JLabel subtitle = new JLabel(
                "View your completed and cancelled rides");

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

        titlePanel.add(title);

        titlePanel.add(
                Box.createVerticalStrut(5));

        titlePanel.add(subtitle);

        // =====================================================
        // REFRESH BUTTON
        // =====================================================

        refreshButton = new RoundedButton(
                "Refresh");

        refreshButton.setPreferredSize(
                new Dimension(
                        110,
                        40));

        refreshButton.addActionListener(
                e -> loadHistory());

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
                .setUnitIncrement(16);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        add(
                scrollPane,
                BorderLayout.CENTER);
    }

    // =========================================================
    // LOAD HISTORY
    // =========================================================

    public void loadHistory() {

        User user = SessionManager.getCurrentUser();

        if (user == null
                || user.getId() <= 0) {

            showLoginRequired();

            return;
        }

        contentPanel.removeAll();

        JLabel loading = new JLabel(
                "Loading ride history...");

        loading.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        15));

        loading.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        contentPanel.add(
                Box.createVerticalStrut(30));

        contentPanel.add(
                loading);

        contentPanel.revalidate();
        contentPanel.repaint();

        int userId = user.getId();

        new SwingWorker<List<RideSummary>, Void>() {

            @Override
            protected List<RideSummary> doInBackground() {

                return rideDAO
                        .getUserRideHistory(
                                userId);
            }

            @Override
            protected void done() {

                try {

                    List<RideSummary> rides = get();

                    displayHistory(
                            rides);

                } catch (Exception e) {

                    e.printStackTrace();

                    showError(
                            "Unable to load ride history.");
                }
            }

        }.execute();
    }

    // =========================================================
    // DISPLAY HISTORY
    // =========================================================

    private void displayHistory(
            List<RideSummary> rides) {

        contentPanel.removeAll();

        if (rides == null
                || rides.isEmpty()) {

            contentPanel.add(
                    createEmptyHistoryPanel());

        } else {

            for (RideSummary ride : rides) {

                contentPanel.add(
                        createHistoryCard(
                                ride));

                contentPanel.add(
                        Box.createVerticalStrut(
                                12));
            }
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // =========================================================
    // HISTORY CARD
    // =========================================================

    private JPanel createHistoryCard(
            RideSummary ride) {

        ShadowCard card = new ShadowCard();

        card.setLayout(
                new BorderLayout(
                        15,
                        10));

        card.setBorder(
                new EmptyBorder(
                        18,
                        20,
                        18,
                        20));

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
                        17));

        JLabel route = new JLabel(
                safe(
                        ride.getPickupLocation())
                        + "  →  "
                        + safe(
                                ride.getDropLocation()));

        route.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        15));

        JLabel details = new JLabel(
                safe(
                        ride.getVehicleType())
                        + "  •  "
                        + formatFare(
                                ride.getFare()));

        details.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        14));

        details.setForeground(
                new Color(
                        100,
                        100,
                        100));

        left.add(rideId);

        left.add(
                Box.createVerticalStrut(8));

        left.add(route);

        left.add(
                Box.createVerticalStrut(6));

        left.add(details);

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
                        120,
                        120,
                        120));

        date.setAlignmentX(
                Component.RIGHT_ALIGNMENT);

        right.add(status);

        right.add(
                Box.createVerticalStrut(8));

        right.add(date);

        card.add(
                left,
                BorderLayout.CENTER);

        card.add(
                right,
                BorderLayout.EAST);

        return card;
    }

    // =========================================================
    // STATUS LABEL
    // =========================================================

    private JLabel createStatusLabel(
            String status) {

        JLabel label = new JLabel(
                formatStatus(status));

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

        if ("COMPLETED".equalsIgnoreCase(status)) {

            label.setForeground(
                    new Color(
                            0,
                            130,
                            70));

        } else if ("CANCELLED"
                .equalsIgnoreCase(status)) {

            label.setForeground(
                    new Color(
                            200,
                            70,
                            70));
        }

        return label;
    }

    // =========================================================
    // EMPTY HISTORY
    // =========================================================

    private JPanel createEmptyHistoryPanel() {

        JPanel panel = new JPanel();

        panel.setOpaque(false);

        panel.setLayout(
                new BoxLayout(
                        panel,
                        BoxLayout.Y_AXIS));

        panel.setBorder(
                new EmptyBorder(
                        70,
                        30,
                        70,
                        30));

        JLabel title = new JLabel(
                "No Ride History");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        22));

        title.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        JLabel message = new JLabel(
                "Your completed and cancelled rides "
                        + "will appear here.");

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
    // FORMAT STATUS
    // =========================================================

    private String formatStatus(
            String status) {

        if (status == null
                || status.isBlank()) {

            return "UNKNOWN";
        }

        String formatted = status
                .replace(
                        "_",
                        " ")
                .toLowerCase();

        String[] words = formatted.split(" ");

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
                        word.substring(1));
            }

            result.append(" ");
        }

        return result
                .toString()
                .trim();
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
                || value.isBlank()) {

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
                "Please login to view your ride history.");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        17));

        title.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        contentPanel.add(
                Box.createVerticalStrut(50));

        contentPanel.add(title);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // =========================================================
    // ERROR
    // =========================================================

    private void showError(
            String message) {

        contentPanel.removeAll();

        JLabel label = new JLabel(message);

        label.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        15));

        label.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        contentPanel.add(
                Box.createVerticalStrut(50));

        contentPanel.add(label);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // =========================================================
    // REFRESH
    // =========================================================

    public void refresh() {

        loadHistory();
    }
}