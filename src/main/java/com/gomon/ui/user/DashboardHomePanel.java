package com.gomon.ui.user;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

import com.gomon.dao.RideDAO;
import com.gomon.model.RideSummary;
import com.gomon.model.User;
import com.gomon.model.UserDashboardStats;
import com.gomon.session.SessionManager;
import com.gomon.ui.user.panels.BookRidePanel;
import com.gomon.ui.user.panels.MapPanel;
import com.gomon.ui.user.panels.QuickActionPanel;
import com.gomon.ui.user.panels.RecentRidePanel;
import com.gomon.ui.user.panels.SafetyPanel;
import com.gomon.ui.user.panels.StatisticsPanel;
import com.gomon.ui.user.panels.WalletPanel;

/**
 * =========================================================
 * GOMON USER DASHBOARD HOME
 * =========================================================
 *
 * Fixed vertical dashboard layout.
 *
 * Structure:
 *
 * ---------------------------------------------------------
 * Welcome
 * ---------------------------------------------------------
 * Statistics | Wallet
 * ---------------------------------------------------------
 * Book Ride | Live Map | Quick Actions
 * | | Recent Rides
 * ---------------------------------------------------------
 * Safety First
 * ---------------------------------------------------------
 *
 * Width = Responsive
 * Height = Fixed / Controlled
 *
 * Existing database and panel logic is preserved.
 * =========================================================
 */
public class DashboardHomePanel extends JPanel {

        // =========================================================
        // COLORS
        // =========================================================

        private static final Color BACKGROUND_COLOR = new Color(245, 247, 252);

        private static final Color TEXT_COLOR = new Color(35, 35, 35);

        private static final Color SECONDARY_TEXT_COLOR = new Color(120, 120, 120);

        private static final Color ONLINE_COLOR = new Color(34, 197, 94);

        // =========================================================
        // FIXED HEIGHTS
        // =========================================================

        private static final int WELCOME_HEIGHT = 72;

        private static final int STATISTICS_HEIGHT = 165;

        private static final int CENTER_HEIGHT = 560;

        private static final int SAFETY_HEIGHT = 240;

        private static final int QUICK_ACTION_HEIGHT = 235;

        private static final int RECENT_RIDE_HEIGHT = 300;

        private static final int SECTION_GAP = 15;

        // =========================================================
        // PANELS
        // =========================================================

        private StatisticsPanel statisticsPanel;

        private WalletPanel walletPanel;

        private BookRidePanel bookRidePanel;

        private MapPanel mapPanel;

        private QuickActionPanel quickActionPanel;

        private RecentRidePanel recentRidePanel;

        private SafetyPanel safetyPanel;

        // =========================================================
        // HEADER LABELS
        // =========================================================

        private JLabel helloLabel;

        private JLabel dateLabel;

        private JLabel onlineStatusLabel;

        // =========================================================
        // DATABASE
        // =========================================================

        private final RideDAO rideDAO;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public DashboardHomePanel() {

                rideDAO = new RideDAO();

                initializePanel();

                initializeComponents();

                loadLiveData();
        }

        // =========================================================
        // INITIALIZE PANEL
        // =========================================================

        private void initializePanel() {

                setBackground(BACKGROUND_COLOR);

                setOpaque(true);

                setLayout(new BorderLayout());
        }

        // =========================================================
        // INITIALIZE COMPONENTS
        // =========================================================

        private void initializeComponents() {

                // =====================================================
                // MAIN CONTAINER
                // =====================================================

                JPanel container = new JPanel();

                container.setOpaque(false);

                container.setLayout(
                                new BoxLayout(
                                                container,
                                                BoxLayout.Y_AXIS));

                container.setBorder(
                                new EmptyBorder(
                                                18,
                                                25,
                                                25,
                                                25));

                // =====================================================
                // WELCOME
                // =====================================================

                JPanel welcomePanel = createWelcomePanel();

                setFixedHeight(
                                welcomePanel,
                                WELCOME_HEIGHT);

                container.add(welcomePanel);

                container.add(
                                Box.createVerticalStrut(
                                                SECTION_GAP));

                // =====================================================
                // STATISTICS + WALLET
                // =====================================================

                JPanel statisticsRow = createStatisticsRow();

                setFixedHeight(
                                statisticsRow,
                                STATISTICS_HEIGHT);

                container.add(statisticsRow);

                container.add(
                                Box.createVerticalStrut(
                                                SECTION_GAP));

                // =====================================================
                // CENTER SECTION
                // =====================================================

                JPanel centerSection = createCenterSection();

                setFixedHeight(
                                centerSection,
                                CENTER_HEIGHT);

                container.add(centerSection);

                container.add(
                                Box.createVerticalStrut(
                                                SECTION_GAP));

                // =====================================================
                // SAFETY
                // =====================================================

                JPanel safetySection = createSafetySection();

                setFixedHeight(
                                safetySection,
                                SAFETY_HEIGHT);

                container.add(safetySection);

                // =====================================================
                // MAIN CONTAINER
                // =====================================================

                add(
                                container,
                                BorderLayout.CENTER);
        }

