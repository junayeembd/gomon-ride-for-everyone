package com.gomon.ui.admin.panels;

import com.gomon.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class RideMonitoringPanel extends JPanel {

    private static final Color BG = new Color(245, 247, 251);

    private static final Color CARD = Color.WHITE;

    private static final Color TEXT = new Color(35, 35, 50);

    private static final Color MUTED = new Color(110, 110, 125);

    private static final Color GREEN = new Color(39, 174, 96);

    private static final Color BLUE = new Color(52, 152, 219);

    private static final Color ORANGE = new Color(230, 126, 34);

    private static final Color RED = new Color(231, 76, 60);

    private static final Color PURPLE = new Color(98, 71, 255);

    private JTable rideTable;

    private DefaultTableModel model;

    private JComboBox<String> filter;

    private JLabel activeLabel;
    private JLabel requestedLabel;
    private JLabel startedLabel;
    private JLabel emergencyLabel;

    public RideMonitoringPanel() {

        setLayout(new BorderLayout());

        setBackground(BG);

        add(
                createContent(),
                BorderLayout.CENTER);

        loadMonitoringData();
    }

    // =====================================================
    // CONTENT
    // =====================================================

    private JPanel createContent() {

        JPanel main = new JPanel(new BorderLayout());

        main.setBackground(BG);

        main.setBorder(
                new EmptyBorder(
                        25,
                        28,
                        25,
                        28));

        JPanel content = new JPanel();

        content.setBackground(BG);

        content.setLayout(
                new BoxLayout(
                        content,
                        BoxLayout.Y_AXIS));

        content.add(createHeader());

        content.add(
                Box.createVerticalStrut(20));

        content.add(createStatistics());

        content.add(
                Box.createVerticalStrut(20));

        content.add(createToolbar());

        content.add(
                Box.createVerticalStrut(15));

        content.add(createTableCard());

        JScrollPane scroll = new JScrollPane(content);

        scroll.setBorder(null);

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.getVerticalScrollBar()
                .setUnitIncrement(18);

        main.add(
                scroll,
                BorderLayout.CENTER);

        return main;
    }

    // =====================================================
    // HEADER
    // =====================================================

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setOpaque(false);

        JLabel title = new JLabel(
                "Ride Monitoring");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        27));

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Monitor active rides and ride activity in real time.");

        subtitle.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        13));

        subtitle.setForeground(MUTED);

        JPanel text = new JPanel();

        text.setOpaque(false);

        text.setLayout(
                new BoxLayout(
                        text,
                        BoxLayout.Y_AXIS));

        text.add(title);

        text.add(
                Box.createVerticalStrut(5));

        text.add(subtitle);

        panel.add(
                text,
                BorderLayout.WEST);

        return panel;
    }

    // =====================================================
    // STATISTICS
    // =====================================================

    private JPanel createStatistics() {

        JPanel panel = new JPanel(
                new GridLayout(
                        1,
                        4,
                        15,
                        0));

        panel.setOpaque(false);

        activeLabel = new JLabel("0");

        requestedLabel = new JLabel("0");

        startedLabel = new JLabel("0");

        emergencyLabel = new JLabel("0");

        panel.add(
                createStatCard(
                        "Active Rides",
                        activeLabel,
                        GREEN));

        panel.add(
                createStatCard(
                        "Requested",
                        requestedLabel,
                        ORANGE));

        panel.add(
                createStatCard(
                        "Started",
                        startedLabel,
                        BLUE));

        panel.add(
                createStatCard(
                        "Emergency / SOS",
                        emergencyLabel,
                        RED));

        return panel;
    }

    private JPanel createStatCard(
            String title,
            JLabel value,
            Color accent) {

        JPanel card = new JPanel();

        card.setBackground(CARD);

        card.setLayout(
                new BoxLayout(
                        card,
                        BoxLayout.Y_AXIS));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        230,
                                        232,
                                        238)),
                        new EmptyBorder(
                                15,
                                18,
                                15,
                                18)));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12));

        titleLabel.setForeground(MUTED);

        value.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        25));

        value.setForeground(accent);

        card.add(titleLabel);

        card.add(
                Box.createVerticalStrut(7));

        card.add(value);

        return card;
    }

    // =====================================================
    // TOOLBAR
    // =====================================================

    private JPanel createToolbar() {

        JPanel card = new JPanel(
                new BorderLayout());

        card.setBackground(CARD);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        230,
                                        232,
                                        238)),
                        new EmptyBorder(
                                12,
                                15,
                                12,
                                15)));

        JPanel left = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        8,
                        0));

        left.setOpaque(false);

        JLabel label = new JLabel(
                "Monitor:");

        label.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12));

        filter = new JComboBox<>(
                new String[] {
                        "All Active",
                        "Requested",
                        "Accepted",
                        "On the Way",
                        "Started"
                });

        filter.setPreferredSize(
                new Dimension(
                        145,
                        38));

        filter.addActionListener(
                e -> loadMonitoringData());

        left.add(label);

        left.add(filter);

        JButton refresh = createButton(
                "Refresh",
                PURPLE);

        refresh.addActionListener(
                e -> loadMonitoringData());

        JButton emergency = createButton(
                "Emergency",
                RED);

        emergency.addActionListener(
                e -> showEmergencyRides());

        JPanel right = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        8,
                        0));

        right.setOpaque(false);

        right.add(refresh);

        right.add(emergency);

        card.add(
                left,
                BorderLayout.WEST);

        card.add(
                right,
                BorderLayout.EAST);

        return card;
    }

    // =====================================================
    // TABLE
    // =====================================================

    private JPanel createTableCard() {

        JPanel card = new JPanel(
                new BorderLayout());

        card.setBackground(CARD);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        230,
                                        232,
                                        238)),
                        new EmptyBorder(
                                12,
                                12,
                                12,
                                12)));

        String[] columns = {
                "Ride ID",
                "Passenger",
                "Driver",
                "Pickup",
                "Destination",
                "Fare",
                "Distance",
                "Status",
                "SOS",
                "Action"
        };

        model = new DefaultTableModel(
                columns,
                0) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {

                return column == 9;
            }
        };

        rideTable = new JTable(model);

        rideTable.setRowHeight(52);

        rideTable.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12));

        rideTable.getTableHeader()
                .setFont(
                        new Font(
                                "Segoe UI",
                                Font.BOLD,
                                12));

        rideTable.getTableHeader()
                .setPreferredSize(
                        new Dimension(
                                0,
                                42));

        rideTable.setShowGrid(false);

        rideTable.setIntercellSpacing(
                new Dimension(0, 1));

        int[] widths = {
                55,
                120,
                120,
                170,
                170,
                70,
                75,
                105,
                55,
                90
        };

        for (int i = 0; i < widths.length; i++) {

            rideTable
                    .getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(
                            widths[i]);
        }

        rideTable
                .getColumnModel()
                .getColumn(7)
                .setCellRenderer(
                        new StatusRenderer());

        rideTable
                .getColumnModel()
                .getColumn(8)
                .setCellRenderer(
                        new SOSRenderer());

        rideTable
                .getColumnModel()
                .getColumn(9)
                .setCellRenderer(
                        new ActionRenderer());

        rideTable
                .getColumnModel()
                .getColumn(9)
                .setCellEditor(
                        new ActionEditor(
                                new JCheckBox()));

        JScrollPane scroll = new JScrollPane(
                rideTable);

        scroll.setBorder(null);

        scroll.setPreferredSize(
                new Dimension(
                        0,
                        500));

        card.add(
                scroll,
                BorderLayout.CENTER);

        return card;
    }

    // =====================================================
    // LOAD DATA
    // =====================================================

    private void loadMonitoringData() {

        if (model == null) {
            return;
        }

        model.setRowCount(0);

        String selected = filter == null
                ? "All Active"
                : String.valueOf(
                        filter.getSelectedItem());

        StringBuilder sql = new StringBuilder(
                """
                        SELECT
                            r.id,
                            u.full_name AS passenger_name,
                            d.full_name AS driver_name,
                            r.pickup_location AS pickup,
                            r.drop_location,
                            COALESCE(r.final_fare, r.estimated_fare) AS fare,
                            r.distance,
                            r.ride_status
                        FROM rides r
                        LEFT JOIN account u
                            ON r.user_account_id = u.id
                        LEFT JOIN account d
                            ON r.driver_account_id = d.id
                        WHERE r.ride_status IN
                        (
                            'REQUESTED',
                            'ACCEPTED',
                            'DRIVER_ON_WAY',
                            'STARTED'
                        )
                        """);

        if (!"All Active".equals(selected)) {

            sql.append(
                    " AND r.ride_status=? ");
        }

        sql.append(
                " ORDER BY r.id DESC");

        int active = 0;
        int requested = 0;
        int started = 0;

        try (
                Connection con = getConnection();

                PreparedStatement ps = con.prepareStatement(
                        sql.toString())) {

            if (!"All Active".equals(selected)) {

                ps.setString(
                        1,
                        toDatabaseStatus(selected));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                int id = rs.getInt("id");

                String passenger = safe(
                        rs.getString(
                                "passenger_name"));

                String driver = safe(
                        rs.getString(
                                "driver_name"));

                if (driver.isEmpty()) {
                    driver = "Unassigned";
                }

                String pickup = safe(
                        rs.getString(
                                "pickup"));

                String destination = safe(
                        rs.getString(
                                "drop_location"));

                String fare = safe(
                        rs.getString(
                                "fare"));

                String distance = safe(
                        rs.getString(
                                "distance"));

                String databaseStatus = safe(
                        rs.getString(
                                "ride_status"));
                String status = toReadableStatus(databaseStatus);

                /*
                 * SOS column is currently shown as
                 * "No" because the current rides query
                 * does not contain an SOS field.
                 *
                 * When the emergency/SOS table or field
                 * is connected, this will be replaced
                 * with the actual value.
                 */

                String sos = "No";

                model.addRow(
                        new Object[] {
                                id,
                                passenger,
                                driver,
                                pickup,
                                destination,
                                fare,
                                distance,
                                status,
                                sos,
                                "View"
                        });

                active++;

                if ("REQUESTED".equals(toDatabaseStatus(databaseStatus))) {

                    requested++;
                }

                if ("STARTED".equals(toDatabaseStatus(databaseStatus))) {

                    started++;
                }
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load active rides.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        activeLabel.setText(
                String.valueOf(active));

        requestedLabel.setText(
                String.valueOf(requested));

        startedLabel.setText(
                String.valueOf(started));

        emergencyLabel.setText("0");
    }

    // =====================================================
    // VIEW RIDE
    // =====================================================

    private void viewRide(int rideId) {

        String sql = """
                        SELECT
                            r.id,
                            u.full_name AS passenger_name,
                            d.full_name AS driver_name,
                            r.pickup_location AS pickup,
                            r.drop_location,
                            COALESCE(r.final_fare, r.estimated_fare) AS fare,
                            r.distance,
                            r.ride_status
                        FROM rides r
                LEFT JOIN account u
                    ON r.user_account_id=u.id
                LEFT JOIN account d
                    ON r.driver_account_id=d.id
                WHERE r.id=?
                """;

        try (
                Connection con = getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(
                    1,
                    rideId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Ride not found.",
                        "Not Found",
                        JOptionPane.WARNING_MESSAGE);

                    return;
                }

            JPanel info = new JPanel(
                    new GridLayout(
                            0,
                            2,
                            12,
                            10));

            info.setBorder(
                    new EmptyBorder(
                            15,
                            15,
                            15,
                            15));

            addInfo(
                    info,
                    "Ride ID",
                    String.valueOf(
                            rs.getInt("id")));

            addInfo(
                    info,
                    "Passenger",
                    rs.getString(
                            "passenger_name"));

            addInfo(
                    info,
                    "Driver",
                    rs.getString(
                            "driver_name"));

            addInfo(
                    info,
                    "Pickup",
                    rs.getString(
                            "pickup"));

            addInfo(
                    info,
                    "Destination",
                    rs.getString(
                            "drop_location"));

            addInfo(
                    info,
                    "Fare",
                    rs.getString(
                            "fare"));

            addInfo(
                    info,
                    "Distance",
                    rs.getString(
                            "distance"));

            addInfo(
                    info,
                    "Status",
                    toReadableStatus(rs.getString("ride_status")));

            JOptionPane.showMessageDialog(
                    this,
                    info,
                    "Live Ride Details",
            JOptionPane.PLAIN_MESSAGE);

            }
        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load ride details.\n\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================
    // EMERGENCY
    // =====================================================

    private void showEmergencyRides() {

        JOptionPane.showMessageDialog(
                this,
                "No emergency/SOS ride is currently detected.",
                "Emergency Center",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================
    // INFO
    // =====================================================

    private void addInfo(
            JPanel panel,
            String label,
            String value) {

        JLabel l = new JLabel(
                label + ":");

        l.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12));

        JLabel v = new JLabel(
                safe(value));

        panel.add(l);
        panel.add(v);
    }

    // =====================================================
    // STATUS RENDERER
    // =====================================================

    private class StatusRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focused,
                int row,
                int column) {

            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table,
                    value,
                    selected,
                    focused,
                    row,
                    column);

            label.setHorizontalAlignment(
                    JLabel.CENTER);

            label.setFont(
                    new Font(
                            "Segoe UI",
                            Font.BOLD,
                            10));

            String status = String.valueOf(value);

            if (status.equalsIgnoreCase(
                    "Started")) {

                label.setForeground(GREEN);

            } else if (status.equalsIgnoreCase(
                    "On the Way")) {

                label.setForeground(BLUE);

            } else if (status.equalsIgnoreCase(
                    "Requested")) {

                label.setForeground(ORANGE);

            } else {

                label.setForeground(PURPLE);
            }

            return label;
        }
    }

    // =====================================================
    // SOS RENDERER
    // =====================================================

    private class SOSRenderer
            extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focused,
                int row,
                int column) {

            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table,
                    value,
                    selected,
                    focused,
                    row,
                    column);

            label.setHorizontalAlignment(
                    JLabel.CENTER);

            label.setFont(
                    new Font(
                            "Segoe UI",
                            Font.BOLD,
                            11));

            if ("YES".equalsIgnoreCase(
                    String.valueOf(value))) {

                label.setForeground(RED);

            } else {

                label.setForeground(GREEN);
            }

            return label;
        }
    }

    // =====================================================
    // ACTION RENDERER
    // =====================================================

    private class ActionRenderer
            extends JPanel
            implements javax.swing.table.TableCellRenderer {

        ActionRenderer() {

            setOpaque(true);

            setLayout(
                    new FlowLayout(
                            FlowLayout.CENTER,
                            3,
                            7));

            JButton button = smallButton(
                    "View",
                    PURPLE);

            add(button);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focused,
                int row,
                int column) {

            setBackground(
                    selected
                            ? table
                                    .getSelectionBackground()
                            : Color.WHITE);

            return this;
        }
    }

    // =====================================================
    // ACTION EDITOR
    // =====================================================

    private class ActionEditor
            extends DefaultCellEditor {

        private final JPanel panel = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER,
                        3,
                        7));

        private final JButton view = smallButton(
                "View",
                PURPLE);

        ActionEditor(
                JCheckBox checkBox) {

            super(checkBox);

            panel.setBackground(
                    Color.WHITE);

            panel.add(view);

            view.addActionListener(
                    e -> {

                        int row = rideTable
                                .getEditingRow();

                        if (row < 0)
                            return;

                        int id = (int) model
                                .getValueAt(
                                        row,
                                        0);

                        stopCellEditing();

                        viewRide(id);
                    });
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable table,
                Object value,
                boolean selected,
                int row,
                int column) {

            return panel;
        }

        @Override
        public Object getCellEditorValue() {

            return "View";
        }
    }

    // =====================================================
    // BUTTONS
    // =====================================================

    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setPreferredSize(
                new Dimension(
                        95,
                        38));

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12));

        button.setFocusPainted(false);

        return button;
    }

    private JButton smallButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setPreferredSize(
                new Dimension(
                        58,
                        28));

        button.setBackground(color);

        button.setForeground(Color.WHITE);

        button.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        10));

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        return button;
    }

    private String safe(
            String value) {

        return value == null
                ? ""
                : value;
    }

    private Connection getConnection() throws SQLException {

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }

        return connection;
    }

    private String toReadableStatus(String status) {

        if (status == null || status.isBlank()) {
            return "Unknown";
        }

        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            case "REQUESTED" -> "Requested";
            case "ACCEPTED" -> "Accepted";
            case "DRIVER_ON_WAY" -> "On the Way";
            case "STARTED" -> "Started";
            case "COMPLETED" -> "Completed";
            case "CANCELLED" -> "Cancelled";
            default -> status;
        };
    }

    private String toDatabaseStatus(String status) {

        if (status == null || status.isBlank()) {
            return "";
        }

        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            case "REQUESTED" -> "REQUESTED";
            case "ACCEPTED" -> "ACCEPTED";
            case "ON THE WAY", "DRIVER ON WAY", "DRIVER_ON_WAY" -> "DRIVER_ON_WAY";
            case "STARTED" -> "STARTED";
            case "COMPLETED" -> "COMPLETED";
            case "CANCELLED" -> "CANCELLED";
            default -> status.trim().toUpperCase(Locale.ROOT);
        };
    }
}
