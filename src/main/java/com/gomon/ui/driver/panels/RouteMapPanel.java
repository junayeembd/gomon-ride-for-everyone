package com.gomon.ui.driver.panels;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.MapMarkerDot;
import org.openstreetmap.gui.jmapviewer.MapPolygonImpl;
import org.openstreetmap.gui.jmapviewer.OsmTileLoader;

import com.gomon.service.map.GeoPoint;
import com.gomon.service.map.DiskTileCache;
import com.gomon.service.map.RouteResult;
import com.gomon.ui.components.ShadowCard;

public class RouteMapPanel extends ShadowCard {

        private JMapViewer map;

        private JLabel pickupValue;

        private JLabel dropValue;

        private JLabel distanceValue;

        private JLabel etaValue;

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
                                "Map ready");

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

                map = new JMapViewer(new DiskTileCache());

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

                OsmTileLoader tileLoader = new OsmTileLoader(map);
                tileLoader.headers.put("User-Agent", mapUserAgent());
                map.setTileLoader(tileLoader);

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
                                                "Unavailable"));

                // Drop
                bottom.add(
                                createCard(
                                                "🏁",
                                                "Drop",
                                                "Unavailable"));

                // Payment
                bottom.add(
                                createCard(
                                                "💵",
                                                "Payment",
                                                "Not set"));

                // Distance
                bottom.add(
                                createCard(
                                                "📏",
                                                "Distance",
                                                "—"));

                // ETA
                bottom.add(
                                createCard(
                                                "⏱",
                                "ETA",
                                "—"));

                bottom.add(new JLabel("© OpenStreetMap contributors"));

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

                if ("Pickup".equals(title)) {
                        pickupValue = valueLabel;
                } else if ("Drop".equals(title)) {
                        dropValue = valueLabel;
                } else if ("Distance".equals(title)) {
                        distanceValue = valueLabel;
                } else if ("ETA".equals(title)) {
                        etaValue = valueLabel;
                }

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

        /** Renders the assigned ride's provider-confirmed route and markers. */
        public void displayTrip(GeoPoint pickup, GeoPoint destination, RouteResult route) {
                map.removeAllMapMarkers();
                map.removeAllMapPolygons();

                MapMarkerDot pickupMarker = new MapMarkerDot("Pickup",
                        new Coordinate(pickup.latitude(), pickup.longitude()));
                pickupMarker.setColor(new Color(22, 163, 74));
                MapMarkerDot destinationMarker = new MapMarkerDot("Destination",
                        new Coordinate(destination.latitude(), destination.longitude()));
                destinationMarker.setColor(new Color(220, 38, 38));
                map.addMapMarker(pickupMarker);
                map.addMapMarker(destinationMarker);

                List<Coordinate> points = new ArrayList<>();
                for (GeoPoint point : route.geometry()) {
                        points.add(new Coordinate(point.latitude(), point.longitude()));
                }
                MapPolygonImpl routeLine = new MapPolygonImpl(points);
                routeLine.setColor(new Color(37, 99, 235));
                routeLine.setStroke(new BasicStroke(4f));
                map.addMapPolygon(routeLine);
                map.setDisplayPosition(new Coordinate(
                        (pickup.latitude() + destination.latitude()) / 2.0,
                        (pickup.longitude() + destination.longitude()) / 2.0), 13);
                setRouteInfo("Verified pickup", "Verified destination",
                                route.distanceKm(), route.durationMinutes());
        }

        public void setRouteInfo(String pickup, String drop, double distanceKm,
                        double durationMinutes) {
                if (pickupValue != null) {
                        pickupValue.setText(pickup);
                }
                if (dropValue != null) {
                        dropValue.setText(drop);
                }
                if (distanceValue != null) {
                        distanceValue.setText(String.format("%.2f km", distanceKm));
                }
                if (etaValue != null) {
                        etaValue.setText(String.format("%.0f min", durationMinutes));
                }
        }

        private String mapUserAgent() {
                return System.getProperty("gomon.map.userAgent",
                        "GOMON-Ride-for-Everyone/1.0 (map integration)");
        }
}
