package com.gomon.ui.user.panels;

import java.awt.BorderLayout;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.MapMarkerDot;
import org.openstreetmap.gui.jmapviewer.MapPolygonImpl;
import org.openstreetmap.gui.jmapviewer.OsmTileLoader;

import com.gomon.service.map.GeoPoint;
import com.gomon.service.map.DiskTileCache;
import com.gomon.service.map.RouteResult;
import com.gomon.ui.components.ShadowCard;

public class MapPanel extends ShadowCard {

        private JMapViewer map;

        private Consumer<Coordinate> selectionListener;

        private JLabel routeInfo;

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

                JLabel status = new JLabel("Map ready");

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

                map = new JMapViewer(new DiskTileCache());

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

                OsmTileLoader tileLoader = new OsmTileLoader(map);
                tileLoader.headers.put("User-Agent", mapUserAgent());
                map.setTileLoader(tileLoader);

                map.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseClicked(MouseEvent event) {
                                if (selectionListener != null && event.getButton() == MouseEvent.BUTTON1) {
                                        org.openstreetmap.gui.jmapviewer.interfaces.ICoordinate point =
                                                map.getPosition(event.getPoint());
                                        if (point != null) {
                                                selectionListener.accept(new Coordinate(point.getLat(), point.getLon()));
                                        }
                                }
                        }
                });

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
                                "Map center: Dhaka (no live GPS)");

                location.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                bottom.add(locationIcon);
                bottom.add(location);
                routeInfo = new JLabel("Route: select pickup and destination");
                bottom.add(routeInfo);
                bottom.add(new JLabel("© OpenStreetMap contributors"));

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

        /** Enables explicit passenger map clicks for pickup/destination selection. */
        public void setSelectionListener(Consumer<Coordinate> listener) {
                this.selectionListener = listener;
                map.setCursor(listener == null
                        ? Cursor.getDefaultCursor()
                        : Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        }

        /** Renders only provider-confirmed markers and route geometry. */
        public void displayTrip(GeoPoint pickup, GeoPoint destination, RouteResult route) {
                map.removeAllMapMarkers();
                map.removeAllMapPolygons();

                Coordinate pickupCoordinate = new Coordinate(pickup.latitude(), pickup.longitude());
                Coordinate destinationCoordinate = new Coordinate(destination.latitude(), destination.longitude());
                MapMarkerDot pickupMarker = new MapMarkerDot("Pickup", pickupCoordinate);
                pickupMarker.setColor(new Color(22, 163, 74));
                MapMarkerDot destinationMarker = new MapMarkerDot("Destination", destinationCoordinate);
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
                if (routeInfo != null) {
                        routeInfo.setText(String.format("Route: %.2f km · %.0f min",
                                        route.distanceKm(), route.durationMinutes()));
                }
        }

        private String mapUserAgent() {
                return System.getProperty("gomon.map.userAgent",
                        "GOMON-Ride-for-Everyone/1.0 (map integration)");
        }
}
