package com.gomon.ui.user.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.gomon.model.User;
import com.gomon.session.SessionManager;
import com.gomon.service.RideService;
import com.gomon.service.map.GeoPoint;
import com.gomon.service.map.MapService;
import com.gomon.service.map.MapServiceException;
import com.gomon.service.map.RouteResult;
import com.gomon.ui.components.RoundedButton;
import com.gomon.ui.components.ShadowCard;
import com.gomon.ui.components.Dashboard.DashboardTextField;

public class BookRidePanel extends ShadowCard {

        // =========================================================
        // UI COMPONENTS
        // =========================================================

        private DashboardTextField pickupField;

        private DashboardTextField destinationField;

        private JComboBox<String> vehicleBox;

        private JLabel fareValue;

        private JLabel timeValue;

        private JRadioButton rideNowRadio;

        private JRadioButton scheduleRadio;

        private ButtonGroup rideGroup;

        private RoundedButton bookButton;

        private RoundedButton routeButton;

        // =========================================================
        // DATABASE
        // =========================================================

        private final RideService rideService;

        private final MapService mapService;

        // =========================================================
        // ESTIMATION
        // =========================================================

        private double estimatedFare = 0.0;

        private double estimatedDistance = 0.0;

        private GeoPoint selectedPickup;

        private GeoPoint selectedDestination;

        private RouteResult currentRoute;

        private boolean updatingFromMap;

        private boolean routeInProgress;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public BookRidePanel() {

                rideService = new RideService();

                mapService = new MapService();

                initializePanel();

                initializeComponents();

                registerListeners();

                updateEstimate();
        }

        // =========================================================
        // INITIALIZE PANEL
        // =========================================================

        private void initializePanel() {

                setLayout(
                                new BorderLayout());

                setCardColor(
                                Color.WHITE);
        }

        // =========================================================
        // INITIALIZE COMPONENTS
        // =========================================================