        // =========================================================
        // STATISTICS ROW
        // =========================================================

        private JPanel createStatisticsRow() {

                JPanel row = new JPanel(
                                new GridBagLayout());

                row.setOpaque(false);

                GridBagConstraints gbc = new GridBagConstraints();

                gbc.gridy = 0;

                gbc.fill = GridBagConstraints.BOTH;

                gbc.weighty = 1.0;

                // =====================================================
                // STATISTICS
                // =====================================================

                statisticsPanel = new StatisticsPanel();

                setComponentFixedHeight(
                                statisticsPanel,
                                STATISTICS_HEIGHT);

                gbc.gridx = 0;

                gbc.weightx = 0.72;

                gbc.insets = new Insets(
                                0,
                                0,
                                0,
                                15);

                row.add(
                                statisticsPanel,
                                gbc);

                // =====================================================
                // WALLET
                // =====================================================

                walletPanel = new WalletPanel();

                setComponentFixedHeight(
                                walletPanel,
                                STATISTICS_HEIGHT);

                gbc.gridx = 1;

                gbc.weightx = 0.28;

                gbc.insets = new Insets(
                                0,
                                0,
                                0,
                                0);

                row.add(
                                walletPanel,
                                gbc);

                return row;
        }

        // =========================================================
        // CENTER SECTION
        // =========================================================

        private JPanel createCenterSection() {

                JPanel center = new JPanel(
                                new GridBagLayout());

                center.setOpaque(false);

                GridBagConstraints gbc = new GridBagConstraints();

                gbc.gridy = 0;

                gbc.fill = GridBagConstraints.BOTH;

                gbc.weighty = 1.0;

                // =====================================================
                // BOOK RIDE
                // =====================================================

                bookRidePanel = new BookRidePanel();

                setComponentFixedHeight(
                                bookRidePanel,
                                CENTER_HEIGHT);

                gbc.gridx = 0;

                gbc.weightx = 0.30;

                gbc.insets = new Insets(
                                0,
                                0,
                                0,
                                15);

                center.add(
                                bookRidePanel,
                                gbc);

                // =====================================================
                // LIVE MAP
                // =====================================================

                mapPanel = new MapPanel();

                setComponentFixedHeight(
                                mapPanel,
                                CENTER_HEIGHT);

                gbc.gridx = 1;

                gbc.weightx = 0.44;

                gbc.insets = new Insets(
                                0,
                                0,
                                0,
                                15);

                center.add(
                                mapPanel,
                                gbc);

                // =====================================================
                // RIGHT COLUMN
                // =====================================================

                JPanel rightColumn = createRightColumn();

                setComponentFixedHeight(
                                rightColumn,
                                CENTER_HEIGHT);

                gbc.gridx = 2;

                gbc.weightx = 0.26;

                gbc.insets = new Insets(
                                0,
                                0,
                                0,
                                0);

                center.add(
                                rightColumn,
                                gbc);

                return center;
        }

        // =========================================================
        // RIGHT COLUMN
        // =========================================================

        private JPanel createRightColumn() {

                JPanel right = new JPanel(
                                new GridBagLayout());

                right.setOpaque(false);

                GridBagConstraints gbc = new GridBagConstraints();

                gbc.gridx = 0;

                gbc.weightx = 1.0;

                gbc.fill = GridBagConstraints.BOTH;

                // =====================================================
                // QUICK ACTIONS
                // =====================================================

                quickActionPanel = new QuickActionPanel();

                setComponentFixedHeight(
                                quickActionPanel,
                                QUICK_ACTION_HEIGHT);

                gbc.gridy = 0;

                gbc.weighty = 0.0;

                gbc.insets = new Insets(
                                0,
                                0,
                                12,
                                0);

                right.add(
                                quickActionPanel,
                                gbc);

                // =====================================================
                // RECENT RIDES
                // =====================================================

                recentRidePanel = new RecentRidePanel();

                setComponentFixedHeight(
                                recentRidePanel,
                                RECENT_RIDE_HEIGHT);

                gbc.gridy = 1;

                gbc.weighty = 0.0;

                gbc.insets = new Insets(
                                0,
                                0,
                                0,
                                0);

                right.add(
                                recentRidePanel,
                                gbc);

                return right;
        }

