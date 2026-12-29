package com.gomon.ui.admin.panels;

import com.gomon.database.DatabaseConnection;
import com.gomon.dao.RideDAO;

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

public class RideManagementPanel extends JPanel {

    private static final Color BG = new Color(245, 247, 251);

    private static final Color CARD = Color.WHITE;

    private static final Color TEXT = new Color(35, 35, 50);

    private static final Color MUTED = new Color(110, 110, 125);

    private static final Color PURPLE = new Color(98, 71, 255);

    private static final Color GREEN = new Color(39, 174, 96);

    private static final Color RED = new Color(231, 76, 60);

    private static final Color ORANGE = new Color(230, 126, 34);

    private static final Color BLUE = new Color(52, 152, 219);

    private JTable rideTable;

    private DefaultTableModel model;

    private JTextField searchField;

    private JComboBox<String> statusFilter;

    private JLabel totalLabel;
    private JLabel requestedLabel;
    private JLabel activeLabel;
    private JLabel completedLabel;
    private JLabel cancelledLabel;

    public RideManagementPanel() {

        setLayout(new BorderLayout());

        setBackground(BG);

        add(
                createMainContent(),
                BorderLayout.CENTER);

        loadRides();
    }

    // =========================================================
    // MAIN CONTENT
    // =========================================================

    private JPanel createMainContent() {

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

        content.add(createSearchPanel());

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

    // =========================================================
    // HEADER
    // =========================================================

    private JPanel createHeader() {

        JPanel panel = new JPanel(
                new BorderLayout());

        panel.setOpaque(false);

        JLabel title = new JLabel(
                "Ride Management");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        27));

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Manage and monitor all GOMON rides.");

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

    // =========================================================
    // STATISTICS
    // =========================================================

    private JPanel createStatistics() {

        JPanel panel = new JPanel(
                new GridLayout(
                        1,
                        5,
                        12,
                        0));

        panel.setOpaque(false);

        totalLabel = new JLabel("0");

        requestedLabel = new JLabel("0");

        activeLabel = new JLabel("0");

        completedLabel = new JLabel("0");

        cancelledLabel = new JLabel("0");

        panel.add(
                createStatCard(
                        "Total Rides",
                        totalLabel));

        panel.add(
                createStatCard(
                        "Requested",
                        requestedLabel));

        panel.add(
                createStatCard(
                        "Active",
                        activeLabel));

        panel.add(
                createStatCard(
                        "Completed",
                        completedLabel));

        panel.add(
                createStatCard(
                        "Cancelled",
                        cancelledLabel));

        return panel;
    }

    private JPanel createStatCard(
            String title,
            JLabel value) {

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

        value.setForeground(TEXT);

        card.add(titleLabel);

        card.add(
                Box.createVerticalStrut(7));

        card.add(value);

        return card;
    }

    // =========================================================
    // SEARCH
    // =========================================================

