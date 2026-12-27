package com.gomon.ui.user.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.Coordinate;

import com.gomon.ui.components.ShadowCard;

public class MapPanel extends ShadowCard {

        private JMapViewer map;

        // Default location: Dhaka
        private static final double DEFAULT_LATITUDE = 23.8103;
        private static final double DEFAULT_LONGITUDE = 90.4125;

        public MapPanel() {

                // Fixed dashboard card height; width remains responsive.
                setPreferredSize(new Dimension(500, 430));
                setMinimumSize(new Dimension(360, 430));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, 430));

                setLayout(new BorderLayout());
                setCardColor(Color.WHITE);

                // =========================================================
                // ROOT
                // =========================================================

                JPanel root = new JPanel(new BorderLayout(0, 15));
                root.setOpaque(false);

                root.setBorder(
                                new EmptyBorder(
                                                16,
                                                16,
                                                14,
                                                16));

                // =========================================================
                // HEADER
                // =========================================================

                JPanel header = new JPanel(new BorderLayout());
                header.setOpaque(false);

                JLabel title = new JLabel("Live Ride Map");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                20));

                JLabel status = new JLabel("● Online");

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
                // MAP
                // =========================================================

                map = new JMapViewer();

                map.setBorder(
                                BorderFactory.createLineBorder(
                                                new Color(
                                                                220,
                                                                225,
                                                                230)));

                // Map fills the available center area; do not force a
                // 450px height because the dashboard card itself is 430px.
                map.setPreferredSize(
                                new Dimension(
                                                400,
                                                300));

                map.setMinimumSize(
                                new Dimension(
                                                260,
                                                220));

                // Enable map controls
                map.setScrollWrapEnabled(false);

                // =========================================================
                // DEFAULT MAP LOCATION
                // =========================================================

                Coordinate dhaka = new Coordinate(
                                DEFAULT_LATITUDE,
                                DEFAULT_LONGITUDE);

                map.setDisplayPosition(
                                dhaka,
                                12);

                // =========================================================
                // BOTTOM LOCATION INFO
                // =========================================================

                JPanel bottom = new JPanel(
                                new FlowLayout(
                                                FlowLayout.LEFT,
                                                8,
                                                0));

                bottom.setPreferredSize(
                                new Dimension(300, 28));

                bottom.setMinimumSize(
                                new Dimension(200, 28));

                bottom.setMaximumSize(
                                new Dimension(Integer.MAX_VALUE, 28));

                bottom.setOpaque(false);

                JLabel locationIcon = new JLabel("📍");

                locationIcon.setFont(
                                new Font(
                                                "Segoe UI Emoji",
                                                Font.PLAIN,
                                                16));

                JLabel location = new JLabel(
                                "Current Location : Dhaka");

                location.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                bottom.add(locationIcon);
                bottom.add(location);

                // =========================================================
                // ROOT ADD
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

        // =============================================================
        // GET MAP
        // =============================================================

        public JMapViewer getMap() {

                return map;
        }

        // =============================================================
        // SET MAP LOCATION
        // =============================================================

        public void setMapLocation(
                        double latitude,
                        double longitude,
                        int zoom) {

                Coordinate coordinate = new Coordinate(
                                latitude,
                                longitude);

                map.setDisplayPosition(
                                coordinate,
                                zoom);
        }

        // =============================================================
        // DEFAULT DHAKA LOCATION
        // =============================================================

        public void showDhaka() {

                setMapLocation(
                                DEFAULT_LATITUDE,
                                DEFAULT_LONGITUDE,
                                12);
        }
}