        // =========================================================
        // SAFETY SECTION
        // =========================================================

        private JPanel createSafetySection() {

                safetyPanel = new SafetyPanel();

                setComponentFixedHeight(
                                safetyPanel,
                                SAFETY_HEIGHT);

                JPanel section = new JPanel(
                                new BorderLayout());

                section.setOpaque(false);

                section.setBorder(
                                new EmptyBorder(
                                                0,
                                                0,
                                                0,
                                                0));

                section.add(
                                safetyPanel,
                                BorderLayout.CENTER);

                return section;
        }

        // =========================================================
        // FIXED HEIGHT FOR MAIN SECTIONS
        // =========================================================

        private void setFixedHeight(
                        JPanel panel,
                        int height) {

                Dimension preferred = new Dimension(
                                0,
                                height);

                Dimension minimum = new Dimension(
                                0,
                                height);

                Dimension maximum = new Dimension(
                                Integer.MAX_VALUE,
                                height);

                panel.setPreferredSize(preferred);

                panel.setMinimumSize(minimum);

                panel.setMaximumSize(maximum);

                panel.setAlignmentX(
                                LEFT_ALIGNMENT);
        }

        // =========================================================
        // FIXED HEIGHT FOR CHILD COMPONENTS
        // =========================================================

        private void setComponentFixedHeight(
                        JPanel panel,
                        int height) {

                Dimension preferred = new Dimension(
                                0,
                                height);

                Dimension minimum = new Dimension(
                                0,
                                height);

                Dimension maximum = new Dimension(
                                Integer.MAX_VALUE,
                                height);

                panel.setPreferredSize(preferred);

                panel.setMinimumSize(minimum);

                panel.setMaximumSize(maximum);
        }

        // =========================================================
        // WELCOME PANEL
        // =========================================================

