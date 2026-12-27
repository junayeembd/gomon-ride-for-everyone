package com.gomon.ui.admin.panels;

import com.gomon.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PaymentEarningsPanel extends JPanel {

    private static final Color BG = new Color(245, 247, 251);

    private static final Color CARD = Color.WHITE;

    private static final Color TEXT = new Color(35, 35, 50);

    private static final Color MUTED = new Color(110, 110, 125);

    private static final Color GREEN = new Color(39, 174, 96);

    private static final Color BLUE = new Color(52, 152, 219);

    private static final Color ORANGE = new Color(230, 126, 34);

    private static final Color RED = new Color(231, 76, 60);

    private static final Color PURPLE = new Color(98, 71, 255);

    private JTable paymentTable;
    private DefaultTableModel model;

    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private JComboBox<String> methodFilter;

    private JLabel revenueLabel;
    private JLabel todayLabel;
    private JLabel completedLabel;
    private JLabel pendingLabel;

    public PaymentEarningsPanel() {

        setLayout(new BorderLayout());
        setBackground(BG);

        add(
                createContent(),
                BorderLayout.CENTER);

        loadPayments();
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
                "Payment & Earnings");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        27));

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Manage payments, transactions and platform earnings.");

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

        revenueLabel = new JLabel("৳ 0");

        todayLabel = new JLabel("৳ 0");

        completedLabel = new JLabel("0");

        pendingLabel = new JLabel("0");

        panel.add(
                createStatCard(
                        "Total Revenue",
                        revenueLabel,
                        GREEN));

        panel.add(
                createStatCard(
                        "Today's Revenue",
                        todayLabel,
                        BLUE));

        panel.add(
                createStatCard(
                        "Completed Payments",
                        completedLabel,
                        PURPLE));

        panel.add(
                createStatCard(
                        "Pending Payments",
                        pendingLabel,
                        ORANGE));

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
                        24));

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

        searchField = new JTextField();

        searchField.setPreferredSize(
                new Dimension(
                        260,
                        38));

        searchField.setToolTipText(
                "Search transaction, passenger or driver");

        JButton search = createButton(
                "Search",
                PURPLE);

        search.addActionListener(
                e -> loadPayments());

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

                    methodFilter.setSelectedIndex(0);

                    loadPayments();
                });

        left.add(searchField);
        left.add(search);
        left.add(refresh);

        JPanel right = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        8,
                        0));

        right.setOpaque(false);

        statusFilter = new JComboBox<>(
                new String[] {
                        "All Status",
                        "Completed",
                        "Pending",
                        "Failed",
                        "Refunded"
                });

        statusFilter.setPreferredSize(
                new Dimension(
                        130,
                        38));

        methodFilter = new JComboBox<>(
                new String[] {
                        "All Methods",
                        "Cash",
                        "bKash",
                        "Nagad",
                        "Card"
                });

        methodFilter.setPreferredSize(
                new Dimension(
                        125,
                        38));

        statusFilter.addActionListener(
                e -> loadPayments());

        methodFilter.addActionListener(
                e -> loadPayments());

        right.add(statusFilter);
        right.add(methodFilter);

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
                "Payment ID",
                "Ride ID",
                "Passenger",
                "Driver",
                "Amount",
                "Method",
                "Status",
                "Date",
                "Action"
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

        paymentTable = new JTable(model);

        paymentTable.setRowHeight(50);

        paymentTable.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12));

        paymentTable.getTableHeader()
                .setFont(
                        new Font(
                                "Segoe UI",
                                Font.BOLD,
                                12));

        paymentTable.getTableHeader()
                .setPreferredSize(
                        new Dimension(
                                0,
                                42));

        paymentTable.setShowGrid(false);

        paymentTable.setIntercellSpacing(
                new Dimension(0, 1));

        int[] widths = {
                80,
                65,
                120,
                120,
                90,
                90,
                100,
                130,
                80
        };

        for (int i = 0; i < widths.length; i++) {

            paymentTable
                    .getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(
                            widths[i]);
        }

        paymentTable
                .getColumnModel()
                .getColumn(6)
                .setCellRenderer(
                        new StatusRenderer());

        paymentTable
                .getColumnModel()
                .getColumn(8)
                .setCellRenderer(
                        new ActionRenderer());

        paymentTable
                .getColumnModel()
                .getColumn(8)
                .setCellEditor(
                        new ActionEditor(
                                new JCheckBox()));

        JScrollPane scroll = new JScrollPane(
                paymentTable);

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
    // LOAD PAYMENTS
    // =====================================================

    private void loadPayments() {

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
                ? "All Status"
                : String.valueOf(
                        statusFilter
                                .getSelectedItem());

        String method = methodFilter == null
                ? "All Methods"
                : String.valueOf(
                        methodFilter
                                .getSelectedItem());

        /*
         * This query assumes a payments table:
         *
         * payments
         * --------------------------------
         * id
         * ride_id
         * user_id
         * driver_id
         * amount
         * payment_method
         * payment_status
         * created_at
         *
         * If your actual payment table has different
         * column names, only this query needs adjustment.
         */

        StringBuilder sql = new StringBuilder(
                """
                        SELECT
                            p.id,
                            p.ride_id,
                            u.name AS passenger_name,
                            d.name AS driver_name,
                            p.amount,
                            p.payment_method,
                            p.payment_status,
                            p.created_at
                        FROM payments p
                        LEFT JOIN accounts u
                            ON p.user_id = u.id
                        LEFT JOIN accounts d
                            ON p.driver_id = d.id
                        WHERE 1=1
                        """);

        if (!search.isEmpty()) {

            sql.append(
                    """
                            AND (
                                CAST(p.id AS CHAR) LIKE ?
                                OR CAST(p.ride_id AS CHAR) LIKE ?
                                OR u.name LIKE ?
                                OR d.name LIKE ?
                            )
                            """);
        }

        if (!"All Status".equals(status)) {

            sql.append(
                    " AND p.payment_status=? ");
        }

        if (!"All Methods".equals(method)) {

            sql.append(
                    " AND p.payment_method=? ");
        }

        sql.append(
                " ORDER BY p.id DESC");

        double totalRevenue = 0;
        double todayRevenue = 0;

        int completed = 0;
        int pending = 0;

        try (
                Connection con = DatabaseConnection
                        .getConnection();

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

            if (!"All Status".equals(status)) {

                ps.setString(
                        index++,
                        status);
            }

            if (!"All Methods".equals(method)) {

                ps.setString(
                        index,
                        method);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                int paymentId = rs.getInt("id");

                int rideId = rs.getInt("ride_id");

                String passenger = safe(
                        rs.getString(
                                "passenger_name"));

                String driver = safe(
                        rs.getString(
                                "driver_name"));

                String amount = safe(
                        rs.getString(
                                "amount"));

                String paymentMethod = safe(
                        rs.getString(
                                "payment_method"));

                String paymentStatus = safe(
                        rs.getString(
                                "payment_status"));

                String date = safe(
                        rs.getString(
                                "created_at"));

                model.addRow(
                        new Object[] {
                                paymentId,
                                rideId,
                                passenger,
                                driver,
                                "৳ " + amount,
                                paymentMethod,
                                paymentStatus,
                                date,
                                "View"
                        });

                double value = 0;

                try {
                    value = Double.parseDouble(
                            amount);
                } catch (Exception ignored) {
                }

                if (paymentStatus.equalsIgnoreCase(
                        "Completed")) {

                    totalRevenue += value;

                    completed++;

                    if (date.length() >= 10) {

                        String currentDate = new java.text.SimpleDateFormat(
                                "yyyy-MM-dd")
                                .format(
                                        new java.util.Date());

                        if (date.startsWith(
                                currentDate)) {

                            todayRevenue += value;
                        }
                    }

                } else if (paymentStatus.equalsIgnoreCase(
                        "Pending")) {

                    pending++;
                }
            }

        } catch (SQLException e) {

            /*
             * Payment table may not exist yet.
             */

            System.out.println(
                    "Payment data unavailable: "
                            + e.getMessage());
        }

        revenueLabel.setText(
                String.format(
                        "৳ %.2f",
                        totalRevenue));

        todayLabel.setText(
                String.format(
                        "৳ %.2f",
                        todayRevenue));

        completedLabel.setText(
                String.valueOf(completed));

        pendingLabel.setText(
                String.valueOf(pending));
    }

    // =====================================================
    // VIEW PAYMENT
    // =====================================================

    private void viewPayment(int paymentId) {

        String sql = """
                SELECT
                    p.id,
                    p.ride_id,
                    u.name AS passenger_name,
                    d.name AS driver_name,
                    p.amount,
                    p.payment_method,
                    p.payment_status,
                    p.created_at
                FROM payments p
                LEFT JOIN accounts u
                    ON p.user_id=u.id
                LEFT JOIN accounts d
                    ON p.driver_id=d.id
                WHERE p.id=?
                """;

        try (
                Connection con = DatabaseConnection
                        .getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(
                    1,
                    paymentId);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Payment not found.",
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
                    "Payment ID",
                    String.valueOf(
                            rs.getInt("id")));

            addInfo(
                    info,
                    "Ride ID",
                    String.valueOf(
                            rs.getInt("ride_id")));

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
                    "Amount",
                    "৳ " +
                            rs.getString(
                                    "amount"));

            addInfo(
                    info,
                    "Method",
                    rs.getString(
                            "payment_method"));

            addInfo(
                    info,
                    "Status",
                    rs.getString(
                            "payment_status"));

            addInfo(
                    info,
                    "Date",
                    rs.getString(
                            "created_at"));

            JOptionPane.showMessageDialog(
                    this,
                    info,
                    "Payment Details",
                    JOptionPane.PLAIN_MESSAGE);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load payment details.\n\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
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
                    "Completed")) {

                label.setForeground(GREEN);

            } else if (status.equalsIgnoreCase(
                    "Pending")) {

                label.setForeground(ORANGE);

            } else if (status.equalsIgnoreCase(
                    "Failed")) {

                label.setForeground(RED);

            } else {

                label.setForeground(BLUE);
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
                            8));

            add(
                    smallButton(
                            "View",
                            PURPLE));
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
                            ? table.getSelectionBackground()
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
                        8));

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

                        int row = paymentTable
                                .getEditingRow();

                        if (row < 0)
                            return;

                        int id = (int) model.getValueAt(
                                row,
                                0);

                        stopCellEditing();

                        viewPayment(id);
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

    private String safe(String value) {

        return value == null
                ? ""
                : value;
    }
}