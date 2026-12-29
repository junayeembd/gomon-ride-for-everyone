package com.gomon.ui.superadmin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.JOptionPane;

import com.gomon.service.AdminAuthorizationService;
import com.gomon.session.SessionManager;
import com.gomon.ui.admin.panels.AdminSystemManagementPanel;
import com.gomon.ui.admin.panels.DriverManagementPanel;
import com.gomon.ui.admin.panels.RideManagementPanel;
import com.gomon.ui.admin.panels.ReportsAnalyticsPanel;
import com.gomon.ui.admin.panels.SchemaTablePanel;
import com.gomon.ui.admin.panels.UnsupportedFeaturePanel;
import com.gomon.ui.admin.panels.UserManagementPanel;
import com.gomon.ui.admin.panels.PaymentEarningsPanel;
import com.gomon.ui.admin.panels.VehicleManagementPanel;

public class SuperAdminDashboard extends JFrame {

        private final JPanel contentPanel = new JPanel(new BorderLayout());
        private JScrollPane contentScroll;

        public SuperAdminDashboard() {

                if (!AdminAuthorizationService.isSuperAdmin(
                        SessionManager.getCurrentUser())) {
                        JOptionPane.showMessageDialog(
                                null,
                                "SUPER_ADMIN access is required.",
                                "Access Denied",
                                JOptionPane.ERROR_MESSAGE);
                        dispose();
                        return;
                }

                setTitle("GOMON - Super Admin Dashboard");

                setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

                setMinimumSize(
                                new Dimension(1200, 700));

                setSize(
                                1500,
                                900);

                setLocationRelativeTo(null);

                // =====================================================
                // MAIN FRAME
                // =====================================================

                JPanel mainPanel = new JPanel(new BorderLayout());

                mainPanel.setBackground(
                                new Color(245, 247, 252));

                // =====================================================
                // SIDEBAR
                // =====================================================

                SuperAdminSidebarPanel sidebar = new SuperAdminSidebarPanel(this);

                mainPanel.add(
                                sidebar,
                                BorderLayout.WEST);

                // =====================================================
                // HOME CONTENT
                // =====================================================

                contentPanel.setBackground(new Color(245, 247, 252));
                contentPanel.add(new SuperAdminDashboardHomePanel(), BorderLayout.CENTER);

                contentScroll = new JScrollPane(contentPanel);

                contentScroll.setBorder(null);

                contentScroll.setHorizontalScrollBarPolicy(
                                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

                contentScroll.setVerticalScrollBarPolicy(
                                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

                contentScroll.getVerticalScrollBar()
                                .setUnitIncrement(18);

                contentScroll.setBackground(
                                new Color(245, 247, 252));

                mainPanel.add(
                                contentScroll,
                                BorderLayout.CENTER);

                setContentPane(mainPanel);

                setVisible(true);

                SwingUtilities.invokeLater(() -> {
                        contentScroll
                                        .getVerticalScrollBar()
                                        .setValue(0);
                });
        }

        public void showDashboard() {
                showPanel(new SuperAdminDashboardHomePanel());
        }

        public void showPanel(JPanel panel) {
                contentPanel.removeAll();
                contentPanel.add(panel, BorderLayout.CENTER);
                contentPanel.revalidate();
                contentPanel.repaint();
                if (contentScroll != null) {
                        contentScroll.getVerticalScrollBar().setValue(0);
                }
        }

        public void openModule(String title) {
                switch (title) {
                        case "Admins", "Permissions" -> showPanel(new AdminSystemManagementPanel());
                        case "Users" -> showPanel(new UserManagementPanel());
                        case "Drivers" -> showPanel(new DriverManagementPanel());
                        case "Rides", "Bookings" -> showPanel(new RideManagementPanel());
                        case "Vehicles" -> showPanel(new VehicleManagementPanel());
                        case "Payments" -> showPanel(new PaymentEarningsPanel());
                        case "Earnings", "Reports & Analytics" -> showPanel(new ReportsAnalyticsPanel());
                        case "Wallet & Transactions" -> showPanel(new UnsupportedFeaturePanel(
                                        title, "No wallets table exists in the current schema."));
                        case "Complaints" -> showPanel(new UnsupportedFeaturePanel(
                                        title, "No complaint or support table exists in the current schema."));
                        case "System Logs" -> showPanel(new UnsupportedFeaturePanel(
                                        title, "No system logs table exists in the current schema."));
                        case "Settings" -> showPanel(new UnsupportedFeaturePanel(
                                        title, "Settings require a documented settings table."));
                        default -> showDashboard();
                }
        }

        public static void main(String[] args) {

                SwingUtilities.invokeLater(() -> {

                        try {

                                UIManager.setLookAndFeel(
                                                UIManager.getSystemLookAndFeelClassName());

                        } catch (Exception ignored) {
                        }

                        new SuperAdminDashboard();
                });
        }
}