        private JPanel createWelcomePanel() {

                JPanel panel = new JPanel(
                                new BorderLayout());

                panel.setOpaque(false);

                // =====================================================
                // LEFT
                // =====================================================

                JPanel left = new JPanel();

                left.setOpaque(false);

                left.setLayout(
                                new BoxLayout(
                                                left,
                                                BoxLayout.Y_AXIS));

                // =====================================================
                // HELLO
                // =====================================================

                helloLabel = new JLabel(
                                "Hello, User 👋");

                helloLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                32));

                helloLabel.setForeground(
                                TEXT_COLOR);

                // =====================================================
                // SUBTITLE
                // =====================================================

                JLabel subtitle = new JLabel(
                                "Book rides, manage your wallet and travel safely with GOMON.");

                subtitle.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                15));

                subtitle.setForeground(
                                SECONDARY_TEXT_COLOR);

                // =====================================================
                // LEFT CONTENT
                // =====================================================

                left.add(
                                helloLabel);

                left.add(
                                Box.createVerticalStrut(
                                                5));

                left.add(
                                subtitle);

                // =====================================================
                // RIGHT
                // =====================================================

                JPanel right = new JPanel();

                right.setOpaque(false);

                right.setLayout(
                                new BoxLayout(
                                                right,
                                                BoxLayout.Y_AXIS));

                // =====================================================
                // DATE
                // =====================================================

                dateLabel = new JLabel(
                                LocalDate.now().toString());

                dateLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                15));

                dateLabel.setForeground(
                                new Color(
                                                90,
                                                90,
                                                90));

                // =====================================================
                // ONLINE
                // =====================================================

                onlineStatusLabel = new JLabel(
                                "🟢 Online");

                onlineStatusLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                onlineStatusLabel.setForeground(
                                ONLINE_COLOR);

                // =====================================================
                // RIGHT CONTENT
                // =====================================================

                right.add(
                                dateLabel);

                right.add(
                                Box.createVerticalStrut(
                                                5));

                right.add(
                                onlineStatusLabel);

                // =====================================================
                // ADD
                // =====================================================

                panel.add(
                                left,
                                BorderLayout.WEST);

                panel.add(
                                right,
                                BorderLayout.EAST);

                return panel;
        }

        // =========================================================
        // LOAD LIVE DATA
        // =========================================================

        private void loadLiveData() {

                User user = SessionManager.getCurrentUser();

                // =====================================================
                // NO USER
                // =====================================================

                if (user == null
                                || user.getId() <= 0) {

                        setGuestState();

                        return;
                }

                // =====================================================
                // UPDATE GREETING
                // =====================================================

                updateGreeting(user);

                // =====================================================
                // LOAD DATABASE
                // =====================================================

                new SwingWorker<DashboardData, Void>() {

                        @Override
                        protected DashboardData doInBackground() {

                                // =================================================
                                // STATISTICS
                                // =================================================

                                UserDashboardStats stats = rideDAO.getDashboardStats(
                                                user.getId());

                                // =================================================
                                // RECENT RIDES
                                // =================================================

                                List<RideSummary> rides = rideDAO.getRecentRides(
                                                user.getId(),
                                                3);

                                return new DashboardData(
                                                stats,
                                                rides);
                        }

                        @Override
                        protected void done() {

                                try {

                                        DashboardData data = get();

                                        // =================================================
                                        // UPDATE STATISTICS
                                        // =================================================

                                        if (statisticsPanel != null
                                                        && data.stats() != null) {

                                                statisticsPanel.updateStats(
                                                                data.stats());
                                        }

                                        // =================================================
                                        // UPDATE RECENT RIDES
                                        // =================================================

                                        if (recentRidePanel != null
                                                        && data.rides() != null) {

                                                recentRidePanel.updateRides(
                                                                data.rides());
                                        }

                                } catch (Exception e) {

                                        e.printStackTrace();
                                }
                        }

                }.execute();
        }

        // =========================================================
        // UPDATE GREETING
        // =========================================================

        private void updateGreeting(
                        User user) {

                if (helloLabel == null) {
                        return;
                }

                String name = user.getFullName();

                // =====================================================
                // USERNAME FALLBACK
                // =====================================================

                if (name == null
                                || name.isBlank()) {

                        name = user.getUsername();
                }

                // =====================================================
                // FINAL FALLBACK
                // =====================================================

                if (name == null
                                || name.isBlank()) {

                        name = "User";
                }

                // =====================================================
                // FIRST NAME
                // =====================================================

                String firstName = name.trim();

                int spaceIndex = firstName.indexOf(" ");

                if (spaceIndex > 0) {

                        firstName = firstName.substring(
                                        0,
                                        spaceIndex);
                }

                // =====================================================
                // SET
                // =====================================================

                helloLabel.setText(
                                "Hello, "
                                                + firstName
                                                + " 👋");
        }

        // =========================================================
        // GUEST STATE
        // =========================================================

        private void setGuestState() {

                if (helloLabel != null) {

                        helloLabel.setText(
                                        "Hello, Guest 👋");
                }

                if (onlineStatusLabel != null) {

                        onlineStatusLabel.setText(
                                        "⚪ Offline");

                        onlineStatusLabel.setForeground(
                                        SECONDARY_TEXT_COLOR);
                }
        }

        // =========================================================
        // REFRESH DASHBOARD
        // =========================================================

        public void refreshDashboard() {

                loadLiveData();
        }

        // =========================================================
        // REFRESH USER
        // =========================================================

        public void refreshUser() {

                User user = SessionManager.getCurrentUser();

                if (user == null) {

                        setGuestState();

                        return;
                }

                updateGreeting(user);

                loadLiveData();
        }

        // =========================================================
        // DATA RECORD
        // =========================================================

        private record DashboardData(
                        UserDashboardStats stats,
                        List<RideSummary> rides) {
        }

        // =========================================================
        // GETTERS
        // =========================================================

        public StatisticsPanel getStatisticsPanel() {

                return statisticsPanel;
        }

        public WalletPanel getWalletPanel() {

                return walletPanel;
        }

        public BookRidePanel getBookRidePanel() {

                return bookRidePanel;
        }

        public MapPanel getMapPanel() {

                return mapPanel;
        }

        public QuickActionPanel getQuickActionPanel() {

                return quickActionPanel;
        }

        public RecentRidePanel getRecentRidePanel() {

                return recentRidePanel;
        }

        public SafetyPanel getSafetyPanel() {

                return safetyPanel;
        }

        public JLabel getHelloLabel() {

                return helloLabel;
        }

        public JLabel getDateLabel() {

                return dateLabel;
        }

        public JLabel getOnlineStatusLabel() {

                return onlineStatusLabel;
        }
}