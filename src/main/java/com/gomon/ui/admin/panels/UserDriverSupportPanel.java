package com.gomon.ui.admin.panels;

import com.gomon.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class UserDriverSupportPanel extends JPanel {

    // =====================================================
    // COLORS
    // =====================================================

    private static final Color BG = new Color(245, 247, 251);

    private static final Color CARD = Color.WHITE;

    private static final Color TEXT = new Color(35, 35, 50);

    private static final Color MUTED = new Color(110, 110, 125);

    private static final Color BLUE = new Color(52, 152, 219);

    private static final Color GREEN = new Color(39, 174, 96);

    private static final Color ORANGE = new Color(230, 126, 34);

    private static final Color RED = new Color(231, 76, 60);

    private static final Color PURPLE = new Color(98, 71, 255);

    private JTable ticketTable;

    private DefaultTableModel tableModel;

    private JTextField searchField;

    private JComboBox<String> roleFilter;

    private JComboBox<String> statusFilter;

    private JComboBox<String> priorityFilter;

    private JLabel totalLabel;

    private JLabel openLabel;

    private JLabel progressLabel;

    private JLabel resolvedLabel;

    private JLabel urgentLabel;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public UserDriverSupportPanel() {

        setLayout(
                new BorderLayout());

        setBackground(BG);

        add(
                new UnsupportedFeaturePanel(
                        "User & Driver Support",
                        "The current schema does not contain a support_tickets table."),
                BorderLayout.CENTER);
    }

    // =====================================================
    // MAIN CONTENT
    // =====================================================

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
                createTicketTable());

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

        JPanel panel = new JPanel(
                new BorderLayout());

        panel.setOpaque(false);

        JLabel title = new JLabel(
                "User & Driver Support");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        27));

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Manage user and driver support requests, "
                        + "tickets and issues.");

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

        JButton newTicket = createButton(
                "+ New Ticket",
                PURPLE);

        newTicket.addActionListener(
                e -> createNewTicket());

        panel.add(
                newTicket,
                BorderLayout.EAST);

        return panel;
    }

    // =====================================================
    // STATISTICS
    // =====================================================

    private JPanel createStatistics() {

        JPanel panel = new JPanel(
                new GridLayout(
                        1,
                        5,
                        12,
                        0));

        panel.setOpaque(false);

        totalLabel = new JLabel("0");

        openLabel = new JLabel("0");

        progressLabel = new JLabel("0");

        resolvedLabel = new JLabel("0");

        urgentLabel = new JLabel("0");

        panel.add(
                createStatCard(
                        "Total Tickets",
                        totalLabel,
                        BLUE));

        panel.add(
                createStatCard(
                        "Open",
                        openLabel,
                        RED));

        panel.add(
                createStatCard(
                        "In Progress",
                        progressLabel,
                        ORANGE));

        panel.add(
                createStatCard(
                        "Resolved",
                        resolvedLabel,
                        GREEN));

        panel.add(
                createStatCard(
                        "Urgent",
                        urgentLabel,
                        PURPLE));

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
                                14,
                                16,
                                14,
                                16)));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        11));

        titleLabel.setForeground(MUTED);

        value.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        23));

        value.setForeground(color);

        card.add(titleLabel);

        card.add(
                Box.createVerticalStrut(6));

        card.add(value);

        return card;
    }

    // =====================================================
    // FILTERS
    // =====================================================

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
                        230,
                        38));

        searchField.setToolTipText(
                "Search ticket, user or subject");

        JButton search = createButton(
                "Search",
                PURPLE);

        search.addActionListener(
                e -> loadSupportTickets());

        JButton refresh = createButton(
                "Refresh",
                new Color(
                        90,
                        95,
                        110));

        refresh.addActionListener(
                e -> {

                    searchField.setText("");

                    roleFilter
                            .setSelectedIndex(0);

                    statusFilter
                            .setSelectedIndex(0);

                    priorityFilter
                            .setSelectedIndex(0);

                    loadSupportTickets();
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

        roleFilter = new JComboBox<>(
                new String[] {
                        "All",
                        "User",
                        "Driver"
                });

        statusFilter = new JComboBox<>(
                new String[] {
                        "All Status",
                        "Open",
                        "In Progress",
                        "Resolved"
                });

        priorityFilter = new JComboBox<>(
                new String[] {
                        "All Priority",
                        "Low",
                        "Medium",
                        "High",
                        "Urgent"
                });

        roleFilter.setPreferredSize(
                new Dimension(
                        100,
                        38));

        statusFilter.setPreferredSize(
                new Dimension(
                        120,
                        38));

        priorityFilter.setPreferredSize(
                new Dimension(
                        110,
                        38));

        roleFilter.addActionListener(
                e -> loadSupportTickets());

        statusFilter.addActionListener(
                e -> loadSupportTickets());

        priorityFilter.addActionListener(
                e -> loadSupportTickets());

        right.add(roleFilter);

        right.add(statusFilter);

        right.add(priorityFilter);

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

    private JPanel createTicketTable() {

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
                "Ticket ID",
                "Name",
                "Role",
                "Subject",
                "Category",
                "Priority",
                "Status",
                "Created",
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

        ticketTable = new JTable(tableModel);

        ticketTable.setRowHeight(50);

        ticketTable.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12));

        ticketTable.getTableHeader()
                .setFont(
                        new Font(
                                "Segoe UI",
                                Font.BOLD,
                                12));

        ticketTable.getTableHeader()
                .setPreferredSize(
                        new Dimension(
                                0,
                                42));

        ticketTable.setShowGrid(false);

        ticketTable.setIntercellSpacing(
                new Dimension(
                        0,
                        1));

        int[] widths = {
                70,
                120,
                75,
                170,
                110,
                80,
                100,
                120,
                100
        };

        for (int i = 0; i < widths.length; i++) {

            ticketTable
                    .getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(
                            widths[i]);
        }

        ticketTable
                .getColumnModel()
                .getColumn(5)
                .setCellRenderer(
                        new PriorityRenderer());

        ticketTable
                .getColumnModel()
                .getColumn(6)
                .setCellRenderer(
                        new StatusRenderer());

        ticketTable
                .getColumnModel()
                .getColumn(8)
                .setCellRenderer(
                        new ActionRenderer());

        ticketTable
                .getColumnModel()
                .getColumn(8)
                .setCellEditor(
                        new ActionEditor(
                                new JCheckBox()));

        JScrollPane scroll = new JScrollPane(
                ticketTable);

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
    // LOAD TICKETS
    // =====================================================

    private void loadSupportTickets() {

        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);

        String search = searchField == null
                ? ""
                : searchField
                        .getText()
                        .trim();

        String role = roleFilter == null
                ? "All"
                : String.valueOf(
                        roleFilter
                                .getSelectedItem());

        String status = statusFilter == null
                ? "All Status"
                : String.valueOf(
                        statusFilter
                                .getSelectedItem());

        String priority = priorityFilter == null
                ? "All Priority"
                : String.valueOf(
                        priorityFilter
                                .getSelectedItem());

        /*
         * Expected table:
         *
         * support_tickets
         * ------------------------------
         * id
         * user_id
         * subject
         * category
         * priority
         * status
         * description
         * created_at
         *
         * User information is taken from accounts.
         */

        StringBuilder sql = new StringBuilder(
                """
                        SELECT
                            s.id,
                            a.name,
                            a.role,
                            s.subject,
                            s.category,
                            s.priority,
                            s.status,
                            s.created_at
                        FROM support_tickets s
                        LEFT JOIN accounts a
                            ON s.user_id = a.id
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

        if (!"All".equals(role)) {

            sql.append(
                    " AND a.role=? ");
        }

        if (!"All Status".equals(status)) {

            sql.append(
                    " AND s.status=? ");
        }

        if (!"All Priority".equals(priority)) {

            sql.append(
                    " AND s.priority=? ");
        }

        sql.append(
                " ORDER BY s.id DESC");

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

            if (!"All".equals(role)) {

                ps.setString(
                        index++,
                        role.toLowerCase());
            }

            if (!"All Status".equals(status)) {

                ps.setString(
                        index++,
                        status);
            }

            if (!"All Priority".equals(priority)) {

                ps.setString(
                        index,
                        priority);
            }

            ResultSet rs = ps.executeQuery();

            int total = 0;

            int open = 0;

            int progress = 0;

            int resolved = 0;

            int urgent = 0;

            while (rs.next()) {

                String ticketStatus = safe(
                        rs.getString(
                                "status"));

                String ticketPriority = safe(
                        rs.getString(
                                "priority"));

                tableModel.addRow(
                        new Object[] {
                                rs.getInt("id"),
                                safe(
                                        rs.getString(
                                                "name")),
                                formatRole(
                                        rs.getString(
                                                "role")),
                                safe(
                                        rs.getString(
                                                "subject")),
                                safe(
                                        rs.getString(
                                                "category")),
                                ticketPriority,
                                ticketStatus,
                                safe(
                                        rs.getString(
                                                "created_at")),
                                "View"
                        });

                total++;

                if (ticketStatus.equalsIgnoreCase(
                        "Open")) {
                    open++;
                }

                if (ticketStatus.equalsIgnoreCase(
                        "In Progress")) {
                    progress++;
                }

                if (ticketStatus.equalsIgnoreCase(
                        "Resolved")) {
                    resolved++;
                }

                if (ticketPriority.equalsIgnoreCase(
                        "Urgent")) {
                    urgent++;
                }
            }

            totalLabel.setText(
                    String.valueOf(total));

            openLabel.setText(
                    String.valueOf(open));

            progressLabel.setText(
                    String.valueOf(progress));

            resolvedLabel.setText(
                    String.valueOf(resolved));

            urgentLabel.setText(
                    String.valueOf(urgent));

        } catch (SQLException e) {

            System.out.println(
                    "Support tickets unavailable: "
                            + e.getMessage());

            /*
             * Table does not exist yet:
             * keep dashboard UI working.
             */
        }
    }

    // =====================================================
    // VIEW TICKET
    // =====================================================

    private void viewTicket(
            int ticketId) {

        String sql = """
                SELECT
                    s.id,
                    a.name,
                    a.email,
                    a.phone,
                    a.role,
                    s.subject,
                    s.category,
                    s.priority,
                    s.status,
                    s.description,
                    s.created_at
                FROM support_tickets s
                LEFT JOIN accounts a
                    ON s.user_id = a.id
                WHERE s.id=?
                """;

        try (
                Connection con = DatabaseConnection
                        .getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(
                    1,
                    ticketId);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Support ticket not found.",
                        "Not Found",
                        JOptionPane.WARNING_MESSAGE);

                return;
            }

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
                    "Ticket ID",
                    String.valueOf(
                            rs.getInt("id")));

            addInfo(
                    info,
                    "Name",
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
                    "Subject",
                    rs.getString("subject"));

            addInfo(
                    info,
                    "Category",
                    rs.getString("category"));

            addInfo(
                    info,
                    "Priority",
                    rs.getString("priority"));

            addInfo(
                    info,
                    "Status",
                    rs.getString("status"));

            JLabel descriptionLabel = new JLabel(
                    "Description");

            descriptionLabel.setFont(
                    new Font(
                            "Segoe UI",
                            Font.BOLD,
                            12));

            info.add(
                    Box.createVerticalStrut(10));

            info.add(descriptionLabel);

            info.add(
                    Box.createVerticalStrut(5));

            info.add(
                    descriptionScroll);

            JButton reply = createButton(
                    "Reply",
                    BLUE);

            reply.addActionListener(
                    e -> {

                        JOptionPane.showMessageDialog(
                                this,
                                "Reply system will be connected here.",
                                "Reply",
                                JOptionPane.INFORMATION_MESSAGE);
                    });

            JButton resolve = createButton(
                    "Resolve",
                    GREEN);

            resolve.addActionListener(
                    e -> {

                        updateTicketStatus(
                                ticketId,
                                "Resolved");
                    });

            JPanel buttons = new JPanel(
                    new FlowLayout(
                            FlowLayout.RIGHT));

            buttons.add(reply);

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
                    "Support Ticket",
                    JOptionPane.PLAIN_MESSAGE);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load ticket.\n\n"
                            + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================
    // UPDATE STATUS
    // =====================================================

    private void updateTicketStatus(
            int ticketId,
            String status) {

        String sql = """
                UPDATE support_tickets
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
                    ticketId);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "Ticket status updated successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loadSupportTickets();

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to update ticket.\n\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================
    // CREATE NEW TICKET
    // =====================================================

    private void createNewTicket() {

        JTextField userIdField = new JTextField();

        JTextField subjectField = new JTextField();

        JComboBox<String> roleBox = new JComboBox<>(
                new String[] {
                        "User",
                        "Driver"
                });

        JComboBox<String> categoryBox = new JComboBox<>(
                new String[] {
                        "Account",
                        "Ride",
                        "Payment",
                        "Driver",
                        "Safety",
                        "Technical",
                        "Other"
                });

        JComboBox<String> priorityBox = new JComboBox<>(
                new String[] {
                        "Low",
                        "Medium",
                        "High",
                        "Urgent"
                });

        JTextArea descriptionArea = new JTextArea(5, 25);

        descriptionArea.setLineWrap(true);

        descriptionArea.setWrapStyleWord(true);

        JPanel panel = new JPanel(
                new GridLayout(
                        0,
                        2,
                        10,
                        10));

        panel.add(
                new JLabel("User/Driver ID:"));

        panel.add(
                userIdField);

        panel.add(
                new JLabel("Role:"));

        panel.add(
                roleBox);

        panel.add(
                new JLabel("Subject:"));

        panel.add(
                subjectField);

        panel.add(
                new JLabel("Category:"));

        panel.add(
                categoryBox);

        panel.add(
                new JLabel("Priority:"));

        panel.add(
                priorityBox);

        panel.add(
                new JLabel("Description:"));

        panel.add(
                new JScrollPane(
                        descriptionArea));

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Create Support Ticket",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        JOptionPane.showMessageDialog(
                this,
                "New ticket creation will be connected "
                        + "with the support_tickets table.",
                "Support",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================
    // INFO
    // =====================================================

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
                    "Resolved")) {

                label.setForeground(
                        GREEN);

            } else if (status.equalsIgnoreCase(
                    "In Progress")) {

                label.setForeground(
                        ORANGE);

            } else {

                label.setForeground(
                        RED);
            }

            return label;
        }
    }

    // =====================================================
    // PRIORITY RENDERER
    // =====================================================

    private class PriorityRenderer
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

            String priority = String.valueOf(value);

            if (priority.equalsIgnoreCase(
                    "Urgent")) {

                label.setForeground(
                        RED);

            } else if (priority.equalsIgnoreCase(
                    "High")) {

                label.setForeground(
                        ORANGE);

            } else if (priority.equalsIgnoreCase(
                    "Medium")) {

                label.setForeground(
                        BLUE);

            } else {

                label.setForeground(
                        GREEN);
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

                        int row = ticketTable
                                .getEditingRow();

                        if (row < 0) {
                            return;
                        }

                        int id = (int) tableModel
                                .getValueAt(
                                        row,
                                        0);

                        stopCellEditing();

                        viewTicket(id);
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
                        105,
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

    // =====================================================
    // HELPERS
    // =====================================================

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
