package com.gomon.ui.user;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.gomon.model.User;
import com.gomon.session.SessionManager;
import com.gomon.ui.auth.LoginPage;
import com.gomon.ui.components.AvatarButton;
import com.gomon.ui.components.NotificationButton;
import com.gomon.ui.components.RoundedSearchField;
import com.gomon.ui.communication.NotificationCenterController;

public class HeaderPanel extends JPanel {

        private NotificationButton notificationButton;

        private NotificationCenterController notificationCenter;

        private JLabel nameLabel;

        private JLabel roleLabel;

        private AvatarButton avatarButton;

        public HeaderPanel() {

                setPreferredSize(
                                new Dimension(
                                                0,
                                                90));

                setMinimumSize(
                                new Dimension(
                                                0,
                                                90));

                setBackground(Color.WHITE);

                setLayout(
                                new BorderLayout(
                                                20,
                                                0));

                setBorder(
                                new EmptyBorder(
                                                12,
                                                28,
                                                12,
                                                28));

                add(
                                createSearchPanel(),
                                BorderLayout.CENTER);

                add(
                                createProfilePanel(),
                                BorderLayout.EAST);

                notificationCenter = new NotificationCenterController(this, notificationButton);
                notificationCenter.start();

                refreshUser();
        }

        // =========================================================
        // SEARCH
        // =========================================================

        private JPanel createSearchPanel() {

                JPanel panel = new JPanel(
                                new BorderLayout());

                panel.setOpaque(false);

                RoundedSearchField search = new RoundedSearchField(
                                "Search destinations, places...");

                search.setPreferredSize(
                                new Dimension(
                                                420,
                                                45));

                panel.add(
                                search,
                                BorderLayout.WEST);

                return panel;
        }

        // =========================================================
        // PROFILE
        // =========================================================

