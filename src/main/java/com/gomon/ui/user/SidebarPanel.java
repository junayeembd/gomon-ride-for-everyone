package com.gomon.ui.user;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.gomon.session.SessionManager;
import com.gomon.ui.auth.LoginPage;

public class SidebarPanel extends JPanel {

        // =========================================================
        // SIZE
        // =========================================================

        private static final int SIDEBAR_WIDTH = 270;

        // =========================================================
        // COLORS
        // =========================================================

        private static final Color SIDEBAR_COLOR = new Color(37, 99, 235); // Main Blue

        private static final Color ACTIVE_COLOR = new Color(255, 255, 255); // Active item white

        private static final Color ACTIVE_LIGHT = new Color(239, 246, 255); // Light blue

        private static final Color TEXT_COLOR = new Color(255, 255, 255); // White text

        private static final Color MUTED_TEXT = new Color(219, 234, 254); // Light blue-white

        private static final Color HOVER_COLOR = new Color(59, 130, 246); // Hover blue

        private static final Color LOGOUT_COLOR = new Color(255, 120, 120); // Logout

        // =========================================================
        // COMPONENTS
        // =========================================================

        private JPanel menuPanel;

        private JPanel activeMenu;

        private final List<JPanel> menuItems = new ArrayList<>();

        private SidebarListener sidebarListener;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public SidebarPanel() {

                initializePanel();

                createSidebar();
        }

        // =========================================================
        // INITIALIZE PANEL
        // =========================================================

        private void initializePanel() {

                setPreferredSize(
                                new Dimension(
                                                SIDEBAR_WIDTH,
                                                0));

                setMinimumSize(
                                new Dimension(
                                                SIDEBAR_WIDTH,
                                                0));

                setMaximumSize(
                                new Dimension(
                                                SIDEBAR_WIDTH,
                                                Integer.MAX_VALUE));

                setBackground(
                                SIDEBAR_COLOR);

                setOpaque(true);

                setLayout(
                                new BorderLayout());
        }

        // =========================================================
        // CREATE SIDEBAR
        // =========================================================