        private void initializeComponents() {

                JPanel root = new JPanel(
                                new BorderLayout());

                root.setOpaque(
                                false);

                root.setBorder(
                                new EmptyBorder(
                                                20,
                                                20,
                                                20,
                                                20));

                // =====================================================
                // HEADER
                // =====================================================

                JPanel header = new JPanel();

                header.setOpaque(
                                false);

                header.setLayout(
                                new BoxLayout(
                                                header,
                                                BoxLayout.Y_AXIS));

                JLabel title = new JLabel(
                                "Book a Ride");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                20));

                JLabel subtitle = new JLabel(
                                "Quick ride booking from dashboard");

                subtitle.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                subtitle.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                title.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                subtitle.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                header.add(
                                title);

                header.add(
                                Box.createVerticalStrut(
                                                4));

                header.add(
                                subtitle);

                // =====================================================
                // FIELDS
                // =====================================================

                pickupField = new DashboardTextField();

                pickupField.setPlaceholder(
                                "Enter pickup location");

                destinationField = new DashboardTextField();

                destinationField.setPlaceholder(
                                "Enter destination");

                // =====================================================
                // VEHICLE
                // =====================================================

                vehicleBox = new JComboBox<>(
                                new String[] {
                                                "Bike",
                                                "Car",
                                                "CNG",
                                                "Auto",
                                                "Microbus"
                                });

                vehicleBox.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                14));

                // =====================================================
                // FARE
                // =====================================================

                fareValue = new JLabel(
                                "৳0.00");

                fareValue.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                18));

                fareValue.setForeground(
                                new Color(
                                                0,
                                                150,
                                                136));

                // =====================================================
                // TIME
                // =====================================================

                timeValue = new JLabel(
                                "—");

                timeValue.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                16));

                // =====================================================
                // RIDE TYPE
                // =====================================================

                rideNowRadio = new JRadioButton(
                                "Ride Now");

                scheduleRadio = new JRadioButton(
                                "Schedule Ride");

                rideNowRadio.setOpaque(
                                false);

                scheduleRadio.setOpaque(
                                false);

                rideNowRadio.setSelected(
                                true);

                rideGroup = new ButtonGroup();

                rideGroup.add(
                                rideNowRadio);

                rideGroup.add(
                                scheduleRadio);

                // =====================================================
                // BOOK BUTTON
                // =====================================================

                bookButton = new RoundedButton(
                                "Book Ride");

                routeButton = new RoundedButton(
                                "Search & Calculate Route");

                // =====================================================
                // COMPONENT SIZE
                // =====================================================

                configureField(
                                pickupField);

                configureField(
                                destinationField);

                configureField(
                                vehicleBox);

                bookButton.setPreferredSize(
                                new Dimension(
                                                200,
                                                45));

                bookButton.setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                45));

                // =====================================================
                // LAYOUT
                // =====================================================

                root.add(
                                header,
                                BorderLayout.NORTH);

                root.add(
                                createFormPanel(),
                                BorderLayout.CENTER);

                add(
                                root,
                                BorderLayout.CENTER);
        }

        // =========================================================
        // FORM PANEL
        // =========================================================

        private JPanel createFormPanel() {

                JPanel panel = new JPanel(
                                new GridBagLayout());

                panel.setOpaque(
                                false);

                GridBagConstraints gbc = new GridBagConstraints();

                gbc.gridx = 0;

                gbc.weightx = 1;

                gbc.fill = GridBagConstraints.HORIZONTAL;

                gbc.anchor = GridBagConstraints.NORTHWEST;

                gbc.insets = new Insets(
                                0,
                                0,
                                12,
                                0);

                // =====================================================
                // PICKUP
                // =====================================================

                gbc.gridy = 0;

                JLabel pickupLabel = createLabel(
                                "Pickup Location");

                panel.add(
                                pickupLabel,
                                gbc);

                gbc.gridy++;

                panel.add(
                                pickupField,
                                gbc);

                // =====================================================
                // DESTINATION
                // =====================================================

                gbc.gridy++;

                JLabel destinationLabel = createLabel(
                                "Destination");

                panel.add(
                                destinationLabel,
                                gbc);

                gbc.gridy++;

                panel.add(
                                destinationField,
                                gbc);

                // =====================================================
                // VEHICLE
                // =====================================================

                gbc.gridy++;

                JLabel vehicleLabel = createLabel(
                                "Vehicle Type");

                panel.add(
                                vehicleLabel,
                                gbc);

                gbc.gridy++;

                panel.add(
                                vehicleBox,
                                gbc);

                // =====================================================
                // FARE + TIME
                // =====================================================

                gbc.gridy++;

                panel.add(
                                routeButton,
                                gbc);

                gbc.gridy++;

                JPanel infoPanel = new JPanel(
                                new GridLayout(
                                                1,
                                                2,
                                                15,
                                                0));

                infoPanel.setOpaque(
                                false);

                JPanel fareCard = createInfoCard(
                                "Estimated Fare",
                                fareValue);

                JPanel timeCard = createInfoCard(
                                "Estimated Time",
                                timeValue);

                infoPanel.add(
                                fareCard);

                infoPanel.add(
                                timeCard);

                panel.add(
                                infoPanel,
                                gbc);

                // =====================================================
                // RIDE TYPE
                // =====================================================

                gbc.gridy++;

                JLabel rideTypeLabel = createLabel(
                                "Ride Type");

                panel.add(
                                rideTypeLabel,
                                gbc);

                gbc.gridy++;

                JPanel ridePanel = new JPanel(
                                new FlowLayout(
                                                FlowLayout.LEFT,
                                                20,
                                                0));

                ridePanel.setOpaque(
                                false);

                ridePanel.add(
                                rideNowRadio);

                ridePanel.add(
                                scheduleRadio);

                panel.add(
                                ridePanel,
                                gbc);

                // =====================================================
                // PUSH TO BOTTOM
                // =====================================================

                gbc.gridy++;

                gbc.weighty = 100;

                gbc.fill = GridBagConstraints.BOTH;

                panel.add(
                                Box.createGlue(),
                                gbc);

                // =====================================================
                // BOOK BUTTON
                // =====================================================

                gbc.gridy++;

                gbc.weighty = 0;

                gbc.fill = GridBagConstraints.HORIZONTAL;

                gbc.insets = new Insets(
                                15,
                                0,
                                0,
                                0);

                panel.add(
                                bookButton,
                                gbc);

                pickupField.setColumns(
                                20);

                destinationField.setColumns(
                                20);

                return panel;
        }

        // =========================================================
        // CREATE LABEL
        // =========================================================

        private JLabel createLabel(
                        String text) {

                JLabel label = new JLabel(
                                text);

                label.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                13));

                return label;
        }

        // =========================================================
        // CREATE INFO CARD
        // =========================================================

        private JPanel createInfoCard(
                        String title,
                        JLabel value) {

                JPanel card = new JPanel();

                card.setOpaque(
                                true);

                card.setBackground(
                                new Color(
                                                245,
                                                247,
                                                252));

                card.setBorder(
                                new EmptyBorder(
                                                10,
                                                12,
                                                10,
                                                12));

                card.setLayout(
                                new BoxLayout(
                                                card,
                                                BoxLayout.Y_AXIS));

                JLabel titleLabel = new JLabel(
                                title);

                titleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                12));

                titleLabel.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                card.add(
                                titleLabel);

                card.add(
                                Box.createVerticalStrut(
                                                5));

                card.add(
                                value);

                return card;
        }

        // =========================================================
        // LISTENERS
        // =========================================================

        private void registerListeners() {

                // -----------------------------------------------------
                // Book button
                // -----------------------------------------------------

                bookButton.addActionListener(
                                e -> bookRide());

                routeButton.addActionListener(
                                e -> calculateRoute());

                // -----------------------------------------------------
                // Vehicle change
                // -----------------------------------------------------

                vehicleBox.addActionListener(
                                e -> updateEstimate());

                // -----------------------------------------------------
                // Pickup typing
                // -----------------------------------------------------

                pickupField.getDocument()
                                .addDocumentListener(
                                                new DocumentListener() {

                                                        @Override
                                                        public void insertUpdate(
                                                                        DocumentEvent e) {

                                                                pickupTextChanged();
                                                        }

                                                        @Override
                                                        public void removeUpdate(
                                                                        DocumentEvent e) {

                                                                pickupTextChanged();
                                                        }

                                                        @Override
                                                        public void changedUpdate(
                                                                        DocumentEvent e) {

                                                                pickupTextChanged();
                                                        }
                                                });

                // -----------------------------------------------------
                // Destination typing
                // -----------------------------------------------------

                destinationField.getDocument()
                                .addDocumentListener(
                                                new DocumentListener() {

                                                        @Override
                                                        public void insertUpdate(
                                                                        DocumentEvent e) {

                                                                destinationTextChanged();
                                                        }

                                                        @Override
                                                        public void removeUpdate(
                                                                        DocumentEvent e) {

                                                                destinationTextChanged();
                                                        }

                                                        @Override
                                                        public void changedUpdate(
                                                                        DocumentEvent e) {

                                                                destinationTextChanged();
                                                        }
                                                });

                // -----------------------------------------------------
                // Ride type
                // -----------------------------------------------------

                rideNowRadio.addActionListener(
                                e -> updateBookingButton());

                scheduleRadio.addActionListener(
                                e -> updateBookingButton());
        }

        @Override
        public void addNotify() {
                super.addNotify();
                SwingUtilities.invokeLater(this::connectMapSelection);
        }

        private void connectMapSelection() {
                Component parent = getParent();
                while (parent != null) {
                        if (parent instanceof com.gomon.ui.user.DashboardHomePanel dashboard) {
                                dashboard.getMapPanel().setSelectionListener(this::handleMapClick);
                                return;
                        }
                        parent = parent.getParent();
                }
        }

        private void handleMapClick(org.openstreetmap.gui.jmapviewer.Coordinate coordinate) {
                if (routeInProgress) {
                        return;
                }
                if (selectedPickup == null || selectedDestination != null) {
                        updatingFromMap = true;
                        pickupField.setText(formatCoordinate(coordinate));
                        destinationField.setText("");
                        updatingFromMap = false;
                        selectedPickup = new GeoPoint(coordinate.getLat(), coordinate.getLon());
                        selectedDestination = null;
                        currentRoute = null;
                        updateEstimate();
                        return;
                }

                updatingFromMap = true;
                destinationField.setText(formatCoordinate(coordinate));
                updatingFromMap = false;
                selectedDestination = new GeoPoint(coordinate.getLat(), coordinate.getLon());
                calculateRoute();
        }

        private String formatCoordinate(org.openstreetmap.gui.jmapviewer.Coordinate coordinate) {
                return String.format("Map pin: %.6f, %.6f", coordinate.getLat(), coordinate.getLon());
        }

        private void pickupTextChanged() {
                if (!updatingFromMap) {
                        selectedPickup = null;
                        currentRoute = null;
                }
                updateEstimate();
        }

        private void destinationTextChanged() {
                if (!updatingFromMap) {
                        selectedDestination = null;
                        currentRoute = null;
                }
                updateEstimate();
        }

        private void calculateRoute() {
                String pickup = pickupField.getText();
                String destination = destinationField.getText();
                if (pickup == null || pickup.isBlank()) {
                        showValidation("Please enter a pickup location or click the map.");
                        pickupField.requestFocus();
                        return;
                }
                if (destination == null || destination.isBlank()) {
                        showValidation("Please enter a destination or click the map.");
                        destinationField.requestFocus();
                        return;
                }
                if (pickup.trim().equalsIgnoreCase(destination.trim())) {
                        showValidation("Pickup and destination cannot be the same.");
                        return;
                }

                final GeoPoint pickupSnapshot = selectedPickup;
                final GeoPoint destinationSnapshot = selectedDestination;
                routeInProgress = true;
                routeButton.setEnabled(false);
                routeButton.setText("Calculating route...");

                new SwingWorker<RouteCalculation, Void>() {
                        @Override
                        protected RouteCalculation doInBackground() throws Exception {
                                GeoPoint pickupPoint = pickupSnapshot == null
                                        ? mapService.geocode(pickup.trim())
                                        : pickupSnapshot;
                                GeoPoint destinationPoint = destinationSnapshot == null
                                        ? mapService.geocode(destination.trim())
                                        : destinationSnapshot;
                                return new RouteCalculation(pickupPoint, destinationPoint,
                                        mapService.route(pickupPoint, destinationPoint));
                        }

                        @Override
                        protected void done() {
                                routeInProgress = false;
                                routeButton.setEnabled(true);
                                routeButton.setText("Search & Calculate Route");
                                try {
                                        RouteCalculation calculation = get();
                                        selectedPickup = calculation.pickup();
                                        selectedDestination = calculation.destination();
                                        currentRoute = calculation.route();
                                        updateEstimate();
                                        displayRoute(calculation);
                                } catch (Exception ex) {
                                        currentRoute = null;
                                        updateEstimate();
                                        Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                                        showValidation(cause instanceof MapServiceException
                                                ? cause.getMessage()
                                                : "Unable to calculate a route right now. Please try again.");
                                }
                        }
                }.execute();
        }

        private void displayRoute(RouteCalculation calculation) {
                Component parent = getParent();
                while (parent != null) {
                        if (parent instanceof com.gomon.ui.user.DashboardHomePanel dashboard) {
                                dashboard.getMapPanel().displayTrip(calculation.pickup(),
                                                calculation.destination(), calculation.route());
                                return;
                        }
                        parent = parent.getParent();
                }
        }

        private record RouteCalculation(GeoPoint pickup, GeoPoint destination,
                        RouteResult route) {
        }

        // =========================================================
        // ESTIMATE
        // =========================================================

        private void updateEstimate() {

                String pickup = pickupField.getText();

                String destination = destinationField.getText();

                String vehicle = String.valueOf(
                                vehicleBox.getSelectedItem());

                // -----------------------------------------------------
                // Empty route
                // -----------------------------------------------------

                if (pickup == null
                                ||
                                pickup.isBlank()
                                ||
                                destination == null
                                ||
                                destination.isBlank()) {

                        estimatedDistance = 0;

                        estimatedFare = 0;

                        fareValue.setText(
                                        "৳0.00");

                        timeValue.setText(
                                        "—");

                        return;
                }

                // -----------------------------------------------------
                // Same location
                // -----------------------------------------------------

                if (pickup.trim()
                                .equalsIgnoreCase(
                                                destination.trim())) {

                        estimatedDistance = 0;

                        estimatedFare = 0;

                        fareValue.setText(
                                        "৳0.00");

                        timeValue.setText(
                                        "—");

                        return;
                }

                if (currentRoute == null) {
                        estimatedDistance = 0;
                        estimatedFare = 0;
                        fareValue.setText("—");
                        timeValue.setText("Search route first");
                        return;
                }

                estimatedDistance = currentRoute.distanceKm();
                estimatedFare = rideService.estimateFare(vehicle, estimatedDistance);
                fareValue.setText(String.format("৳%.2f", estimatedFare));
                timeValue.setText(String.format("%.2f km · %.0f min",
                                estimatedDistance, currentRoute.durationMinutes()));
        }

        // =========================================================
        // BOOK RIDE
        // =========================================================

        private void bookRide() {

                // -----------------------------------------------------
                // Get current user
                // -----------------------------------------------------

                User user = SessionManager.getCurrentUser();

                if (user == null
                                ||
                                user.getId() <= 0) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Please login first to book a ride.",
                                        "Login Required",
                                        JOptionPane.WARNING_MESSAGE);

                        return;
                }

                // -----------------------------------------------------
                // Pickup
                // -----------------------------------------------------

                String pickup = pickupField.getText();

                // -----------------------------------------------------
                // Destination
                // -----------------------------------------------------

                String destination = destinationField.getText();

                // -----------------------------------------------------
                // Vehicle
                // -----------------------------------------------------

                String vehicle = String.valueOf(
                                vehicleBox.getSelectedItem());

                // =====================================================
                // VALIDATION
                // =====================================================

                if (pickup == null
                                ||
                                pickup.isBlank()) {

                        showValidation(
                                        "Please enter your pickup location.");

                        pickupField.requestFocus();

                        return;
                }

                if (destination == null
                                ||
                                destination.isBlank()) {

                        showValidation(
                                        "Please enter your destination.");

                        destinationField.requestFocus();

                        return;
                }

                if (pickup.trim()
                                .equalsIgnoreCase(
                                                destination.trim())) {

                        showValidation(
                                        "Pickup and destination cannot be the same.");

                        destinationField.requestFocus();

                        return;
                }

                if (vehicle == null
                                ||
                                vehicle.isBlank()) {

                        showValidation(
                                        "Please select a vehicle type.");

                        return;
                }

                // -----------------------------------------------------
                // Schedule
                // -----------------------------------------------------

                if (scheduleRadio.isSelected()) {

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Schedule Ride UI is ready, but scheduled ride "
                                                        + "database support is not yet available.",
                                        "Schedule Ride",
                                        JOptionPane.INFORMATION_MESSAGE);

                        return;
                }

                // =====================================================
                // UPDATE ESTIMATE
                // =====================================================

                updateEstimate();

                if (currentRoute == null || estimatedFare <= 0
                                || selectedPickup == null || selectedDestination == null) {

                        showValidation(
                                        "Search and calculate a valid road route before booking.");

                        return;
                }

                // =====================================================
                // CONFIRMATION
                // =====================================================

                int confirmation = JOptionPane.showConfirmDialog(
                                this,

                                createConfirmationMessage(
                                                pickup,
                                                destination,
                                                vehicle),

                                "Confirm Ride",

                                JOptionPane.YES_NO_OPTION,

                                JOptionPane.QUESTION_MESSAGE);

                if (confirmation != JOptionPane.YES_OPTION) {

                        return;
                }

                // =====================================================
                // DISABLE BUTTON
                // =====================================================

                setBookingState(
                                true);

                final GeoPoint pickupPoint = selectedPickup;
                final GeoPoint destinationPoint = selectedDestination;
                final double distanceKm = currentRoute.distanceKm();

                // =====================================================
                // DATABASE OPERATION
                // =====================================================

                new SwingWorker<Integer, Void>() {

                        @Override
                        protected Integer doInBackground() {

                                // -------------------------------------------------
                                // Validate and create ride atomically off the EDT
                                // -------------------------------------------------

                                return rideService.bookRide(
                                                user.getId(),
                                                pickup.trim(),
                                                destination.trim(),
                                                vehicle,
                                                pickupPoint,
                                                destinationPoint,
                                                distanceKm);
                        }

                        @Override
                        protected void done() {

                                try {

                                        int rideId = get();

                                        // =============================================
                                        // ACTIVE RIDE EXISTS
                                        // =============================================

                                        if (rideId == -2) {

                                                JOptionPane.showMessageDialog(
                                                                BookRidePanel.this,

                                                                "You already have an active ride.\n"
                                                                                + "Please complete or cancel it before "
                                                                                + "booking another ride.",

                                                                "Active Ride",

                                                                JOptionPane.WARNING_MESSAGE);

                                                return;
                                        }

                                        // =============================================
                                        // FAILED
                                        // =============================================

                                        if (rideId <= 0) {

                                                JOptionPane.showMessageDialog(
                                                                BookRidePanel.this,

                                                                "Ride booking failed.\n"
                                                                                + "Please check your database connection "
                                                                                + "and try again.",

                                                                "Booking Failed",

                                                                JOptionPane.ERROR_MESSAGE);

                                                return;
                                        }

                                        // =============================================
                                        // SUCCESS
                                        // =============================================

                                        JOptionPane.showMessageDialog(
                                                        BookRidePanel.this,

                                                        "Ride booked successfully!\n\n"
                                                                        + "Ride ID: #"
                                                                        + rideId
                                                                        + "\n"
                                                                        + "Status: REQUESTED\n"
                                                                        + "Estimated Fare: "
                                                                        + String.format(
                                                                                        "৳%.2f",
                                                                                        estimatedFare),

                                                        "Ride Booked",

                                                        JOptionPane.INFORMATION_MESSAGE);

                                        // -------------------------------------------------
                                        // Reset form
                                        // -------------------------------------------------

                                        resetForm();

                                        // -------------------------------------------------
                                        // Notify parent dashboard
                                        // -------------------------------------------------

                                        refreshParentDashboard();

                                } catch (Exception ex) {

                                        ex.printStackTrace();

                                        JOptionPane.showMessageDialog(
                                                        BookRidePanel.this,

                                                        "An unexpected error occurred while "
                                                                        + "booking the ride.\n\n"
                                                                        + ex.getMessage(),

                                                        "Booking Error",

                                                        JOptionPane.ERROR_MESSAGE);

                                } finally {

                                        setBookingState(
                                                        false);
                                }
                        }

                }.execute();
        }

        // =========================================================
        // CONFIRMATION MESSAGE
        // =========================================================

        private String createConfirmationMessage(
                        String pickup,
                        String destination,
                        String vehicle) {

                return "Pickup: "
                                + pickup.trim()
                                + "\n"
                                + "Destination: "
                                + destination.trim()
                                + "\n"
                                + "Vehicle: "
                                + vehicle
                                + "\n"
                                + "Distance: "
                                + String.format("%.2f km", estimatedDistance)
                                + "\n"
                                + "Estimated Fare: "
                                + String.format(
                                                "৳%.2f",
                                                estimatedFare)
                                + "\n"
                                + "Estimated Time: "
                                + (currentRoute == null
                                                ? "Unavailable"
                                                : String.format("%.0f min", currentRoute.durationMinutes()))
                                + "\n\n"
                                + "Do you want to book this ride?";
        }

        // =========================================================
        // REFRESH PARENT DASHBOARD
        // =========================================================

        private void refreshParentDashboard() {

                java.awt.Window window = SwingUtilities.getWindowAncestor(
                                this);

                if (window == null) {

                        return;
                }

                // -----------------------------------------------------
                // DashboardHomePanel is the parent component.
                // Refresh is handled safely through the component tree.
                // -----------------------------------------------------

                Component parent = getParent();

                while (parent != null) {

                        if (parent instanceof com.gomon.ui.user.DashboardHomePanel) {

                                com.gomon.ui.user.DashboardHomePanel dashboard = (com.gomon.ui.user.DashboardHomePanel) parent;

                                dashboard.refreshDashboard();

                                return;
                        }

                        parent = parent.getParent();
                }

                if (window instanceof com.gomon.ui.user.UserDashboard userDashboard) {
                        userDashboard.refreshDashboardData();
                }
        }

        // =========================================================
        // RESET FORM
        // =========================================================

        public void resetForm() {

                pickupField.setText(
                                "");

                destinationField.setText(
                                "");

                vehicleBox.setSelectedIndex(
                                0);

                rideNowRadio.setSelected(
                                true);

                estimatedFare = 0;

                estimatedDistance = 0;

                selectedPickup = null;

                selectedDestination = null;

                currentRoute = null;

                fareValue.setText(
                                "৳0.00");

                timeValue.setText(
                                "—");

                updateBookingButton();
        }

        // =========================================================
        // BOOKING BUTTON STATE
        // =========================================================

        private void setBookingState(
                        boolean booking) {

                bookButton.setEnabled(
                                !booking);

                routeButton.setEnabled(
                                !booking && !routeInProgress);

                if (booking) {

                        bookButton.setText(
                                        "Booking...");

                } else {

                        updateBookingButton();
                }
        }

        // =========================================================
        // BUTTON TEXT
        // =========================================================

        private void updateBookingButton() {

                if (scheduleRadio.isSelected()) {

                        bookButton.setText(
                                        "Schedule Ride");

                } else {

                        bookButton.setText(
                                        "Book Ride");
                }
        }

        // =========================================================
        // VALIDATION MESSAGE
        // =========================================================

        private void showValidation(
                        String message) {

                JOptionPane.showMessageDialog(
                                this,
                                message,
                                "Invalid Ride Information",
                                JOptionPane.WARNING_MESSAGE);
        }

        // =========================================================
        // COMPONENT SIZE
        // =========================================================

        private void configureField(
                        JComponent component) {

                component.setPreferredSize(
                                new Dimension(
                                                100,
                                                42));

                component.setMinimumSize(
                                new Dimension(
                                                100,
                                                42));

                component.setMaximumSize(
                                new Dimension(
                                                Short.MAX_VALUE,
                                                42));
        }

        // =========================================================
        // PUBLIC UPDATE METHODS
        // =========================================================

        public void setEstimatedFare(
                        String fare) {

                fareValue.setText(
                                fare);
        }

        public void setEstimatedTime(
                        String time) {

                timeValue.setText(
                                time);
        }

        // =========================================================
        // GETTERS
        // =========================================================

        public DashboardTextField getPickupField() {

                return pickupField;
        }

        public DashboardTextField getDestinationField() {

                return destinationField;
        }

        public JComboBox<String> getVehicleBox() {

                return vehicleBox;
        }

        public RoundedButton getBookButton() {

                return bookButton;
        }

        public JRadioButton getRideNowRadio() {

                return rideNowRadio;
        }

        public JRadioButton getScheduleRadio() {

                return scheduleRadio;
        }

        public double getEstimatedFare() {

                return estimatedFare;
        }

        public double getEstimatedDistance() {

                return estimatedDistance;
        }
}