    private JPanel createSearchPanel() {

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

        searchField = new JTextField();

        searchField.setPreferredSize(
                new Dimension(
                        320,
                        38));

        searchField.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        13));

        searchField.setToolTipText(
                "Search passenger, driver, pickup or destination");

        JButton search = createButton(
                "Search",
                PURPLE);

        search.addActionListener(
                e -> loadRides());

        JButton refresh = createButton(
                "Refresh",
                new Color(
                        90,
                        95,
                        110));

        refresh.addActionListener(
                e -> {

                    searchField.setText("");

                    statusFilter.setSelectedIndex(0);

                    loadRides();
                });

        left.add(searchField);

        left.add(search);

        left.add(refresh);

        JPanel right = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        6,
                        0));

        right.setOpaque(false);

        JLabel label = new JLabel("Status:");

        label.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12));

        statusFilter = new JComboBox<>(
                new String[] {
                        "All",
                        "Requested",
                        "Accepted",
                        "On the Way",
                        "Started",
                        "Completed",
                        "Cancelled"
                });

        statusFilter.setPreferredSize(
                new Dimension(
                        145,
                        38));

        statusFilter.addActionListener(
                e -> loadRides());

        right.add(label);

        right.add(statusFilter);

        card.add(
                left,
                BorderLayout.WEST);

        card.add(
                right,
                BorderLayout.EAST);

        return card;
    }

    // =========================================================
    // TABLE
    // =========================================================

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
                "ID",
                "Passenger",
                "Driver",
                "Pickup",
                "Destination",
                "Fare",
                "Distance",
                "Status",
                "Actions"
        };

        model = new DefaultTableModel(
                columns,
                0) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {

                return column == 8;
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

        rideTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        int[] widths = {
                45,
                120,
                120,
                180,
                180,
                80,
                80,
                105,
                190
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
                        new ActionRenderer());

        rideTable
                .getColumnModel()
                .getColumn(8)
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

    // =========================================================
    // LOAD RIDES
    // =========================================================

    private void loadRides() {

        if (model == null) {
            return;
        }

        model.setRowCount(0);

        String search = searchField == null
                ? ""
                : searchField
                        .getText()
                        .trim();

        String status = statusFilter == null
                ? "All"
                : String.valueOf(
                        statusFilter
                                .getSelectedItem());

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
                        WHERE 1=1
                        """);

        if (!search.isEmpty()) {

            sql.append(
                    """
                            AND (
                                u.full_name LIKE ?
                                OR d.full_name LIKE ?
                                OR r.pickup_location LIKE ?
                                OR r.drop_location LIKE ?
                            )
                            """);
        }

        if (!"All".equals(status)) {

            sql.append(
                    " AND r.ride_status=? ");
        }

        sql.append(
                " ORDER BY r.id DESC");

        int total = 0;
        int requested = 0;
        int active = 0;
        int completed = 0;
        int cancelled = 0;

        try (
                Connection con = getConnection();

                PreparedStatement ps = con.prepareStatement(
                        sql.toString())) {

            int index = 1;

            if (!search.isEmpty()) {

                String keyword = "%" + search + "%";

                ps.setString(
                        index++,
                        keyword);

                ps.setString(
                        index++,
                        keyword);

                ps.setString(
                        index++,
                        keyword);

                ps.setString(
                        index++,
                        keyword);
            }

            if (!"All".equals(status)) {

                        ps.setString(
                        index,
                        toDatabaseStatus(status));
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

                String fare = rs.getString("fare");

                String distance = rs.getString("distance");

                String rideStatus = safe(
                        rs.getString(
                                "ride_status"));

                model.addRow(
                        new Object[] {
                                id,
                                passenger,
                                driver,
                                pickup,
                                destination,
                                fare,
                                distance,
                                toReadableStatus(rideStatus),
                                "Actions"
                        });

                total++;

                if ("REQUESTED".equals(toDatabaseStatus(rideStatus))) {

                    requested++;

                } else if ("ACCEPTED".equals(toDatabaseStatus(rideStatus))
                        || "DRIVER_ON_WAY".equals(toDatabaseStatus(rideStatus))
                        || "STARTED".equals(toDatabaseStatus(rideStatus))) {

                    active++;

                } else if ("COMPLETED".equals(toDatabaseStatus(rideStatus))) {

                    completed++;

                } else if ("CANCELLED".equals(toDatabaseStatus(rideStatus))) {

                    cancelled++;
                }
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load rides.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        totalLabel.setText(
                String.valueOf(total));

        requestedLabel.setText(
                String.valueOf(requested));

        activeLabel.setText(
                String.valueOf(active));

        completedLabel.setText(
                String.valueOf(completed));

        cancelledLabel.setText(
                String.valueOf(cancelled));
    }

    // =========================================================
    // VIEW RIDE
    // =========================================================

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

            ps.setInt(1, rideId);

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
                    rs.getString("fare"));

            addInfo(
                    info,
                    "Distance",
                    rs.getString("distance"));

            addInfo(
                    info,
                    "Status",
                    toReadableStatus(rs.getString("ride_status")));

            JOptionPane.showMessageDialog(
                    this,
                    info,
                    "Ride Details",
            JOptionPane.PLAIN_MESSAGE);

            }
        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load ride details.\n\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    // UPDATE STATUS
    // =========================================================

    private void updateRideStatus(
            int rideId,
            String currentStatus) {

        String[] statuses = {
                "Requested",
                "Accepted",
                "On the Way",
                "Started",
                "Completed",
                "Cancelled"
        };

        JComboBox<String> combo = new JComboBox<>(statuses);

        combo.setSelectedItem(
                currentStatus);

        JPanel panel = new JPanel(
                new BorderLayout(
                        10,
                        10));

        panel.add(
                new JLabel(
                        "Select new ride status:"),
                BorderLayout.NORTH);

        panel.add(
                combo,
                BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Update Ride Status",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String newStatus = String.valueOf(
                combo.getSelectedItem());

        String databaseStatus = toDatabaseStatus(newStatus);
        String timestampColumn = switch (databaseStatus) {
            case "ACCEPTED" -> "accepted_at";
            case "STARTED" -> "started_at";
            case "COMPLETED" -> "completed_at";
            case "CANCELLED" -> "cancelled_at";
            default -> null;
        };
        String sql = timestampColumn == null
                ? "UPDATE rides SET ride_status=? WHERE id=?"
                : "UPDATE rides SET ride_status=?, " + timestampColumn
                        + "=CURRENT_TIMESTAMP WHERE id=?";

        try (
                Connection con = getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(
                    1,
                    databaseStatus);

            ps.setInt(
                    2,
                    rideId);

            if (ps.executeUpdate() > 0) {

                notifyRideStatusAsync(rideId, databaseStatus);

                loadRides();
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to update ride status.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    // CANCEL RIDE (rides are retained for audit history)
    // =========================================================

    private void deleteRide(int rideId) {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Cancel this ride?\n"
                        + "The ride will be retained with CANCELLED status.",
                "Cancel Ride",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = """
                UPDATE rides
                SET ride_status=?, cancelled_at=CURRENT_TIMESTAMP
                WHERE id=?
                """;

        try (
                Connection con = getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(
                    1,
                    toDatabaseStatus("Cancelled"));

            ps.setInt(
                    2,
                    rideId);

            if (ps.executeUpdate() > 0) {

                notifyRideStatusAsync(rideId, "CANCELLED");

                loadRides();
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Failed to cancel ride.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    // INFO
    // =========================================================

    private void notifyRideStatusAsync(int rideId, String status) {
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                return new RideDAO().notifyRideStatusChange(rideId, status);
            }
        }.execute();
    }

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

    // =========================================================
    // STATUS RENDERER
    // =========================================================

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
                    "Completed")) {

                label.setForeground(GREEN);

            } else if (status.equalsIgnoreCase(
                    "Cancelled")) {

                label.setForeground(RED);

            } else if (status.equalsIgnoreCase(
                    "Requested")) {

                label.setForeground(ORANGE);

            } else {

                label.setForeground(BLUE);
            }

            return label;
        }
    }

    // =========================================================
    // ACTION RENDERER
    // =========================================================

    private class ActionRenderer
            extends JPanel
            implements javax.swing.table.TableCellRenderer {

        ActionRenderer() {

            setLayout(
                    new FlowLayout(
                            FlowLayout.CENTER,
                            3,
                            7));

            setOpaque(true);

            add(
                    smallButton(
                            "View",
                            PURPLE));

            add(
                    smallButton(
                            "Status",
                            BLUE));

            add(
                    smallButton(
                    "Cancel",
                            RED));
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

    // =========================================================
    // ACTION EDITOR
    // =========================================================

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

        private final JButton status = smallButton(
                "Status",
                BLUE);

        private final JButton delete = smallButton(
                "Cancel",
                RED);

        ActionEditor(
                JCheckBox checkBox) {

            super(checkBox);

            panel.setBackground(
                    Color.WHITE);

            panel.add(view);
            panel.add(status);
            panel.add(delete);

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

            status.addActionListener(
                    e -> {

                        int row = rideTable
                                .getEditingRow();

                        if (row < 0)
                            return;

                        int id = (int) model
                                .getValueAt(
                                        row,
                                        0);

                        String current = String.valueOf(
                                model
                                        .getValueAt(
                                                row,
                                                7));

                        stopCellEditing();

                        updateRideStatus(
                                id,
                                current);
                    });

            delete.addActionListener(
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

                        deleteRide(id);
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

            return "Actions";
        }
    }

    // =========================================================
    // BUTTON
    // =========================================================

    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setPreferredSize(
                new Dimension(
                        90,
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
