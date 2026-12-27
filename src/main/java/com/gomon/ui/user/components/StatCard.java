package com.gomon.ui.user.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import com.gomon.ui.components.ShadowCard;

public class StatCard extends ShadowCard {

    // =========================================================
    // COLORS
    // =========================================================

    private final Color hoverColor = new Color(245, 247, 255);

    private final Color normalColor = Color.WHITE;

    // =========================================================
    // LABELS
    // =========================================================

    private JLabel titleLabel;

    private JLabel valueLabel;

    private JLabel footerLabel;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public StatCard(
            Color color,
            String icon,
            String title,
            String value,
            String footer) {

        setLayout(
                new BorderLayout());

        setCardColor(
                normalColor);

        // =====================================================
        // ROOT
        // =====================================================

        JPanel root = new JPanel(
                new BorderLayout(
                        15,
                        0));

        root.setOpaque(
                false);

        root.setBorder(
                new EmptyBorder(
                        18,
                        18,
                        18,
                        18));

        // =====================================================
        // LEFT ICON
        // =====================================================

        JPanel iconContainer = new JPanel(
                new GridBagLayout());

        iconContainer.setOpaque(
                false);

        JPanel iconPanel = new JPanel(
                new GridBagLayout());

        iconPanel.setBackground(
                color);

        iconPanel.setPreferredSize(
                new Dimension(
                        58,
                        58));

        JLabel iconLabel = new JLabel(
                icon);

        iconLabel.setFont(
                new Font(
                        "Segoe UI Emoji",
                        Font.PLAIN,
                        24));

        iconLabel.setForeground(
                Color.WHITE);

        iconPanel.add(
                iconLabel);

        iconContainer.add(
                iconPanel);

        // =====================================================
        // RIGHT TEXT
        // =====================================================

        JPanel textPanel = new JPanel();

        textPanel.setOpaque(
                false);

        textPanel.setLayout(
                new BoxLayout(
                        textPanel,
                        BoxLayout.Y_AXIS));

        // -----------------------------------------------------
        // Title
        // -----------------------------------------------------

        titleLabel = new JLabel(
                title);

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

        // -----------------------------------------------------
        // Value
        // -----------------------------------------------------

        valueLabel = new JLabel(
                value);

        valueLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        24));

        valueLabel.setForeground(
                new Color(
                        35,
                        35,
                        35));

        // -----------------------------------------------------
        // Footer
        // -----------------------------------------------------

        footerLabel = new JLabel(
                footer);

        footerLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12));

        updateFooterColor();

        // =====================================================
        // ADD TEXT
        // =====================================================

        textPanel.add(
                titleLabel);

        textPanel.add(
                Box.createVerticalStrut(
                        6));

        textPanel.add(
                valueLabel);

        textPanel.add(
                Box.createVerticalStrut(
                        6));

        textPanel.add(
                footerLabel);

        // =====================================================
        // ADD ROOT COMPONENTS
        // =====================================================

        root.add(
                iconContainer,
                BorderLayout.WEST);

        root.add(
                textPanel,
                BorderLayout.CENTER);

        add(
                root,
                BorderLayout.CENTER);

        // =====================================================
        // HOVER
        // =====================================================

        setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR));

        MouseAdapter hover = new MouseAdapter() {

            @Override
            public void mouseEntered(
                    MouseEvent e) {

                setCardColor(
                        hoverColor);
            }

            @Override
            public void mouseExited(
                    MouseEvent e) {

                setCardColor(
                        normalColor);
            }
        };

        addMouseListener(
                hover);

        root.addMouseListener(
                hover);

        iconContainer.addMouseListener(
                hover);

        iconPanel.addMouseListener(
                hover);

        iconLabel.addMouseListener(
                hover);

        textPanel.addMouseListener(
                hover);

        titleLabel.addMouseListener(
                hover);

        valueLabel.addMouseListener(
                hover);

        footerLabel.addMouseListener(
                hover);
    }

    // =========================================================
    // SET VALUE
    // =========================================================

    public void setValue(
            String value) {

        if (value == null) {

            value = "";
        }

        valueLabel.setText(
                value);

        revalidate();

        repaint();
    }

    // =========================================================
    // GET VALUE
    // =========================================================

    public String getValue() {

        return valueLabel.getText();
    }

    // =========================================================
    // SET FOOTER
    // =========================================================

    public void setFooter(
            String footer) {

        if (footer == null) {

            footer = "";
        }

        footerLabel.setText(
                footer);

        updateFooterColor();

        revalidate();

        repaint();
    }

    // =========================================================
    // GET FOOTER
    // =========================================================

    public String getFooter() {

        return footerLabel.getText();
    }

    // =========================================================
    // SET TITLE
    // =========================================================

    public void setTitle(
            String title) {

        if (title == null) {

            title = "";
        }

        titleLabel.setText(
                title);

        revalidate();

        repaint();
    }

    // =========================================================
    // GET TITLE
    // =========================================================

    public String getTitleText() {

        return titleLabel.getText();
    }

    // =========================================================
    // FOOTER COLOR
    // =========================================================

    private void updateFooterColor() {

        if (footerLabel == null) {
            return;
        }

        String footer = footerLabel.getText();

        if (footer != null
                &&
                footer.contains("▲")) {

            footerLabel.setForeground(
                    new Color(
                            34,
                            197,
                            94));

        } else if (footer != null
                &&
                footer.contains("▼")) {

            footerLabel.setForeground(
                    new Color(
                            239,
                            68,
                            68));

        } else {

            footerLabel.setForeground(
                    new Color(
                            98,
                            71,
                            255));
        }
    }

    // =========================================================
    // RESET
    // =========================================================

    public void reset(
            String value,
            String footer) {

        setValue(
                value);

        setFooter(
                footer);
    }
}