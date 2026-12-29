package com.gomon.ui.admin.panels;

import com.gomon.dao.AccountDAO;
import com.gomon.database.DatabaseConnection;
import com.gomon.service.AdminAuthorizationService;
import com.gomon.session.SessionManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AdminSystemManagementPanel extends JPanel {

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
    // TABLE
    // =========================================================

    private JTable adminTable;

    private DefaultTableModel tableModel;

    private JTextField searchField;

    private JComboBox<String> departmentFilter;

    private JComboBox<String> statusFilter;

    // =========================================================
    // STATISTICS
    // =========================================================

    private JLabel totalAdminsLabel;

    private JLabel activeAdminsLabel;

    private JLabel inactiveAdminsLabel;

    private JLabel permissionGroupsLabel;

    private JLabel systemStatusLabel;

    private JLabel databaseStatusLabel;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public AdminSystemManagementPanel() {

        setLayout(
                new BorderLayout());

        setBackground(BG);

        if (!AdminAuthorizationService.isSuperAdmin(
                SessionManager.getCurrentUser())) {
            add(
                    new UnsupportedFeaturePanel(
                            "Admin & System",
                            "Only SUPER_ADMIN may control administrator accounts."),
                    BorderLayout.CENTER);
            return;
        }

        add(
                createMainContent(),
                BorderLayout.CENTER);

        loadAdmins();

        checkDatabaseStatus();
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
                createSystemCards());

        content.add(
                Box.createVerticalStrut(20));

        content.add(
                createFilters());

        content.add(
                Box.createVerticalStrut(15));

        content.add(
                createAdminTable());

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

        JPanel text = new JPanel();

        text.setOpaque(false);

        text.setLayout(
                new BoxLayout(
                        text,
                        BoxLayout.Y_AXIS));

        JLabel title = new JLabel(
                "Admin Management & System Control");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        26));

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Manage administrators, permissions, "
                        + "system settings and maintenance.");

        subtitle.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        13));

        subtitle.setForeground(MUTED);

        text.add(title);

        text.add(
                Box.createVerticalStrut(5));

        text.add(subtitle);

        panel.add(
                text,
                BorderLayout.WEST);

        JButton createAdmin = createButton(
                "+ Create Admin",
                PURPLE);

        createAdmin.addActionListener(
                e -> showCreateAdminDialog());

        panel.add(
                createAdmin,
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

        totalAdminsLabel = new JLabel("0");

        activeAdminsLabel = new JLabel("0");

        inactiveAdminsLabel = new JLabel("0");

        permissionGroupsLabel = new JLabel("0");

        systemStatusLabel = new JLabel("ONLINE");

        databaseStatusLabel = new JLabel("CONNECTED");

        panel.add(
                createStatCard(
                        "Total Admins",
                        totalAdminsLabel,
                        BLUE));

        panel.add(
                createStatCard(
                        "Active Admins",
                        activeAdminsLabel,
                        GREEN));

        panel.add(
                createStatCard(
                        "Inactive Admins",
                        inactiveAdminsLabel,
                        RED));

        panel.add(
                createStatCard(
                        "Permission Groups",
                        permissionGroupsLabel,
                        PURPLE));

        panel.add(
                createStatCard(
                        "System Status",
                        systemStatusLabel,
                        GREEN));

        panel.add(
                createStatCard(
                        "Database",
                        databaseStatusLabel,
                        BLUE));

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
                        19));

        value.setForeground(color);

        card.add(titleLabel);

        card.add(
                Box.createVerticalStrut(6));

        card.add(value);

        return card;
    }

    // =========================================================
    // SYSTEM CARDS
    // =========================================================

    private JPanel createSystemCards() {

        JPanel panel = new JPanel(
                new GridLayout(
                        1,
                        4,
                        12,
                        0));

        panel.setOpaque(false);

        panel.add(
                createSystemCard(
                        "⚙ System Settings",
                        "General, ride, payment and security settings",
                        PURPLE,
                        this::showSystemSettings));

        panel.add(
                createSystemCard(
                        "🔐 Permissions",
                        "Manage admin roles and access permissions",
                        BLUE,
                        this::showPermissionGroups));

        panel.add(
                createSystemCard(
                        "💾 Backup",
                        "Create a database backup",
                        GREEN,
                        this::createBackup));

        panel.add(
                createSystemCard(
                        "🛠 Maintenance",
                        "System maintenance and service status",
                        ORANGE,
                        this::showMaintenance));

        return panel;
    }

    private JPanel createSystemCard(
            String title,
            String description,
            Color color,
            Runnable action) {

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
                                16,
                                16,
                                16,
                                16)));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        14));

        titleLabel.setForeground(color);

        JLabel descriptionLabel = new JLabel(
                "<html>"
                        + description
                        + "</html>");

        descriptionLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        11));

        descriptionLabel.setForeground(MUTED);

        JButton open = new JButton("Open");

        open.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        open.setPreferredSize(
                new Dimension(
                        85,
                        30));

        open.setMaximumSize(
                new Dimension(
                        85,
                        30));

        open.setBackground(color);

        open.setForeground(Color.WHITE);

        open.setFocusPainted(false);

        open.setBorderPainted(false);

        open.addActionListener(
                e -> action.run());

        card.add(titleLabel);

        card.add(
                Box.createVerticalStrut(7));

        card.add(descriptionLabel);

        card.add(
                Box.createVerticalStrut(12));

        card.add(open);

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
                "Search admin");

        JButton search = createButton(
                "Search",
                PURPLE);

        search.addActionListener(
                e -> loadAdmins());

        JButton reset = createButton(
                "Reset",
                DARK);

        reset.addActionListener(
                e -> {

                    searchField.setText("");

                    departmentFilter
                            .setSelectedIndex(0);

                    statusFilter
                            .setSelectedIndex(0);

                    loadAdmins();
                });

        left.add(searchField);

        left.add(search);

        left.add(reset);

        JPanel right = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        7,
                        0));

        right.setOpaque(false);

        departmentFilter = new JComboBox<>(
                new String[] {
                        "All Departments",
                        "Management",
                        "Operations",
                        "Finance",
                        "Support",
                        "Security",
                        "Technical",
                        "Analytics",
                        "HR",
                        "Marketing"
                });

        statusFilter = new JComboBox<>(
                new String[] {
                        "All Status",
                        "Active",
                        "Inactive",
                        "Blocked"
                });

        departmentFilter.setPreferredSize(
                new Dimension(
                        145,
                        38));

        statusFilter.setPreferredSize(
                new Dimension(
                        110,
                        38));

        departmentFilter.addActionListener(
                e -> loadAdmins());

        statusFilter.addActionListener(
                e -> loadAdmins());

        right.add(
                departmentFilter);

        right.add(
                statusFilter);

        card.add(
                left,
                BorderLayout.WEST);

        card.add(
                right,
                BorderLayout.EAST);

        return card;
    }

    // =========================================================
    // ADMIN TABLE
    // =========================================================

    private JPanel createAdminTable() {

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
                "Name",
                "Username",
                "Email",
                "Department",
                "Role",
                "Status",
                "Employee ID",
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

        adminTable = new JTable(tableModel);

        adminTable.setRowHeight(50);

        adminTable.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12));

        adminTable.getTableHeader()
                .setFont(
                        new Font(
                                "Segoe UI",
                                Font.BOLD,
                                12));

        adminTable.getTableHeader()
                .setPreferredSize(
                        new Dimension(
                                0,
                                42));

        adminTable.setShowGrid(false);

        adminTable.setIntercellSpacing(
                new Dimension(
                        0,
                        1));

        int[] widths = {
                50,
                120,
                110,
                170,
                110,
                110,
                90,
                140,
                100
        };

        for (int i = 0; i < widths.length; i++) {

            adminTable
                    .getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(
                            widths[i]);
        }

        adminTable
                .getColumnModel()
                .getColumn(6)
                .setCellRenderer(
                        new StatusRenderer());

        adminTable
                .getColumnModel()
                .getColumn(8)
                .setCellRenderer(
                        new ActionRenderer());

        adminTable
                .getColumnModel()
                .getColumn(8)
                .setCellEditor(
                        new ActionEditor(
                                new JCheckBox()));

        JScrollPane scroll = new JScrollPane(
                adminTable);

        scroll.setBorder(null);

        scroll.setPreferredSize(
                new Dimension(
                        0,
                        450));

        card.add(
                scroll,
                BorderLayout.CENTER);

        return card;
    }

    // =========================================================
    // LOAD ADMINS
    // =========================================================

    private void loadAdmins() {

        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);

        String search = searchField == null
                ? ""
                : searchField
                        .getText()
                        .trim();

        String department = departmentFilter == null
                ? "All Departments"
                : String.valueOf(
                        departmentFilter
                                .getSelectedItem());

        String status = statusFilter == null
                ? "All Status"
                : String.valueOf(
                        statusFilter
                                .getSelectedItem());

        StringBuilder sql = new StringBuilder(
                """
                        SELECT
                            ai.id,
                            a.full_name AS name,
                            a.username,
                            a.email,
                            ai.employee_id,
                            ai.department,
                            ai.admin_role,
                            a.status
                        FROM admin_info ai
                        INNER JOIN account a
                            ON ai.account_id = a.id
                        WHERE 1=1
                        """);

        if (!search.isEmpty()) {

            sql.append(
                    """
                            AND (
                                a.full_name LIKE ?
                                OR a.username LIKE ?
                                OR a.email LIKE ?
                            )
                            """);
        }

        if (!"All Departments"
                .equals(department)) {

            sql.append(
                    " AND ai.department=? ");
        }

        if (!"All Status"
                .equals(status)) {

            sql.append(
                    " AND a.status=? ");
        }

        sql.append(
                " ORDER BY ai.id DESC");

        int total = 0;

        int active = 0;

        int inactive = 0;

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
            }

            if (!"All Departments"
                    .equals(department)) {

                ps.setString(
                        index++,
                        department);
            }

            if (!"All Status"
                    .equals(status)) {

                ps.setString(
                        index,
                        toDatabaseAccountStatus(status));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                int id = rs.getInt("id");

                String name = safe(
                        rs.getString(
                                "name"));

                String username = safe(
                        rs.getString(
                                "username"));

                String email = safe(
                        rs.getString(
                                "email"));

                String dept = safe(
                        rs.getString(
                                "department"));

                String employeeId = safe(
                        rs.getString(
                                "employee_id"));

                String role = safe(
                        rs.getString(
                                "admin_role"));

                String adminStatus = safe(
                        rs.getString(
                                "status"));

                tableModel.addRow(
                        new Object[] {
                                id,
                                name,
                                username,
                                email,
                                dept,
                                role,
                                toReadableAccountStatus(adminStatus),
                                employeeId,
                                "Actions"
                        });

                total++;

                if (adminStatus.equalsIgnoreCase(
                        "Active")) {

                    active++;

                } else {

                    inactive++;
                }
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Admin data unavailable: "
                            + e.getMessage());
        }

        totalAdminsLabel.setText(
                String.valueOf(total));

        activeAdminsLabel.setText(
                String.valueOf(active));

        inactiveAdminsLabel.setText(
                String.valueOf(inactive));

        /*
         * For now permission groups are represented
         * by the configured departments.
         *
         * Later this will come from a real
         * admin_permissions table.
         */

        permissionGroupsLabel.setText(
                "10");
    }

    // =========================================================
    // CREATE ADMIN
    // =========================================================

    private void showCreateAdminDialog() {

        JTextField nameField = new JTextField();

        JTextField usernameField = new JTextField();

        JTextField emailField = new JTextField();

        JTextField phoneField = new JTextField();

        JTextField employeeIdField = new JTextField();

        JPasswordField passwordField = new JPasswordField();

        JComboBox<String> department = new JComboBox<>(
                new String[] {
                        "Management",
                        "Operations",
                        "Finance",
                        "Support",
                        "Security",
                        "Technical",
                        "Analytics",
                        "HR",
                        "Marketing"
                });

        String[] permissionKeys = {
                "manage_users",
                "manage_drivers",
                "manage_rides",
                "manage_finance",
                "view_reports",
                "manage_support",
                "manage_security"
        };

        String[] permissionLabels = {
                "Manage Users",
                "Manage Drivers",
                "Manage & Monitor Rides",
                "Payment & Earnings",
                "Reports & Analytics",
                "User & Driver Support",
                "Complaint / Fraud / Security"
        };

        JCheckBox[] permissionBoxes = new JCheckBox[permissionKeys.length];

        JPanel permissionPanel = new JPanel(
                new GridLayout(
                        0,
                        1,
                        0,
                        2));

        for (int i = 0; i < permissionKeys.length; i++) {
            permissionBoxes[i] = new JCheckBox(permissionLabels[i]);
            permissionPanel.add(permissionBoxes[i]);
        }

        JComboBox<String> role = new JComboBox<>(
                new String[] {
                        "Manager",
                        "Support Manager",
                        "Operations Manager",
                        "Finance Manager",
                        "Security Officer",
                        "Technical Admin",
                        "Analytics Admin",
                        "HR Admin",
                        "Marketing Admin"
                });

        JPanel form = new JPanel(
                new GridLayout(
                        0,
                        2,
                        10,
                        10));

        form.setBorder(
                new EmptyBorder(
                        15,
                        15,
                        15,
                        15));

        form.add(
                new JLabel("Full Name"));

        form.add(nameField);

        form.add(
                new JLabel("Username"));

        form.add(usernameField);

        form.add(
                new JLabel("Email"));

        form.add(emailField);

        form.add(
                new JLabel("Phone"));

        form.add(phoneField);

        form.add(
                new JLabel("Employee ID"));

        form.add(employeeIdField);

        form.add(
                new JLabel("Password"));

        form.add(passwordField);

        form.add(
                new JLabel("Department"));

        form.add(department);

        form.add(
                new JLabel("Role"));

        form.add(role);

        form.add(
                new JLabel("Permissions"));

        form.add(permissionPanel);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Create New Admin",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField
                .getText()
                .trim();

        String username = usernameField
                .getText()
                .trim()
                .toLowerCase();

        String email = emailField
                .getText()
                .trim()
                .toLowerCase(Locale.ROOT);

        String phone = phoneField
                .getText()
                .trim();

        String employeeId = employeeIdField
                .getText()
                .trim();

        String password = new String(
                passwordField
                        .getPassword());

        String dept = String.valueOf(
                department
                        .getSelectedItem());

        String adminRole = String.valueOf(
                role
                        .getSelectedItem());

        if (name.isEmpty()
                ||
                username.isEmpty()
                ||
                email.isEmpty()
                ||
                phone.isEmpty()
                ||
                employeeId.isEmpty()
                ||
                password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all required fields.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        String permissionJson = buildPermissionJson(
                permissionKeys,
                permissionBoxes);

        createAdmin(
                name,
                username,
                email,
                phone,
                password,
                employeeId,
                dept,
                adminRole,
                permissionJson);
    }

    // =========================================================
    // INSERT ADMIN
    // =========================================================

    private void createAdmin(
            String name,
            String username,
            String email,
            String phone,
            String password,
            String employeeId,
            String department,
            String role,
            String permissionJson) {

        try {
            new AccountDAO().createAdminAccount(
                    name,
                    username,
                    email,
                    phone,
                    password,
                    employeeId,
                    department,
                    role,
                    permissionJson);

            JOptionPane.showMessageDialog(
                    this,
                    "Admin created successfully.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loadAdmins();

        } catch (SQLException | IllegalArgumentException e) {
            showError(e);
        }
    }

    // =========================================================
    // ACTIONS
    // =========================================================

    private void showAdminActions(
            int row) {

        int adminId = ((Number) tableModel
                .getValueAt(
                        row,
                        0))
                .intValue();

        String name = String.valueOf(
                tableModel
                        .getValueAt(
                                row,
                                1));

        String[] options = {
                "View Profile",
                "Edit Admin",
                "Permissions",
                "Activate",
                "Deactivate",
                "Cancel"
        };

        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select action for "
                        + name,
                "Admin Actions",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]);

        if (selected == null) {
            return;
        }

        switch (selected) {

            case "View Profile" ->
                viewAdmin(adminId);

            case "Edit Admin" ->
                editAdmin(adminId);

            case "Permissions" ->
                showAdminPermissions(
                        adminId);

            case "Activate" ->
                changeAdminStatus(
                        adminId,
                        "Active");

            case "Deactivate" ->
                changeAdminStatus(
                        adminId,
                        "Inactive");
        }
    }

    // =========================================================
    // VIEW ADMIN
    // =========================================================

    private void viewAdmin(
            int adminId) {

        String sql = """
                SELECT
                    a.full_name AS name,
                    a.username,
                    a.email,
                    a.phone,
                    a.status,
                    ai.employee_id,
                    ai.department,
                    ai.admin_role,
                    ai.permission
                FROM admin_info ai
                INNER JOIN account a
                    ON ai.account_id = a.id
                WHERE ai.id=?
                """;

        try (
                Connection con = getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(
                    1,
                    adminId);

            ResultSet rs = ps.executeQuery();

            if (!rs.next()) {

                return;
            }

            String message = """
                    ADMIN PROFILE

                    Name: %s
                    Username: %s
                    Email: %s
                    Phone: %s

                    Employee ID: %s

                    Department: %s
                    Role: %s
                    Status: %s
                    Permissions: %s
                    """.formatted(
                    safe(
                            rs.getString(
                                    "name")),
                    safe(
                            rs.getString(
                                    "username")),
                    safe(
                            rs.getString(
                                    "email")),
                    safe(
                            rs.getString(
                                    "phone")),
                    safe(
                            rs.getString(
                                    "employee_id")),
                    safe(
                            rs.getString(
                                    "department")),
                    safe(
                            rs.getString(
                                    "admin_role")),
                    safe(
                            rs.getString(
                                    "status")),
                    safe(
                            rs.getString(
                                    "permission")));

            JOptionPane.showMessageDialog(
                    this,
                    message,
                    "Admin Profile",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {

            showError(e);
        }
    }

    // =========================================================
    // EDIT ADMIN
    // =========================================================

    private void editAdmin(
            int adminId) {

        JOptionPane.showMessageDialog(
                this,
                "Edit Admin window can be connected "
                        + "to the admin profile form.",
                "Edit Admin",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // =========================================================
    // PERMISSIONS
    // =========================================================

    private void showAdminPermissions(
            int adminId) {

        String[] permissionKeys = {
                "manage_users",
                "manage_drivers",
                "manage_rides",
                "manage_finance",
                "view_reports",
                "manage_support",
                "manage_security"
        };

        String[] permissionLabels = {
                "Manage Users",
                "Manage Drivers",
                "Manage & Monitor Rides",
                "Payment & Earnings",
                "Reports & Analytics",
                "User & Driver Support",
                "Complaint / Fraud / Security"
        };

        String permissionJson;

        try (
                Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT permission FROM admin_info WHERE id=?")) {

            ps.setInt(1, adminId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    showError(new SQLException("Admin record not found."));
                    return;
                }

                permissionJson = safe(rs.getString("permission"));
            }

        } catch (SQLException e) {
            showError(e);
            return;
        }

        JCheckBox[] permissionBoxes = new JCheckBox[permissionKeys.length];

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(
                        panel,
                        BoxLayout.Y_AXIS));

        panel.setBorder(
                new EmptyBorder(
                        10,
                        15,
                        10,
                        15));

        for (int i = 0; i < permissionKeys.length; i++) {
            permissionBoxes[i] = new JCheckBox(permissionLabels[i]);
            permissionBoxes[i].setSelected(
                    hasPermission(permissionJson, permissionKeys[i]));
            panel.add(permissionBoxes[i]);
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Admin Permissions",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {

            String updatedPermissionJson = buildPermissionJson(
                    permissionKeys,
                    permissionBoxes);

            String sql = """
                    UPDATE admin_info
                    SET permission=?
                    WHERE id=?
                    """;

            try (
                    Connection con = getConnection();
                    PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, updatedPermissionJson);
                ps.setInt(2, adminId);
                ps.executeUpdate();

            } catch (SQLException e) {
                showError(e);
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Permissions updated.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // =========================================================
    // CHANGE STATUS
    // =========================================================

    private void changeAdminStatus(
            int adminId,
            String status) {

        String sql = """
                UPDATE account a
                INNER JOIN admin_info ai
                    ON ai.account_id = a.id
                SET a.status=?
                WHERE ai.id=?
                """;

        try (
                Connection con = getConnection();

                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(
                    1,
                    toDatabaseAccountStatus(status));

            ps.setInt(
                    2,
                    adminId);

            ps.executeUpdate();

            loadAdmins();

            JOptionPane.showMessageDialog(
                    this,
                    "Admin status changed to "
                            + status + ".",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {

            showError(e);
        }
    }

    // =========================================================
    // SYSTEM SETTINGS
    // =========================================================

    private void showSystemSettings() {

        JCheckBox maintenance = new JCheckBox(
                "Enable Maintenance Mode");

        JCheckBox registration = new JCheckBox(
                "Allow New User Registration",
                true);

        JCheckBox rideBooking = new JCheckBox(
                "Allow Ride Booking",
                true);

        JCheckBox payment = new JCheckBox(
                "Enable Digital Payment",
                true);

        JCheckBox notification = new JCheckBox(
                "Enable System Notifications",
                true);

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(
                        panel,
                        BoxLayout.Y_AXIS));

        panel.setBorder(
                new EmptyBorder(
                        12,
                        15,
                        12,
                        15));

        panel.add(maintenance);

        panel.add(registration);

        panel.add(rideBooking);

        panel.add(payment);

        panel.add(notification);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "System Settings",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {

            systemStatusLabel.setText(
                    maintenance.isSelected()
                            ? "MAINTENANCE"
                            : "ONLINE");

            systemStatusLabel.setForeground(
                    maintenance.isSelected()
                            ? ORANGE
                            : GREEN);

            JOptionPane.showMessageDialog(
                    this,
                    "System settings updated.",
                    "Settings",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // =========================================================
    // PERMISSION GROUPS
    // =========================================================

    private void showPermissionGroups() {

        String[] groups = {
                "User Manager",
                "Driver Manager",
                "Operations Manager",
                "Finance Manager",
                "Support Manager",
                "Security Officer",
                "Technical Support",
                "Analytics Manager",
                "HR Manager",
                "Marketing Manager"
        };

        JList<String> list = new JList<>(groups);

        list.setVisibleRowCount(10);

        JScrollPane scroll = new JScrollPane(list);

        scroll.setPreferredSize(
                new Dimension(
                        280,
                        250));

        JOptionPane.showMessageDialog(
                this,
                scroll,
                "Permission Groups",
                JOptionPane.PLAIN_MESSAGE);
    }

    // =========================================================
    // BACKUP
    // =========================================================

    private void createBackup() {

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Create a database backup now?",
                "Database Backup",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        /*
         * Actual mysqldump implementation can be
         * connected here.
         */

        JOptionPane.showMessageDialog(
                this,
                "Backup request created.\n"
                        + "Connect this action to mysqldump "
                        + "for actual database backup.",
                "Backup",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // =========================================================
    // MAINTENANCE
    // =========================================================

    private void showMaintenance() {

        JPanel panel = new JPanel(
                new GridLayout(
                        0,
                        2,
                        10,
                        10));

        panel.setBorder(
                new EmptyBorder(
                        15,
                        15,
                        15,
                        15));

        JLabel application = new JLabel(
                "Application");

        JLabel applicationStatus = new JLabel(
                "ONLINE");

        applicationStatus.setForeground(
                GREEN);

        JLabel database = new JLabel(
                "Database");

        JLabel databaseStatus = new JLabel(
                "CONNECTED");

        databaseStatus.setForeground(
                GREEN);

        JLabel server = new JLabel(
                "Server");

        JLabel serverStatus = new JLabel(
                "RUNNING");

        serverStatus.setForeground(
                GREEN);

        JLabel backup = new JLabel(
                "Last Backup");

        JLabel backupStatus = new JLabel(
                "Not configured");

        panel.add(application);

        panel.add(applicationStatus);

        panel.add(database);

        panel.add(databaseStatus);

        panel.add(server);

        panel.add(serverStatus);

        panel.add(backup);

        panel.add(backupStatus);

        JOptionPane.showMessageDialog(
                this,
                panel,
                "System Maintenance",
                JOptionPane.PLAIN_MESSAGE);
    }

    // =========================================================
    // DATABASE STATUS
    // =========================================================

    private void checkDatabaseStatus() {

        try (
                Connection con = getConnection()) {

            if (con != null
                    &&
                    !con.isClosed()) {

                databaseStatusLabel.setText(
                        "CONNECTED");

                databaseStatusLabel
                        .setForeground(
                                GREEN);

            } else {

                databaseStatusLabel.setText(
                        "OFFLINE");

                databaseStatusLabel
                        .setForeground(
                                RED);
            }

        } catch (SQLException e) {

            databaseStatusLabel.setText(
                    "OFFLINE");

            databaseStatusLabel
                    .setForeground(
                            RED);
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
                    "Active")) {

                label.setForeground(
                        GREEN);

            } else {

                label.setForeground(
                        RED);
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
                            "Actions",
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

        private final JButton button = smallButton(
                "Actions",
                PURPLE);

        ActionEditor(
                JCheckBox checkBox) {

            super(checkBox);

            panel.setBackground(
                    Color.WHITE);

            panel.add(button);

            button.addActionListener(
                    e -> {

                        int row = adminTable
                                .getEditingRow();

                        if (row < 0) {
                            return;
                        }

                        stopCellEditing();

                        showAdminActions(row);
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
    // BUTTONS
    // =========================================================

    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setPreferredSize(
                new Dimension(
                        125,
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
                        75,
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

    private Connection getConnection() throws SQLException {

        Connection connection = DatabaseConnection.getConnection();

        if (connection == null) {
            throw new SQLException("Database connection is unavailable.");
        }

        return connection;
    }

    private String toDatabaseAccountStatus(String status) {

        if (status == null || status.isBlank()) {
            return "";
        }

        return switch (status.trim().toUpperCase(Locale.ROOT)) {
            case "ACTIVE" -> "ACTIVE";
            case "INACTIVE" -> "INACTIVE";
            case "BLOCKED" -> "BLOCKED";
            default -> status.trim().toUpperCase(Locale.ROOT);
        };
    }

    private String toReadableAccountStatus(String status) {

        return switch (toDatabaseAccountStatus(status)) {
            case "ACTIVE" -> "Active";
            case "INACTIVE" -> "Inactive";
            case "BLOCKED" -> "Blocked";
            default -> safe(status);
        };
    }

    private String buildPermissionJson(
            String[] keys,
            JCheckBox[] boxes) {

        StringBuilder json = new StringBuilder("{");

        for (int i = 0; i < keys.length; i++) {
            if (i > 0) {
                json.append(',');
            }

            json.append('"')
                    .append(keys[i])
                    .append("\":")
                    .append(boxes[i].isSelected());
        }

        return json.append('}').toString();
    }

    private boolean hasPermission(
            String permissionJson,
            String key) {

        if (permissionJson == null) {
            return false;
        }

        String token = "\"" + key + "\"";
        int keyIndex = permissionJson.indexOf(token);

        if (keyIndex < 0) {
            return false;
        }

        int colonIndex = permissionJson.indexOf(':', keyIndex + token.length());

        if (colonIndex < 0) {
            return false;
        }

        return permissionJson
                .substring(colonIndex + 1)
                .trim()
                .startsWith("true");
    }

    private String safe(
            String value) {

        return value == null
                ? ""
                : value;
    }

    private void showError(
            Exception e) {

        JOptionPane.showMessageDialog(
                this,
                "Operation failed.\n\n"
                        + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
