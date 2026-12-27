package com.gomon.ui.driver.panels;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ActiveRidePanel extends JPanel {

    private static final Color BACKGROUND_COLOR = new Color(245, 247, 252);

    private static final Color CARD_COLOR = Color.WHITE;

    private static final Color TEXT_COLOR = new Color(30, 30, 30);

    private static final Color SECONDARY_TEXT = new Color(120, 120, 120);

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
                createContent(),
                BorderLayout.CENTER);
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

        revalidate();

        repaint();
    }
}