        private void createSidebar() {

                JPanel topPanel = new JPanel();

                topPanel.setOpaque(false);

                topPanel.setLayout(
                                new BoxLayout(
                                                topPanel,
                                                BoxLayout.Y_AXIS));

                // =====================================================
                // LOGO
                // =====================================================

                JPanel logoPanel = new JPanel();

                logoPanel.setOpaque(false);

                logoPanel.setLayout(
                                new BoxLayout(
                                                logoPanel,
                                                BoxLayout.Y_AXIS));

                logoPanel.setBorder(
                                new EmptyBorder(
                                                28,
                                                20,
                                                25,
                                                20));

                JLabel logoLabel = new JLabel("GOMON");

                logoLabel.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                logoLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                30));

                logoLabel.setForeground(
                                Color.WHITE);

                JLabel subtitleLabel = new JLabel("Ride for Everyone");

                subtitleLabel.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                subtitleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                12));

                subtitleLabel.setForeground(
                                MUTED_TEXT);

                logoPanel.add(logoLabel);

                logoPanel.add(
                                Box.createVerticalStrut(4));

                logoPanel.add(subtitleLabel);

                topPanel.add(logoPanel);

                // =====================================================
                // SEPARATOR
                // =====================================================

                JSeparator separator = new JSeparator();

                separator.setForeground(
                                new Color(
                                                70,
                                                75,
                                                135));

                separator.setBackground(
                                new Color(
                                                70,
                                                75,
                                                135));

                topPanel.add(separator);

                // =====================================================
                // MENU PANEL
                // =====================================================

                menuPanel = new JPanel();

                menuPanel.setOpaque(false);

                menuPanel.setBorder(
                                new EmptyBorder(
                                                20,
                                                12,
                                                10,
                                                12));

                menuPanel.setLayout(
                                new BoxLayout(
                                                menuPanel,
                                                BoxLayout.Y_AXIS));

                // =====================================================
                // MENU ITEMS
                // =====================================================

                addMenuItem(
                                "⌂",
                                "Dashboard",
                                SidebarPage.DASHBOARD);

                addMenuItem(
                                "🚗",
                                "Book a Ride",
                                SidebarPage.BOOK_RIDE);

                addMenuItem(
                                "🗺",
                                "My Rides",
                                SidebarPage.MY_RIDES);

                addMenuItem(
                                "🕘",
                                "Ride History",
                                SidebarPage.RIDE_HISTORY);

                addMenuItem(
                                "💳",
                                "Payments",
                                SidebarPage.PAYMENTS);

                addMenuItem(
                                "💬",
                                "Messages",
                                SidebarPage.MESSAGES);

                addMenuItem(
                                "🔔",
                                "Notifications",
                                SidebarPage.NOTIFICATIONS);

                addMenuItem(
                                "⭐",
                                "Favorites",
                                SidebarPage.FAVORITES);

                addMenuItem(
                                "🛡",
                                "Safety",
                                SidebarPage.SAFETY);

                addMenuItem(
                                "⚙",
                                "Settings",
                                SidebarPage.SETTINGS);

                topPanel.add(menuPanel);

                add(
                                topPanel,
                                BorderLayout.NORTH);

                // =====================================================
                // BOTTOM
                // =====================================================

                add(
                                createBottomPanel(),
                                BorderLayout.SOUTH);
        }

        // =========================================================
        // ADD MENU ITEM
        // =========================================================

        private void addMenuItem(
                        String icon,
                        String title,
                        SidebarPage page) {

                JPanel item = new JPanel(
                                new BorderLayout(
                                                14,
                                                0));

                item.setOpaque(false);

                item.setPreferredSize(
                                new Dimension(
                                                245,
                                                48));

                item.setMinimumSize(
                                new Dimension(
                                                200,
                                                48));

                item.setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                48));

                item.setBorder(
                                new EmptyBorder(
                                                0,
                                                14,
                                                0,
                                                10));

                // =====================================================
                // ICON
                // =====================================================

                JLabel iconLabel = new JLabel(icon);

                iconLabel.setPreferredSize(
                                new Dimension(
                                                30,
                                                30));

                iconLabel.setHorizontalAlignment(
                                JLabel.CENTER);

                iconLabel.setFont(
                                new Font(
                                                "Segoe UI Emoji",
                                                Font.PLAIN,
                                                18));

                iconLabel.setForeground(
                                TEXT_COLOR);

                // =====================================================
                // TITLE
                // =====================================================

                JLabel titleLabel = new JLabel(title);

                titleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                14));

                titleLabel.setForeground(
                                TEXT_COLOR);

                item.add(
                                iconLabel,
                                BorderLayout.WEST);

                item.add(
                                titleLabel,
                                BorderLayout.CENTER);

                // =====================================================
                // MOUSE
                // =====================================================

                MouseAdapter adapter = new MouseAdapter() {

                        @Override
                        public void mouseEntered(
                                        MouseEvent e) {

                                if (item != activeMenu) {

                                        item.setOpaque(true);

                                        item.setBackground(
                                                        HOVER_COLOR);

                                        item.repaint();
                                }
                        }

                        @Override
                        public void mouseExited(
                                        MouseEvent e) {

                                if (item != activeMenu) {

                                        item.setOpaque(false);

                                        item.repaint();
                                }
                        }

                        @Override
                        public void mouseClicked(
                                        MouseEvent e) {

                                setActiveMenu(item);

                                handleNavigation(page);
                        }
                };

                item.addMouseListener(adapter);

                iconLabel.addMouseListener(adapter);

                titleLabel.addMouseListener(adapter);

                item.setCursor(
                                Cursor.getPredefinedCursor(
                                                Cursor.HAND_CURSOR));

                menuItems.add(item);

                menuPanel.add(item);

                menuPanel.add(
                                Box.createVerticalStrut(5));

                // =====================================================
                // DEFAULT ACTIVE
                // =====================================================

                if (activeMenu == null &&
                                page == SidebarPage.DASHBOARD) {

                        setActiveMenu(item);
                }
        }

        // =========================================================
        // ACTIVE MENU
        // =========================================================

        public void setActiveMenu(
                        JPanel selected) {

                if (activeMenu != null &&
                                activeMenu != selected) {

                        activeMenu.setOpaque(false);

                        activeMenu.setBackground(null);

                        updateMenuTextColor(
                                        activeMenu,
                                        TEXT_COLOR);
                }

                activeMenu = selected;

                if (activeMenu == null) {
                        return;
                }

                activeMenu.setOpaque(true);

                activeMenu.setBackground(
                                ACTIVE_COLOR);

                updateMenuTextColor(
                                activeMenu,
                                new Color(37, 99, 235));

                activeMenu.repaint();

                menuPanel.revalidate();

                menuPanel.repaint();
        }

        // =========================================================
        // UPDATE TEXT COLOR
        // =========================================================

        private void updateMenuTextColor(
                        JPanel item,
                        Color color) {

                for (Component component : item.getComponents()) {

                        if (component instanceof JLabel label) {

                                label.setForeground(color);
                        }
                }
        }

        // =========================================================
        // NAVIGATION
        // =========================================================

        private void handleNavigation(
                        SidebarPage page) {

                if (sidebarListener != null) {

                        sidebarListener.onPageSelected(page);

                        return;
                }

                System.out.println(
                                "GOMON Navigation: " + page);
        }

        // =========================================================
        // BOTTOM PANEL
        // =========================================================

        private JPanel createBottomPanel() {

                JPanel bottom = new JPanel(
                                new BorderLayout());

                bottom.setOpaque(false);

                bottom.setBorder(
                                new EmptyBorder(
                                                10,
                                                12,
                                                20,
                                                12));

                // =====================================================
                // HELP
                // =====================================================

                JPanel help = createBottomButton(
                                "❓",
                                "Help & Support",
                                TEXT_COLOR);

                help.addMouseListener(
                                new MouseAdapter() {

                                        @Override
                                        public void mouseClicked(
                                                        MouseEvent e) {

                                                if (sidebarListener != null) {

                                                        sidebarListener
                                                                        .onPageSelected(
                                                                                        SidebarPage.HELP);
                                                }
                                        }

                                        @Override
                                        public void mouseEntered(
                                                        MouseEvent e) {

                                                help.setOpaque(true);

                                                help.setBackground(
                                                                HOVER_COLOR);
                                        }

                                        @Override
                                        public void mouseExited(
                                                        MouseEvent e) {

                                                help.setOpaque(false);
                                        }
                                });

                // =====================================================
                // LOGOUT
                // =====================================================

                JPanel logout = createBottomButton(
                                "⇥",
                                "Logout",
                                LOGOUT_COLOR);

                logout.addMouseListener(
                                new MouseAdapter() {

                                        @Override
                                        public void mouseClicked(
                                                        MouseEvent e) {

                                                performLogout();
                                        }

                                        @Override
                                        public void mouseEntered(
                                                        MouseEvent e) {

                                                logout.setOpaque(true);

                                                logout.setBackground(
                                                                new Color(
                                                                                90,
                                                                                40,
                                                                                65));
                                        }

                                        @Override
                                        public void mouseExited(
                                                        MouseEvent e) {

                                                logout.setOpaque(false);
                                        }
                                });

                JPanel buttons = new JPanel(
                                new GridLayout(
                                                2,
                                                1,
                                                0,
                                                5));

                buttons.setOpaque(false);

                buttons.add(help);

                buttons.add(logout);

                bottom.add(
                                buttons,
                                BorderLayout.CENTER);

                return bottom;
        }

        // =========================================================
        // BOTTOM BUTTON
        // =========================================================

        private JPanel createBottomButton(
                        String icon,
                        String title,
                        Color textColor) {

                JPanel panel = new JPanel(
                                new BorderLayout(
                                                12,
                                                0));

                panel.setOpaque(false);

                panel.setPreferredSize(
                                new Dimension(
                                                245,
                                                42));

                panel.setBorder(
                                new EmptyBorder(
                                                0,
                                                15,
                                                0,
                                                10));

                JLabel iconLabel = new JLabel(icon);

                iconLabel.setFont(
                                new Font(
                                                "Segoe UI Emoji",
                                                Font.PLAIN,
                                                18));

                iconLabel.setForeground(
                                textColor);

                JLabel titleLabel = new JLabel(title);

                titleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                14));

                titleLabel.setForeground(
                                textColor);

                panel.add(
                                iconLabel,
                                BorderLayout.WEST);

                panel.add(
                                titleLabel,
                                BorderLayout.CENTER);

                panel.setCursor(
                                Cursor.getPredefinedCursor(
                                                Cursor.HAND_CURSOR));

                return panel;
        }

        // =========================================================
        // LOGOUT
        // =========================================================

        private void performLogout() {

                SessionManager.logout();

                java.awt.Window window = SwingUtilities.getWindowAncestor(this);

                if (window != null) {

                        window.dispose();
                }

                SwingUtilities.invokeLater(
                                () -> {

                                        LoginPage loginPage = new LoginPage();

                                        loginPage.setLocationRelativeTo(null);

                                        loginPage.setVisible(true);
                                });
        }

        // =========================================================
        // LISTENER
        // =========================================================

        public void setSidebarListener(
                        SidebarListener listener) {

                this.sidebarListener = listener;
        }

        public JPanel getActiveMenu() {

                return activeMenu;
        }

        // =========================================================
        // PAGE ENUM
        // =========================================================

        public enum SidebarPage {

                DASHBOARD,

                BOOK_RIDE,

                MY_RIDES,

                RIDE_HISTORY,

                PAYMENTS,

                MESSAGES,

                NOTIFICATIONS,

                FAVORITES,

                SAFETY,

                SETTINGS,

                HELP
        }

        // =========================================================
        // LISTENER
        // =========================================================

        public interface SidebarListener {

                void onPageSelected(
                                SidebarPage page);
        }
}