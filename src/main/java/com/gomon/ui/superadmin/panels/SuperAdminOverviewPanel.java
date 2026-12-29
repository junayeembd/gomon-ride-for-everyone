package com.gomon.ui.superadmin.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Cursor;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.SwingWorker;

import com.gomon.dao.AdminDashboardDAO;
import com.gomon.ui.components.ShadowCard;
import com.gomon.ui.superadmin.SuperAdminHeaderPanel;

public class SuperAdminOverviewPanel extends JPanel {

        private final AdminDashboardDAO dashboardDAO = new AdminDashboardDAO();
        private JLabel usersValue;
        private JLabel driversValue;
        private JLabel ridesValue;
        private JLabel earningsValue;

        public SuperAdminOverviewPanel() {

                setOpaque(false);

                setLayout(
                                new BoxLayout(
                                                this,
                                                BoxLayout.Y_AXIS));

                // =====================================================
                // HEADER
                // =====================================================

                SuperAdminHeaderPanel header = new SuperAdminHeaderPanel();

                header.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                add(header);

                add(
                                Box.createVerticalStrut(18));

                // =====================================================
                // STATISTICS
                // =====================================================

                JPanel statistics = createStatistics();

                statistics.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                add(statistics);

                add(
                                Box.createVerticalStrut(18));

                // =====================================================
                // CHARTS
                // =====================================================

                JPanel charts = createChartsSection();

                charts.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                add(charts);

                add(
                                Box.createVerticalStrut(18));

                // =====================================================
                // LOWER SECTION
                // =====================================================

                JPanel lower = createLowerSection();

                lower.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                add(lower);

                add(
                                Box.createVerticalStrut(18));

                // =====================================================
                // QUICK ACTIONS
                // =====================================================

                JPanel quickActions = createQuickActions();

                quickActions.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                add(quickActions);

                loadStatistics();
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

                panel.setPreferredSize(
                                new Dimension(
                                                0,
                                                120));

                panel.setMinimumSize(
                                new Dimension(
                                                0,
                                                120));

                panel.setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                120));

                // -----------------------------------------------------
                // TOTAL USERS
                // -----------------------------------------------------

                panel.add(
                                createStatCard(
                                                "👥",
                                                "Total Users",
                                                "Loading...",
                                                "Database-backed",
                                                new Color(
                                                                98,
                                                                71,
                                                                255)));

                // -----------------------------------------------------
                // TOTAL DRIVERS
                // -----------------------------------------------------

                panel.add(
                                createStatCard(
                                                "●",
                                                "Total Drivers",
                                                "Loading...",
                                                "Database-backed",
                                                new Color(
                                                                52,
                                                                115,
                                                                225)));

                // -----------------------------------------------------
                // TOTAL RIDES
                // -----------------------------------------------------

                panel.add(
                                createStatCard(
                                                "🚗",
                                                "Total Rides",
                                                "Loading...",
                                                "Database-backed",
                                                new Color(
                                                                39,
                                                                174,
                                                                96)));

                // -----------------------------------------------------
                // TOTAL EARNINGS
                // -----------------------------------------------------

                panel.add(
                                createStatCard(
                                                "৳",
                                                "Total Earnings",
                                                "Loading...",
                                                "Completed ride fares",
                                                new Color(
                                                                241,
                                                                175,
                                                                35)));

                // -----------------------------------------------------
                // TOTAL COMPLAINTS
                // -----------------------------------------------------

                panel.add(
                                createStatCard(
                                                "!",
                                                "Total Complaints",
                                                "N/A",
                                                "Unsupported: no table",
                                                new Color(
                                                                231,
                                                                76,
                                                                60)));

                return panel;
        }

        // =========================================================
        // STAT CARD
        // =========================================================

        private JPanel createStatCard(
                        String icon,
                        String title,
                        String value,
                        String trend,
                        Color iconColor) {

                ShadowCard card = new ShadowCard();

                card.setCardColor(
                                Color.WHITE);

                card.setLayout(
                                new BorderLayout());

                JPanel root = new JPanel();

                root.setOpaque(false);

                root.setLayout(
                                new BoxLayout(
                                                root,
                                                BoxLayout.X_AXIS));

                root.setBorder(
                                new EmptyBorder(
                                                14,
                                                14,
                                                14,
                                                14));

                // -----------------------------------------------------
                // ICON
                // -----------------------------------------------------

                JPanel iconPanel = new JPanel(
                                new java.awt.GridBagLayout());

                iconPanel.setBackground(
                                iconColor);

                iconPanel.setPreferredSize(
                                new Dimension(
                                                54,
                                                54));

                iconPanel.setMinimumSize(
                                new Dimension(
                                                54,
                                                54));

                iconPanel.setMaximumSize(
                                new Dimension(
                                                54,
                                                54));

                JLabel iconLabel = new JLabel(
                                icon);

                iconLabel.setFont(
                                new Font(
                                                "Segoe UI Emoji",
                                                Font.BOLD,
                                                21));

                iconLabel.setForeground(
                                Color.WHITE);

                iconPanel.add(
                                iconLabel);

                // -----------------------------------------------------
                // INFO
                // -----------------------------------------------------

                JPanel info = new JPanel();

                info.setOpaque(false);

                info.setLayout(
                                new BoxLayout(
                                                info,
                                                BoxLayout.Y_AXIS));

                info.setBorder(
                                new EmptyBorder(
                                                0,
                                                12,
                                                0,
                                                0));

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
                                                130));

                String displayedValue = switch (title) {
                        case "Total Users", "Total Drivers", "Total Rides", "Total Earnings" -> "Loading...";
                        case "Total Complaints" -> "N/A";
                        default -> value;
                };
                JLabel valueLabel = new JLabel(
                                displayedValue);

                if ("Total Users".equals(title)) {
                        usersValue = valueLabel;
                } else if ("Total Drivers".equals(title)) {
                        driversValue = valueLabel;
                } else if ("Total Rides".equals(title)) {
                        ridesValue = valueLabel;
                } else if ("Total Earnings".equals(title)) {
                        earningsValue = valueLabel;
                }

                valueLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                20));

                valueLabel.setForeground(
                                new Color(
                                                30,
                                                30,
                                                40));

                String trendText = "Total Complaints".equals(title)
                                ? "Unsupported: no table"
                                : "Loaded from database";
                JLabel trendLabel = new JLabel(
                                trendText);

                trendLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                10));

                trendLabel.setForeground(
                                trend.contains("↓")
                                                ? new Color(
                                                                231,
                                                                76,
                                                                60)
                                                : new Color(
                                                                34,
                                                                197,
                                                                94));

                info.add(
                                titleLabel);

                info.add(
                                Box.createVerticalStrut(3));

                info.add(
                                valueLabel);

                info.add(
                                Box.createVerticalStrut(3));

                info.add(
                                trendLabel);

                root.add(
                                iconPanel);

                root.add(
                                info);

                card.add(
                                root,
                                BorderLayout.CENTER);

                return card;
        }

        private void loadStatistics() {
                new SwingWorker<AdminDashboardDAO.DashboardStats, Void>() {
                        @Override
                        protected AdminDashboardDAO.DashboardStats doInBackground() {
                                return dashboardDAO.getStatistics();
                        }

                        @Override
                        protected void done() {
                                try {
                                        AdminDashboardDAO.DashboardStats stats = get();
                                        usersValue.setText(String.valueOf(stats.users()));
                                        driversValue.setText(String.valueOf(stats.drivers()));
                                        ridesValue.setText(String.valueOf(stats.totalRides()));
                                        earningsValue.setText(String.format("৳ %.0f", stats.earnings()));
                                } catch (Exception e) {
                                        usersValue.setText("Unavailable");
                                        driversValue.setText("Unavailable");
                                        ridesValue.setText("Unavailable");
                                        earningsValue.setText("Unavailable");
                                }
                        }
                }.execute();
        }

        // =========================================================
        // CHART SECTION
        // =========================================================

        private JPanel createChartsSection() {

                JPanel section = new JPanel(
                                new GridLayout(
                                                1,
                                                2,
                                                18,
                                                0));

                section.setOpaque(false);

                section.setPreferredSize(
                                new Dimension(
                                                0,
                                                330));

                section.setMinimumSize(
                                new Dimension(
                                                0,
                                                330));

                section.setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                330));

                section.add(
                                createRidesOverviewCard());

                section.add(
                                createUserRoleCard());

                return section;
        }

        // =========================================================
        // RIDES OVERVIEW
        // =========================================================

        private JPanel createRidesOverviewCard() {

                ShadowCard card = new ShadowCard();

                card.setCardColor(
                                Color.WHITE);

                card.setLayout(
                                new BorderLayout());

                JPanel root = new JPanel(
                                new BorderLayout());

                root.setOpaque(false);

                root.setBorder(
                                new EmptyBorder(
                                                16,
                                                16,
                                                12,
                                                16));

                JLabel title = new JLabel(
                                "Rides Overview");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                18));

                title.setForeground(
                                new Color(
                                                35,
                                                35,
                                                35));

                root.add(
                                title,
                                BorderLayout.NORTH);

                JPanel chart = createUnavailableVisualization(
                                "Ride trend requires a documented reporting query.");

                root.add(
                                chart,
                                BorderLayout.CENTER);

                card.add(
                                root,
                                BorderLayout.CENTER);

                return card;
        }

        // =========================================================
        // USER ROLE
        // =========================================================

        private JPanel createUserRoleCard() {

                ShadowCard card = new ShadowCard();

                card.setCardColor(
                                Color.WHITE);

                card.setLayout(
                                new BorderLayout());

                JPanel root = new JPanel(
                                new BorderLayout());

                root.setOpaque(false);

                root.setBorder(
                                new EmptyBorder(
                                                16,
                                                16,
                                                12,
                                                16));

                JLabel title = new JLabel(
                                "User Role Distribution");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                18));

                title.setForeground(
                                new Color(
                                                35,
                                                35,
                                                35));

                root.add(
                                title,
                                BorderLayout.NORTH);

                JPanel chart = createUnavailableVisualization(
                                "Role distribution is available in User Management.");

                root.add(
                                chart,
                                BorderLayout.CENTER);

                card.add(
                                root,
                                BorderLayout.CENTER);

                return card;
        }

        // =========================================================
        // LOWER SECTION
        // =========================================================

        private JPanel createLowerSection() {

                JPanel section = new JPanel(
                                new GridLayout(
                                                1,
                                                2,
                                                18,
                                                0));

                section.setOpaque(false);

                section.setPreferredSize(
                                new Dimension(
                                                0,
                                                285));

                section.setMinimumSize(
                                new Dimension(
                                                0,
                                                285));

                section.setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                285));

                section.add(
                                createPendingActions());

                section.add(
                                createRevenueOverview());

                return section;
        }

        // =========================================================
        // PENDING ACTIONS
        // =========================================================

        private JPanel createPendingActions() {

                ShadowCard card = new ShadowCard();

                card.setCardColor(
                                Color.WHITE);

                card.setLayout(
                                new BorderLayout());

                JPanel root = new JPanel(
                                new BorderLayout());

                root.setOpaque(false);

                root.setBorder(
                                new EmptyBorder(
                                                16,
                                                16,
                                                16,
                                                16));

                JLabel title = new JLabel(
                                "Pending Actions");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                18));

                root.add(
                                title,
                                BorderLayout.NORTH);

                JPanel grid = new JPanel(
                                new GridLayout(
                                                2,
                                                2,
                                                12,
                                                12));

                grid.setOpaque(false);

                grid.add(
                                createPendingCard(
                                                "Driver Verification",
                                                "N/A",
                                                "No verification status column",
                                                new Color(
                                                                241,
                                                                196,
                                                                15)));

                grid.add(
                                createPendingCard(
                                                "Admin Requests",
                                                "N/A",
                                                "No request status column",
                                                new Color(
                                                                52,
                                                                152,
                                                                219)));

                grid.add(
                                createPendingCard(
                                                "Complaints",
                                                "N/A",
                                                "No complaints table",
                                                new Color(
                                                                231,
                                                                76,
                                                                60)));

                grid.add(
                                createPendingCard(
                                                "Refund Requests",
                                                "N/A",
                                                "No refund table",
                                                new Color(
                                                                39,
                                                                174,
                                                                96)));

                root.add(
                                grid,
                                BorderLayout.CENTER);

                card.add(
                                root,
                                BorderLayout.CENTER);

                return card;
        }

        // =========================================================
        // PENDING CARD
        // =========================================================

        private JPanel createPendingCard(
                        String title,
                        String value,
                        String status,
                        Color color) {

                JPanel card = new JPanel();

                card.setBackground(
                                new Color(
                                                248,
                                                249,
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
                                                100,
                                                100,
                                                110));

                JLabel valueLabel = new JLabel(
                                value);

                valueLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                21));

                valueLabel.setForeground(
                                new Color(
                                                35,
                                                35,
                                                35));

                JLabel statusLabel = new JLabel(
                                status);

                statusLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                10));

                statusLabel.setForeground(
                                color);

                card.add(
                                titleLabel);

                card.add(
                                Box.createVerticalStrut(3));

                card.add(
                                valueLabel);

                card.add(
                                Box.createVerticalStrut(3));

                card.add(
                                statusLabel);

                return card;
        }

        // =========================================================
        // REVENUE
        // =========================================================

        private JPanel createRevenueOverview() {

                ShadowCard card = new ShadowCard();

                card.setCardColor(
                                Color.WHITE);

                card.setLayout(
                                new BorderLayout());

                JPanel root = new JPanel(
                                new BorderLayout());

                root.setOpaque(false);

                root.setBorder(
                                new EmptyBorder(
                                                16,
                                                16,
                                                12,
                                                16));

                JLabel title = new JLabel(
                                "Revenue Overview");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                18));

                title.setForeground(
                                new Color(
                                                35,
                                                35,
                                                35));

                root.add(
                                title,
                                BorderLayout.NORTH);

                JPanel chart = createUnavailableVisualization(
                                "Open Reports & Analytics for database-backed revenue data.");

                root.add(
                                chart,
                                BorderLayout.CENTER);

                card.add(
                                root,
                                BorderLayout.CENTER);

                return card;
        }

        private JPanel createUnavailableVisualization(String message) {
                JPanel panel = new JPanel(new GridBagLayout());
                panel.setOpaque(false);
                JLabel label = new JLabel(message);
                label.setForeground(new Color(110, 110, 125));
                label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                panel.add(label);
                return panel;
        }

        // =========================================================
        // QUICK ACTIONS
        // =========================================================

        private JPanel createQuickActions() {

                JPanel panel = new JPanel(
                                new GridLayout(
                                                1,
                                                6,
                                                14,
                                                0));

                panel.setOpaque(false);

                panel.setPreferredSize(
                                new Dimension(
                                                0,
                                                105));

                panel.setMinimumSize(
                                new Dimension(
                                                0,
                                                105));

                panel.setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                105));

                panel.add(
                                createAction(
                                                "♛",
                                                "Create Admin",
                                                "Add new admin",
                                                new Color(98, 71, 255)));

                panel.add(
                                createAction(
                                                "♙",
                                                "Manage Permissions",
                                                "Role & permission",
                                                new Color(52, 115, 225)));

                panel.add(
                                createAction(
                                                "▤",
                                                "System Logs",
                                                "View system logs",
                                                new Color(39, 174, 96)));

                panel.add(
                                createAction(
                                                "▥",
                                                "Generate Reports",
                                                "Analytics & reports",
                                                new Color(241, 175, 35)));

                panel.add(
                                createAction(
                                                "☁",
                                                "Backup Database",
                                                "Backup & restore",
                                                new Color(231, 76, 60)));

                panel.add(
                                createAction(
                                                "◉",
                                                "Support Center",
                                                "Go to support",
                                                new Color(120, 70, 210)));

                return panel;
        }

        // =========================================================
        // QUICK ACTION CARD
        // =========================================================

        private JPanel createAction(
                        String icon,
                        String title,
                        String subtitle,
                        Color accentColor) {

                ShadowCard card = new ShadowCard();

                card.setCardColor(Color.WHITE);

                card.setLayout(
                                new BorderLayout(8, 0));

                card.setBorder(
                                new EmptyBorder(
                                                10,
                                                10,
                                                10,
                                                8));

                JPanel iconPanel = new JPanel(
                                new java.awt.GridBagLayout());

                iconPanel.setBackground(
                                accentColor);

                iconPanel.setPreferredSize(
                                new Dimension(50, 54));

                iconPanel.setMinimumSize(
                                new Dimension(50, 54));

                iconPanel.setMaximumSize(
                                new Dimension(50, 54));

                JLabel iconLabel = new JLabel(
                                icon,
                                JLabel.CENTER);

                iconLabel.setForeground(
                                Color.WHITE);

                iconLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                18));

                iconPanel.add(iconLabel);

                JPanel text = new JPanel();

                text.setOpaque(false);

                text.setLayout(
                                new BoxLayout(
                                                text,
                                                BoxLayout.Y_AXIS));

                JLabel titleLabel = new JLabel(title);

                titleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                12));

                titleLabel.setForeground(
                                new Color(
                                                30,
                                                30,
                                                40));

                JLabel subtitleLabel = new JLabel(subtitle);

                subtitleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                9));

                subtitleLabel.setForeground(
                                new Color(
                                                125,
                                                125,
                                                135));

                text.add(titleLabel);

                text.add(
                                Box.createVerticalStrut(3));

                text.add(subtitleLabel);

                JLabel arrow = new JLabel(
                                "›");

                arrow.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                18));

                arrow.setForeground(
                                new Color(
                                                185,
                                                185,
                                                195));

                card.add(
                                iconPanel,
                                BorderLayout.WEST);

                card.add(
                                text,
                                BorderLayout.CENTER);

                card.add(
                                arrow,
                                BorderLayout.EAST);

                card.setCursor(
                                Cursor.getPredefinedCursor(
                                                Cursor.HAND_CURSOR));

                return card;
        }
}