        private JPanel createProfilePanel() {

                JPanel panel = new JPanel(
                                new FlowLayout(
                                                FlowLayout.RIGHT,
                                                14,
                                                0));

                panel.setOpaque(false);

                // =====================================================
                // NOTIFICATION
                // =====================================================

                notificationButton = new NotificationButton();

                notificationButton.setPreferredSize(
                                new Dimension(
                                                48,
                                                48));

                notificationButton.addActionListener(
                                e -> showNotificationPopup());

                // =====================================================
                // AVATAR
                // =====================================================

                avatarButton = new AvatarButton("U");

                avatarButton.setPreferredSize(
                                new Dimension(
                                                48,
                                                48));

                // =====================================================
                // USER INFO
                // =====================================================

                JPanel info = new JPanel();

                info.setOpaque(false);

                info.setLayout(
                                new BoxLayout(
                                                info,
                                                BoxLayout.Y_AXIS));

                nameLabel = new JLabel("User");

                nameLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                17));

                nameLabel.setForeground(
                                new Color(
                                                30,
                                                30,
                                                30));

                roleLabel = new JLabel("GOMON User");

                roleLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                12));

                roleLabel.setForeground(
                                new Color(
                                                255,
                                                170,
                                                0));

                info.add(nameLabel);

                info.add(
                                Box.createVerticalStrut(3));

                info.add(roleLabel);

                // =====================================================
                // PROFILE MENU
                // =====================================================

                JPopupMenu profileMenu = createProfileMenu();

                avatarButton.addActionListener(
                                e -> {

                                        profileMenu.show(
                                                        avatarButton,
                                                        0,
                                                        avatarButton.getHeight());
                                });

                panel.add(notificationButton);

                panel.add(avatarButton);

                panel.add(info);

                return panel;
        }

        // =========================================================
        // NOTIFICATION POPUP
        // =========================================================

        private void showNotificationPopup() {
                notificationCenter.showPopup();
        }

        /* Legacy static popup retained only as commented reference; all
           displayed notifications now come from the database. */
        private void showStaticNotificationPopup() {

                JPopupMenu popup = new JPopupMenu();

                popup.setPreferredSize(
                                new Dimension(
                                                330,
                                                270));

                JPanel panel = new JPanel();

                panel.setBackground(Color.WHITE);

                panel.setBorder(
                                new EmptyBorder(
                                                12,
                                                14,
                                                12,
                                                14));

                panel.setLayout(
                                new BoxLayout(
                                                panel,
                                                BoxLayout.Y_AXIS));

                JLabel title = new JLabel(
                                "Notifications");

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                17));

                title.setForeground(
                                new Color(
                                                30,
                                                30,
                                                30));

                panel.add(title);

                panel.add(
                                Box.createVerticalStrut(10));

                addNotification(
                                panel,
                                "🚗",
                                "Ride Accepted",
                                "Your driver has accepted your ride.");

                addNotification(
                                panel,
                                "💳",
                                "Payment Successful",
                                "Your payment has been completed.");

                addNotification(
                                panel,
                                "💬",
                                "New Message",
                                "You have a new message from your driver.");

                panel.add(
                                Box.createVerticalStrut(8));

                JLabel markRead = new JLabel(
                                "Mark all as read");

                markRead.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                12));

                markRead.setForeground(
                                new Color(
                                                98,
                                                71,
                                                255));

                markRead.setCursor(
                                new java.awt.Cursor(
                                                java.awt.Cursor.HAND_CURSOR));

                markRead.addMouseListener(
                                new java.awt.event.MouseAdapter() {

                                        @Override
                                        public void mouseClicked(
                                                        java.awt.event.MouseEvent e) {

                                                notificationButton
                                                                .setNotificationCount(0);

                                                popup.setVisible(false);
                                        }
                                });

                panel.add(markRead);

                popup.add(panel);

                popup.show(
                                notificationButton,
                                -285,
                                notificationButton.getHeight());
        }

        // =========================================================
        // NOTIFICATION ITEM
        // =========================================================

        private void addNotification(
                        JPanel parent,
                        String icon,
                        String title,
                        String message) {

                JPanel item = new JPanel(
                                new BorderLayout(
                                                10,
                                                0));

                item.setOpaque(false);

                item.setBorder(
                                new EmptyBorder(
                                                6,
                                                0,
                                                6,
                                                0));

                JLabel iconLabel = new JLabel(icon);

                iconLabel.setFont(
                                new Font(
                                                "Segoe UI Emoji",
                                                Font.PLAIN,
                                                18));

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

                JLabel messageLabel = new JLabel(message);

                messageLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                11));

                messageLabel.setForeground(
                                new Color(
                                                120,
                                                120,
                                                120));

                text.add(titleLabel);

                text.add(
                                Box.createVerticalStrut(2));

                text.add(messageLabel);

                item.add(
                                iconLabel,
                                BorderLayout.WEST);

                item.add(
                                text,
                                BorderLayout.CENTER);

                parent.add(item);
        }

        // =========================================================
        // PROFILE MENU
        // =========================================================

        private JPopupMenu createProfileMenu() {

                JPopupMenu profileMenu = new JPopupMenu();

                JMenuItem view = new JMenuItem(
                                "View Profile");

                view.addActionListener(
                                e -> JOptionPane.showMessageDialog(
                                                this,
                                                "Profile page will be connected next.",
                                                "GOMON",
                                                JOptionPane.INFORMATION_MESSAGE));

                JMenuItem update = new JMenuItem(
                                "Update Profile");

                update.addActionListener(
                                e -> JOptionPane.showMessageDialog(
                                                this,
                                                "Update Profile page will be connected next.",
                                                "GOMON",
                                                JOptionPane.INFORMATION_MESSAGE));

                JMenuItem password = new JMenuItem(
                                "Change Password");

                password.addActionListener(
                                e -> JOptionPane.showMessageDialog(
                                                this,
                                                "Change Password page will be connected next.",
                                                "GOMON",
                                                JOptionPane.INFORMATION_MESSAGE));

                JMenuItem settings = new JMenuItem(
                                "Settings");

                settings.addActionListener(
                                e -> JOptionPane.showMessageDialog(
                                                this,
                                                "Settings page will be connected next.",
                                                "GOMON",
                                                JOptionPane.INFORMATION_MESSAGE));

                JMenuItem logout = new JMenuItem(
                                "Logout");

                logout.addActionListener(
                                e -> performLogout());

                profileMenu.add(view);
                profileMenu.add(update);
                profileMenu.add(password);
                profileMenu.add(settings);

                profileMenu.addSeparator();

                profileMenu.add(logout);

                return profileMenu;
        }

        // =========================================================
        // REFRESH USER
        // =========================================================

        public void refreshUser() {

                User user = SessionManager.getCurrentUser();

                if (user == null) {

                        nameLabel.setText("Guest");

                        roleLabel.setText(
                                        "Not Logged In");

                        avatarButton.setText("G");

                        return;
                }

                String name = user.getFullName();

                if (name == null ||
                                name.isBlank()) {

                        name = user.getUsername();
                }

                if (name == null ||
                                name.isBlank()) {

                        name = "User";
                }

                nameLabel.setText(name);

                String role = user.getRole();

                if (role == null ||
                                role.isBlank()) {

                        role = "USER";
                }

                roleLabel.setText(
                                formatRole(role));

                avatarButton.setText(
                                getInitials(name));
        }

        // =========================================================
        // FORMAT ROLE
        // =========================================================

        private String formatRole(
                        String role) {

                if (role == null ||
                                role.isBlank()) {

                        return "GOMON User";
                }

                if (role.equalsIgnoreCase("USER")) {

                        return "GOMON User";
                }

                String formatted = role.trim()
                                .replace("_", " ");

                String[] words = formatted.split("\\s+");

                StringBuilder result = new StringBuilder();

                for (String word : words) {

                        if (word.isBlank()) {
                                continue;
                        }

                        result.append(
                                        Character.toUpperCase(
                                                        word.charAt(0)));

                        if (word.length() > 1) {

                                result.append(
                                                word.substring(1)
                                                                .toLowerCase());
                        }

                        result.append(" ");
                }

                return result.toString().trim();
        }

        // =========================================================
        // INITIALS
        // =========================================================

        private String getInitials(
                        String name) {

                if (name == null ||
                                name.isBlank()) {

                        return "U";
                }

                String[] parts = name.trim()
                                .split("\\s+");

                if (parts.length == 1) {

                        return String.valueOf(
                                        Character.toUpperCase(
                                                        parts[0].charAt(0)));
                }

                return ""
                                + Character.toUpperCase(
                                                parts[0].charAt(0))
                                + Character.toUpperCase(
                                                parts[parts.length - 1]
                                                                .charAt(0));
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
}
