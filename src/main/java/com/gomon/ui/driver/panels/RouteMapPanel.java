package com.gomon.ui.driver.panels;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.JMapViewer;

import com.gomon.ui.components.ShadowCard;

public class RouteMapPanel extends ShadowCard {

        private JMapViewer map;

        // =========================================================
        // DEFAULT DHAKA LOCATION
        // =========================================================

        private static final double DEFAULT_LATITUDE = 23.8103;
        private static final double DEFAULT_LONGITUDE = 90.4125;

        public RouteMapPanel() {

                // =========================================================
                // CARD
                // =========================================================

                setLayout(new BorderLayout());

                setCardColor(Color.WHITE);

                // Fixed height so map does not become unnecessarily huge
                setPreferredSize(
                                new Dimension(
                                                760,
                                                625));

                setMinimumSize(
                                new Dimension(
                                                500,
                                                500));

                // =========================================================
                // ROOT
                // =========================================================

                JPanel root = new JPanel(
                                new BorderLayout(
                                                0,
                                                15));

                root.setOpaque(false);

                root.setBorder(
                                new EmptyBorder(
                                                18,
                                                18,
                                                18,
                                                18));

                // =========================================================
                // HEADER
                // =========================================================

                JPanel header = new JPanel(
                                new BorderLayout());

                header.setOpaque(false);

                JLabel title = new JLabel(
                                "Live Route Map");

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

                JLabel status = new JLabel(
                                "● Online");

                status.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                13));

                status.setForeground(
                                new Color(
                                                34,
                                                197,
                                                94));

                header.add(
                                title,
                                BorderLayout.WEST);

                header.add(
                                status,
                                BorderLayout.EAST);

                // =========================================================
                // REAL STREET MAP
                // =========================================================

                map = new JMapViewer();

                map.setBorder(
                                BorderFactory.createLineBorder(
                                                new Color(
                                                                220,
                                                                225,
                                                                230)));

                // Map size
                map.setPreferredSize(
                                new Dimension(
                                                700,
                                                430));

                map.setMinimumSize(
                                new Dimension(
                                                400,
                                                300));

                // Do not wrap the world horizontally
                map.setScrollWrapEnabled(false);

                // =========================================================
                // DHAKA DEFAULT POSITION
                // =========================================================

                Coordinate dhaka = new Coordinate(
                                DEFAULT_LATITUDE,
                                DEFAULT_LONGITUDE);

                map.setDisplayPosition(
                                dhaka,
                                12);

                // =========================================================
                // BOTTOM INFORMATION
                // =========================================================

                JPanel bottom = new JPanel(
                                new GridLayout(
                                                1,
                                                5,
                                                10,
                                                0));

                bottom.setOpaque(false);

                bottom.setPreferredSize(
                                new Dimension(
                                                0,
                                                82));

                // Pickup
                bottom.add(
                                createCard(
                                                "📍",
                                                "Pickup",
                                                "Mirpur DOHS"));

                // Drop
                bottom.add(
                                createCard(
                                                "🏁",
                                                "Drop",
                                                "Banani"));

                // Payment
                bottom.add(
                                createCard(
                                                "💵",
                                                "Payment",
                                                "Cash"));

                // Distance
                bottom.add(
                                createCard(
                                                "📏",
                                                "Distance",
                                                "8.5 km"));

                // ETA
                bottom.add(
                                createCard(
                                                "⏱",
                                                "ETA",
                                                "18 min"));

                // =========================================================
                // ADD COMPONENTS
                // =========================================================

                root.add(
                                header,
                                BorderLayout.NORTH);

                root.add(
                                map,
                                BorderLayout.CENTER);

                root.add(
                                bottom,
                                BorderLayout.SOUTH);

                add(
                                root,
                                BorderLayout.CENTER);
        }

        // =========================================================
        // INFORMATION CARD
        // =========================================================

        private JPanel createCard(
                        String icon,
                        String title,
                        String value) {

                JPanel card = new JPanel();

                card.setBackground(
                                new Color(
                                                248,
                                                249,
                                                252));

                card.setLayout(
                                new BoxLayout(
                                                card,
                                                BoxLayout.Y_AXIS));

                card.setBorder(
                                BorderFactory.createCompoundBorder(
                                                BorderFactory.createLineBorder(
                                                                new Color(
                                                                                230,
                                                                                230,
                                                                                230)),
                                                new EmptyBorder(
                                                                8,
                                                                10,
                                                                8,
                                                                10)));

                // =====================================================
                // ICON
                // =====================================================

                JLabel iconLabel = new JLabel(
                                icon);

                iconLabel.setFont(
                                new Font(
                                                "Segoe UI Emoji",
                                                Font.PLAIN,
                                                17));

                // =====================================================
                // TITLE
                // =====================================================

                JLabel titleLabel = new JLabel(
                                title);

                titleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                11));

                titleLabel.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                // =====================================================
                // VALUE
                // =====================================================

                JLabel valueLabel = new JLabel(
                                value);

                valueLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                13));

                valueLabel.setForeground(
                                new Color(
                                                35,
                                                35,
                                                35));

                // =====================================================
                // ADD
                // =====================================================

                card.add(
                                iconLabel);

                card.add(
                                Box.createVerticalStrut(
                                                3));

                card.add(
                                titleLabel);

                card.add(
                                Box.createVerticalStrut(
                                                3));

                card.add(
                                valueLabel);

                return card;
        }

        // =========================================================
        // GET MAP
        // =========================================================

        public JMapViewer getMap() {

                return map;
        }

        // =========================================================
        // SET MAP LOCATION
        // =========================================================

        public void setMapLocation(
                        double latitude,
                        double longitude,
                        int zoom) {

                if (map == null) {
                        return;
                }

                Coordinate coordinate = new Coordinate(
                                latitude,
                                longitude);

                map.setDisplayPosition(
                                coordinate,
                                zoom);
        }

        // =========================================================
        // SHOW DHAKA
        // =========================================================

        public void showDhaka() {

                setMapLocation(
                                DEFAULT_LATITUDE,
                                DEFAULT_LONGITUDE,
                                12);
        }
}