package com.gomon.ui.user.panels;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.gomon.ui.components.ShadowCard;

public class QuickActionPanel extends ShadowCard {

    // =========================================================
    // FIXED SIZES
    // =========================================================

    private static final int PANEL_HEIGHT = 235;

    private static final int CARD_HEIGHT = 82;

    private static final Color CARD_NORMAL = new Color(247, 249, 252);

    private static final Color CARD_HOVER = new Color(236, 244, 255);

    private static final Color CARD_BORDER = new Color(230, 235, 242);

    private static final Color HOVER_BORDER = new Color(98, 71, 255);

    private static final Color TEXT_COLOR = new Color(60, 60, 60);

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public QuickActionPanel() {

        // -----------------------------------------------------
        // Fixed vertical size
        // -----------------------------------------------------

        setPreferredSize(
                new Dimension(
                        360,
                        PANEL_HEIGHT));

        setMinimumSize(
                new Dimension(
                        280,
                        PANEL_HEIGHT));

        setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        PANEL_HEIGHT));

        setLayout(
                new BorderLayout());

        setCardColor(
                Color.WHITE);

        // -----------------------------------------------------
        // ROOT
        // -----------------------------------------------------

        JPanel root = new JPanel(
                new BorderLayout(
                        0,
                        12));

        root.setOpaque(false);

        root.setBorder(
                new EmptyBorder(
                        16,
                        16,
                        16,
                        16));

        // =====================================================
        // TITLE
        // =====================================================

        JLabel title = new JLabel(
                "Quick Actions");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        18));

        title.setForeground(
                new Color(
                        35,
                        35,
                        35));

        title.setHorizontalAlignment(
                SwingConstants.LEFT);

        // =====================================================
        // GRID
        // =====================================================

        JPanel grid = new JPanel(
                new GridLayout(
                        2,
                        3,
                        10,
                        10));

        grid.setOpaque(false);

        /*
         * Fixed grid height.
         *
         * This prevents GridLayout from continuously changing
         * the card sizes during resize/repaint.
         */
        grid.setPreferredSize(
                new Dimension(
                        320,
                        174));

        grid.setMinimumSize(
                new Dimension(
                        240,
                        174));

        grid.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        174));

        // =====================================================
        // ACTIONS
        // =====================================================

        grid.add(
                createActionCard(
                        "🚕",
                        "Book Ride"));

        grid.add(
                createActionCard(
                        "🕒",
                        "Rent a car"));

        grid.add(
                createActionCard(
                        "💳",
                        "Wallet"));

        grid.add(
                createActionCard(
                        "🆘",
                        "SOS"));

        grid.add(
                createActionCard(
                        "💬",
                        "Messages"));

        grid.add(
                createActionCard(
                        "👤",
                        "Own Drive"));

        // =====================================================
        // ADD TO ROOT
        // =====================================================

        root.add(
                title,
                BorderLayout.NORTH);

        root.add(
                grid,
                BorderLayout.CENTER);

        add(
                root,
                BorderLayout.CENTER);
    }

    // =========================================================
    // CREATE ACTION CARD
    // =========================================================

    private JPanel createActionCard(
            String icon,
            String text) {

        JPanel card = new JPanel(
                new GridBagLayout());

        card.setOpaque(true);

        card.setBackground(
                CARD_NORMAL);

        card.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        // -----------------------------------------------------
        // FIXED CARD HEIGHT
        // -----------------------------------------------------

        card.setPreferredSize(
                new Dimension(
                        100,
                        CARD_HEIGHT));

        card.setMinimumSize(
                new Dimension(
                        70,
                        CARD_HEIGHT));

        card.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        CARD_HEIGHT));

        // -----------------------------------------------------
        // NORMAL BORDER
        // -----------------------------------------------------

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                CARD_BORDER,
                                1,
                                true),
                        new EmptyBorder(
                                8,
                                8,
                                8,
                                8)));

        // =====================================================
        // CONTENT
        // =====================================================

        JPanel content = new JPanel();

        content.setOpaque(false);

        content.setLayout(
                new BoxLayout(
                        content,
                        BoxLayout.Y_AXIS));

        content.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        // =====================================================
        // ICON
        // =====================================================

        JLabel iconLabel = new JLabel(
                icon);

        iconLabel.setFont(
                new Font(
                        "Segoe UI Emoji",
                        Font.PLAIN,
                        23));

        iconLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        iconLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        iconLabel.setPreferredSize(
                new Dimension(
                        40,
                        30));

        iconLabel.setMinimumSize(
                new Dimension(
                        40,
                        30));

        iconLabel.setMaximumSize(
                new Dimension(
                        40,
                        30));

        // =====================================================
        // TEXT
        // =====================================================

        JLabel textLabel = new JLabel(
                text);

        textLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12));

        textLabel.setForeground(
                TEXT_COLOR);

        textLabel.setHorizontalAlignment(
                SwingConstants.CENTER);

        textLabel.setAlignmentX(
                Component.CENTER_ALIGNMENT);

        // Fixed text height prevents layout jumping.
        textLabel.setPreferredSize(
                new Dimension(
                        100,
                        20));

        textLabel.setMinimumSize(
                new Dimension(
                        60,
                        20));

        textLabel.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        20));

        // =====================================================
        // CONTENT
        // =====================================================

        content.add(
                iconLabel);

        content.add(
                Box.createVerticalStrut(
                        6));

        content.add(
                textLabel);

        // =====================================================
        // ADD CONTENT
        // =====================================================

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;

        gbc.anchor = GridBagConstraints.CENTER;

        card.add(
                content,
                gbc);

        // =====================================================
        // HOVER
        // =====================================================

        card.addMouseListener(
                new MouseAdapter() {

                    @Override
                    public void mouseEntered(
                            MouseEvent e) {

                        card.setBackground(
                                CARD_HOVER);

                        /*
                         * IMPORTANT:
                         *
                         * Do NOT change padding here.
                         * Changing padding causes the card
                         * content to jump/recalculate.
                         */
                        card.setBorder(
                                BorderFactory
                                        .createCompoundBorder(
                                                BorderFactory
                                                        .createLineBorder(
                                                                HOVER_BORDER,
                                                                2,
                                                                true),
                                                new EmptyBorder(
                                                        7,
                                                        7,
                                                        7,
                                                        7)));

                        card.repaint();
                    }

                    @Override
                    public void mouseExited(
                            MouseEvent e) {

                        card.setBackground(
                                CARD_NORMAL);

                        card.setBorder(
                                BorderFactory
                                        .createCompoundBorder(
                                                BorderFactory
                                                        .createLineBorder(
                                                                CARD_BORDER,
                                                                1,
                                                                true),
                                                new EmptyBorder(
                                                        8,
                                                        8,
                                                        8,
                                                        8)));

                        card.repaint();
                    }
                });

        return card;
    }
}