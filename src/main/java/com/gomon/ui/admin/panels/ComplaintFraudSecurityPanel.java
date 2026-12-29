package com.gomon.ui.admin.panels;

import com.gomon.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ComplaintFraudSecurityPanel extends JPanel {

    // =========================================================
    // COLORS
    // =========================================================

    private static final Color BG = new Color(245, 247, 251);

    private static final Color CARD = Color.WHITE;

    private static final Color TEXT = new Color(35, 35, 50);

    private static final Color MUTED = new Color(110, 110, 125);

    private static final Color BLUE = new Color(52, 152, 219);

    private static final Color GREEN = new Color(39, 174, 96);

    private static final Color ORANGE = new Color(230, 126, 34);

    private static final Color RED = new Color(231, 76, 60);

    private static final Color PURPLE = new Color(98, 71, 255);

    private static final Color DARK = new Color(55, 60, 75);

    // =========================================================
    // COMPONENTS
    // =========================================================

    private JTable incidentTable;

    private DefaultTableModel tableModel;

    private JTextField searchField;

    private JComboBox<String> typeFilter;

    private JComboBox<String> riskFilter;

    private JComboBox<String> statusFilter;

    private JLabel totalComplaintsLabel;

    private JLabel openComplaintsLabel;

    private JLabel resolvedLabel;

    private JLabel fraudLabel;

    private JLabel securityLabel;

    private JLabel flaggedLabel;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public ComplaintFraudSecurityPanel() {

        setLayout(
                new BorderLayout());

        setBackground(BG);

        add(
                new UnsupportedFeaturePanel(
                        "Complaint, Fraud & Security",
                        "The current schema does not contain complaint or security incident tables."),
                BorderLayout.CENTER);
    }

    // =========================================================
    // MAIN CONTENT
    // =========================================================

    private JPanel createMainContent() {

        JPanel main = new JPanel(
                new BorderLayout());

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

        content.add(
                createHeader());

        content.add(
                Box.createVerticalStrut(20));

        content.add(
                createStatistics());

        content.add(
                Box.createVerticalStrut(20));

        content.add(
                createFilters());

        content.add(
                Box.createVerticalStrut(15));

        content.add(
                createIncidentTable());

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
                "Complaint + Fraud + Security Center");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        26));

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Monitor complaints, fraud cases, "
                        + "security incidents and risky accounts.");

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

        JButton refresh = createButton(
                "Refresh",
                PURPLE);

        refresh.addActionListener(
                e -> loadIncidents());

        panel.add(
                refresh,
                BorderLayout.EAST);

        return panel;
    }

    // =========================================================
    // STATISTICS
    // =========================================================

    private JPanel createStatistics() {

        JPanel panel = new JPanel(
                new GridLayout(
                        1,
                        6,
                        10,
                        0));

        panel.setOpaque(false);

        totalComplaintsLabel = new JLabel("0");

        openComplaintsLabel = new JLabel("0");

        resolvedLabel = new JLabel("0");

        fraudLabel = new JLabel("0");

        securityLabel = new JLabel("0");

        flaggedLabel = new JLabel("0");

        panel.add(
                createStatCard(
                        "Total Complaints",
                        totalComplaintsLabel,
                        BLUE));

        panel.add(
                createStatCard(
                        "Open",
                        openComplaintsLabel,
                        RED));

        panel.add(
                createStatCard(
                        "Resolved",
                        resolvedLabel,
                        GREEN));

        panel.add(
                createStatCard(
                        "Fraud Cases",
                        fraudLabel,
                        ORANGE));

        panel.add(
                createStatCard(
                        "Security Alerts",
                        securityLabel,
                        PURPLE));

        panel.add(
                createStatCard(
                        "Flagged Accounts",
                        flaggedLabel,
                        DARK));

        return panel;
    }

    private JPanel createStatCard(
            String title,
            JLabel value,
            Color color) {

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
                                13,
                                14,
                                13,
                                14)));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        10));

        titleLabel.setForeground(MUTED);

        value.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        22));

        value.setForeground(color);

        card.add(titleLabel);

        card.add(
                Box.createVerticalStrut(5));

        card.add(value);

        return card;
    }

    // =========================================================
    // FILTERS
    // =========================================================

    private JPanel createFilters() {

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
                                14,
                                12,
                                14)));

        JPanel left = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        8,
                        0));

        left.setOpaque(false);

        searchField = new JTextField();

        searchField.setPreferredSize(
                new Dimension(
                        230,
                        38));

        searchField.setToolTipText(
                "Search incident, account or subject");

        JButton search = createButton(
                "Search",
                PURPLE);

        search.addActionListener(
                e -> loadIncidents());

        JButton refresh = createButton(
                "Reset",
                DARK);

        refresh.addActionListener(
                e -> {

                    searchField.setText("");

                    typeFilter
                            .setSelectedIndex(0);

                    riskFilter
                            .setSelectedIndex(0);

                    statusFilter
                            .setSelectedIndex(0);

                    loadIncidents();
                });

        left.add(searchField);

        left.add(search);

        left.add(refresh);

        JPanel right = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        7,
                        0));

        right.setOpaque(false);

        typeFilter = new JComboBox<>(
                new String[] {
                        "All Types",
                        "Complaint",
                        "Fraud",
                        "Security"
                });

        riskFilter = new JComboBox<>(
                new String[] {
                        "All Risk",
                        "Low",
                        "Medium",
                        "High",
                        "Critical"
                });

        statusFilter = new JComboBox<>(
                new String[] {
                        "All Status",
                        "Open",
                        "Investigating",
                        "Resolved",
                        "Blocked"
                });

        typeFilter.setPreferredSize(
                new Dimension(
                        110,
                        38));

        riskFilter.setPreferredSize(
                new Dimension(
                        105,
                        38));

        statusFilter.setPreferredSize(
                new Dimension(
                        115,
                        38));

        typeFilter.addActionListener(
                e -> loadIncidents());

        riskFilter.addActionListener(
                e -> loadIncidents());

        statusFilter.addActionListener(
                e -> loadIncidents());

        right.add(typeFilter);

        right.add(riskFilter);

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

    private JPanel createIncidentTable() {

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
                "Account",
                "Role",
                "Type",
                "Subject",
                "Risk",
                "Status",
                "Date",
                "Action"
        };

        tableModel = new DefaultTableModel(
                columns,
                0) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {

                return column == 8;
            }
        };

        incidentTable = new JTable(tableModel);

        incidentTable.setRowHeight(50);

        incidentTable.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12));

        incidentTable.getTableHeader()
                .setFont(
                        new Font(
                                "Segoe UI",
                                Font.BOLD,
                                12));

        incidentTable.getTableHeader()
                .setPreferredSize(
                        new Dimension(
                                0,
                                42));

        incidentTable.setShowGrid(false);

        incidentTable.setIntercellSpacing(
                new Dimension(
                        0,
                        1));

        int[] widths = {
                55,
                120,
                75,
                90,
                180,
                80,
                105,
                120,
                100
        };

        for (int i = 0; i < widths.length; i++) {

            incidentTable
                    .getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(
                            widths[i]);
        }

        incidentTable
                .getColumnModel()
                .getColumn(5)
                .setCellRenderer(
                        new RiskRenderer());

        incidentTable
                .getColumnModel()
                .getColumn(6)
                .setCellRenderer(
                        new StatusRenderer());

        incidentTable
                .getColumnModel()
                .getColumn(8)
                .setCellRenderer(
                        new ActionRenderer());

        incidentTable
                .getColumnModel()
                .getColumn(8)
                .setCellEditor(
                        new ActionEditor(
                                new JCheckBox()));

        JScrollPane scroll = new JScrollPane(
                incidentTable);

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
    // LOAD INCIDENTS
    // =========================================================

    private void loadIncidents() {

        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);

        String search = searchField == null
                ? ""
                : searchField
                        .getText()
                        .trim();

        String type = typeFilter == null
                ? "All Types"
                : String.valueOf(
                        typeFilter
                                .getSelectedItem());

        String risk = riskFilter == null
                ? "All Risk"
                : String.valueOf(
                        riskFilter
                                .getSelectedItem());

        String status = statusFilter == null
                ? "All Status"
                : String.valueOf(
                        statusFilter
                                .getSelectedItem());

        /*
         * Expected table:
         *
         * security_incidents
         * --------------------------------
         * id
         * account_id
         * incident_type
         * subject
         * description
         * risk_level
         * status
         * created_at
         *
         * Account information:
         *
         * accounts
         * --------------------------------
         * id
         * name
         * role
         */

        StringBuilder sql = new StringBuilder(
                """
                        SELECT
                            s.id,
                            a.name,
                            a.role,
                            s.incident_type,
                            s.subject,
                            s.risk_level,
                            s.status,
                            s.created_at
                        FROM security_incidents s
                        LEFT JOIN accounts a
                            ON s.account_id = a.id
                        WHERE 1=1
                        """);

        if (!search.isEmpty()) {

            sql.append(
                    """
                            AND (
                                CAST(s.id AS CHAR) LIKE ?
                                OR a.name LIKE ?
                                OR s.subject LIKE ?
                            )
                            """);
        }

        if (!"All Types".equals(type)) {

            sql.append(
                    " AND s.incident_type=? ");
        }

        if (!"All Risk".equals(risk)) {

            sql.append(
                    " AND s.risk_level=? ");
        }

        if (!"All Status".equals(status)) {

            sql.append(
                    " AND s.status=? ");
        }

        sql.append(
                " ORDER BY s.id DESC");

        int totalComplaints = 0;
        int openComplaints = 0;
        int resolved = 0;
        int fraudCases = 0;
        int securityAlerts = 0;
        int flaggedAccounts = 0;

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
            }

            if (!"All Types".equals(type)) {

                ps.setString(
                        index++,
                        type);
            }

            if (!"All Risk".equals(risk)) {

                ps.setString(
                        index++,
                        risk);
            }

            if (!"All Status".equals(status)) {

                ps.setString(
                        index,
                        status);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                int id = rs.getInt("id");

                String account = safe(
                        rs.getString(
                                "name"));

                String role = formatRole(
                        rs.getString(
                                "role"));

                String incidentType = safe(
                        rs.getString(
                                "incident_type"));

                String subject = safe(
                        rs.getString(
                                "subject"));

                String riskLevel = safe(
                        rs.getString(
                                "risk_level"));

                String incidentStatus = safe(
                        rs.getString(
                                "status"));

                String date = safe(
                        rs.getString(
                                "created_at"));

                tableModel.addRow(
                        new Object[] {
                                id,
                                account,
                                role,
                                incidentType,
                                subject,
                                riskLevel,
                                incidentStatus,
                                date,
                                "View"
                        });

                // Statistics

                if (incidentType.equalsIgnoreCase(
                        "Complaint")) {

                    totalComplaints++;
                }

                if (incidentType.equalsIgnoreCase(
                        "Complaint")
                        &&
                        incidentStatus.equalsIgnoreCase(
                                "Open")) {

                    openComplaints++;
                }

                if (incidentStatus.equalsIgnoreCase(
                        "Resolved")) {

                    resolved++;
                }

                if (incidentType.equalsIgnoreCase(
                        "Fraud")) {

                    fraudCases++;
                }

                if (incidentType.equalsIgnoreCase(
                        "Security")) {

                    securityAlerts++;
                }

                if (incidentStatus.equalsIgnoreCase(
                        "Blocked")) {

                    flaggedAccounts++;
                }
            }

        } catch (SQLException e) {

            /*
             * If table is not created yet,
             * UI remains functional.
             */

            System.out.println(
                    "Security data unavailable: "
                            + e.getMessage());
        }

        totalComplaintsLabel.setText(
                String.valueOf(
                        totalComplaints));

        openComplaintsLabel.setText(
                String.valueOf(
                        openComplaints));

        resolvedLabel.setText(
                String.valueOf(
                        resolved));

        fraudLabel.setText(
                String.valueOf(
                        fraudCases));

        securityLabel.setText(
                String.valueOf(
                        securityAlerts));

        flaggedLabel.setText(
                String.valueOf(
                        flaggedAccounts));
    }

    // =========================================================
    // VIEW INCIDENT
    // =========================================================

    private void viewIncident(
            int incidentId) {

        String sql = """
                SELECT
                    s.id,
                    a.name,
                    a.email,
                    a.phone,
                    a.role,
                    s.incident_type,
                    s.subject,
                    s.description,
                    s.risk_level,
                    s.status,
                    s.created_at
                FROM security_incidents s
                LEFT JOIN accounts a
                    ON s.account_id = a.id
                WHERE s.id=?
                """;

        try (
                Connection con = DatabaseConnection
                        .getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(
                    1,
                    incidentId);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Incident not found.",
                        "Not Found",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

            JPanel info = new JPanel();

            info.setLayout(
                    new BoxLayout(
                            info,
                            BoxLayout.Y_AXIS));

            info.setBorder(
                    new EmptyBorder(
                            12,
                            12,
                            12,
                            12));

            addInfo(
                    info,
                    "Incident ID",
                    String.valueOf(
                            rs.getInt("id")));

            addInfo(
                    info,
                    "Account",
                    rs.getString("name"));

            addInfo(
                    info,
                    "Role",
                    formatRole(
                            rs.getString("role")));

            addInfo(
                    info,
                    "Email",
                    rs.getString("email"));

            addInfo(
                    info,
                    "Phone",
                    rs.getString("phone"));

            addInfo(
                    info,
                    "Type",
                    rs.getString(
                            "incident_type"));

            addInfo(
                    info,
                    "Subject",
                    rs.getString("subject"));

            addInfo(
                    info,
                    "Risk Level",
                    rs.getString(
                            "risk_level"));

            addInfo(
                    info,
                    "Status",
                    rs.getString("status"));

            JTextArea description = new JTextArea(
                    safe(
                            rs.getString(
                                    "description")));

            description.setLineWrap(true);

            description.setWrapStyleWord(true);

            description.setEditable(false);

            description.setFont(
                    new Font(
                            "Segoe UI",
                            Font.PLAIN,
                            13));

            JScrollPane descriptionScroll = new JScrollPane(
                    description);

            descriptionScroll
                    .setPreferredSize(
                            new Dimension(
                                    450,
                                    110));

            info.add(
                    Box.createVerticalStrut(8));

            info.add(
                    new JLabel(
                            "Description"));

            info.add(
                    Box.createVerticalStrut(5));

            info.add(
                    descriptionScroll);

            JPanel buttons = new JPanel(
                    new FlowLayout(
                            FlowLayout.RIGHT));

            JButton investigate = createButton(
                    "Investigate",
                    ORANGE);

            investigate.addActionListener(
                    e -> {

                        updateIncidentStatus(
                                incidentId,
                                "Investigating");
                    });

            JButton flag = createButton(
                    "Flag Account",
                    RED);

            flag.addActionListener(
                    e -> {

                        flagAccount(
                                incidentId);
                    });

            JButton resolve = createButton(
                    "Resolve",
                    GREEN);

            resolve.addActionListener(
                    e -> {

                        updateIncidentStatus(
                                incidentId,
                                "Resolved");
                    });

            buttons.add(investigate);

            buttons.add(flag);

            buttons.add(resolve);

            JPanel wrapper = new JPanel(
                    new BorderLayout());

            wrapper.add(
                    info,
                    BorderLayout.CENTER);

            wrapper.add(
                    buttons,
                    BorderLayout.SOUTH);

            JOptionPane.showMessageDialog(
                    this,
                    wrapper,
                    "Security Incident",
                    JOptionPane.PLAIN_MESSAGE);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load incident.\n\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    // UPDATE STATUS
    // =========================================================

    private void updateIncidentStatus(
            int incidentId,
            String status) {

        String sql = """
                UPDATE security_incidents
                SET status=?
                WHERE id=?
                """;

        try (
                Connection con = DatabaseConnection
                        .getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(
                    1,
                    status);

            ps.setInt(
                    2,
                    incidentId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Incident status updated.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loadIncidents();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update incident.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    // FLAG ACCOUNT
    // =========================================================

    private void flagAccount(
            int incidentId) {

        String sql = """
                UPDATE security_incidents
                SET status='Blocked'
                WHERE id=?
                """;

        try (
                Connection con = DatabaseConnection
                        .getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(
                    1,
                    incidentId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Account/incident has been flagged.",
                    "Security Action",
                    JOptionPane.WARNING_MESSAGE);

            loadIncidents();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to flag account.\n\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    // INFO
    // =========================================================

    private void addInfo(
            JPanel panel,
            String label,
            String value) {

        JLabel text = new JLabel(
                "<html><b>"
                        + label
                        + ":</b> "
                        + safe(value)
                        + "</html>");

        text.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12));

        panel.add(text);

        panel.add(
                Box.createVerticalStrut(7));
    }

    // =========================================================
    // RISK RENDERER
    // =========================================================

    private class RiskRenderer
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

            String risk = String.valueOf(value);

            if (risk.equalsIgnoreCase(
                    "Critical")) {

                label.setForeground(RED);

            } else if (risk.equalsIgnoreCase(
                    "High")) {

                label.setForeground(ORANGE);

            } else if (risk.equalsIgnoreCase(
                    "Medium")) {

                label.setForeground(BLUE);

            } else {

                label.setForeground(GREEN);
            }

            return label;
        }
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
                    "Resolved")) {

                label.setForeground(
                        GREEN);

            } else if (status.equalsIgnoreCase(
                    "Investigating")) {

                label.setForeground(
                        ORANGE);

            } else if (status.equalsIgnoreCase(
                    "Blocked")) {

                label.setForeground(
                        RED);

            } else {

                label.setForeground(
                        BLUE);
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

    // =========================================================
    // ACTION EDITOR
    // =========================================================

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

                        int row = incidentTable
                                .getEditingRow();

                        if (row < 0) {
                            return;
                        }

                        int id = ((Number) tableModel
                                .getValueAt(
                                        row,
                                        0))
                                .intValue();

                        stopCellEditing();

                        viewIncident(id);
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

    // =========================================================
    // BUTTONS
    // =========================================================

    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setPreferredSize(
                new Dimension(
                        110,
                        38));

        button.setBackground(color);

        button.setForeground(
                Color.WHITE);

        button.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12));

        button.setFocusPainted(false);

        button.setBorderPainted(false);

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

        button.setForeground(
                Color.WHITE);

        button.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        10));

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        return button;
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private String safe(
            String value) {

        return value == null
                ? ""
                : value;
    }

    private String formatRole(
            String role) {

        if (role == null) {
            return "";
        }

        if (role.equalsIgnoreCase(
                "driver")) {
            return "Driver";
        }

        if (role.equalsIgnoreCase(
                "user")) {
            return "User";
        }

        return role;
    }
}
