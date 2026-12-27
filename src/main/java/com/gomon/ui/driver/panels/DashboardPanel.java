package com.gomon.ui.driver.panels;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.gomon.dao.DriverDashboardDAO;
import com.gomon.model.User;
import com.gomon.session.SessionManager;
import com.gomon.ui.driver.components.StatisticCard;

public class DashboardPanel extends JPanel {

        // =========================================================
        // DATABASE
        // =========================================================

        private final DriverDashboardDAO dashboardDAO;

        // =========================================================
        // STATISTIC CARDS
        // =========================================================

        private StatisticCard todayRideCard;
        private StatisticCard earningsCard;
        private StatisticCard onlineTimeCard;
        private StatisticCard ratingCard;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public DashboardPanel() {

                dashboardDAO = new DriverDashboardDAO();

                setOpaque(false);

                setLayout(
                                new BoxLayout(
                                                this,
                                                BoxLayout.Y_AXIS));

                setBorder(
                                new EmptyBorder(
                                                10,
                                                10,
                                                25,
                                                10));

                // =====================================================
                // STATISTICS
                // =====================================================

                JPanel statistics = createStatisticsSection();

                statistics.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                add(statistics);

                add(
                                Box.createVerticalStrut(
                                                20));

                // =====================================================
                // MIDDLE
                // =====================================================

                JPanel middle = createMiddleSection();

                middle.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                add(middle);

                add(
                                Box.createVerticalStrut(
                                                20));

                // =====================================================
                // SAFETY
                // =====================================================

                JPanel safety = new SafetyPanel();

                safety.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                add(safety);

                add(
                                Box.createVerticalStrut(
                                                20));

                // =====================================================
                // LOAD DATABASE DATA
                // =====================================================

                loadDashboardData();
        }

        // =========================================================
        // STATISTICS SECTION
        // =========================================================

        private JPanel createStatisticsSection() {

                JPanel panel = new JPanel(
                                new GridLayout(
                                                1,
                                                4,
                                                16,
                                                0));

                panel.setOpaque(false);

                panel.setPreferredSize(
                                new Dimension(
                                                0,
                                                140));

                panel.setMinimumSize(
                                new Dimension(
                                                0,
                                                140));

                panel.setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                140));

                // =====================================================
                // TODAY'S RIDE
                // =====================================================

                todayRideCard = new StatisticCard(
                                "🚖",
                                "Today's Ride",
                                "0",
                                "Completed",
                                new Color(
                                                98,
                                                71,
                                                255));

                panel.add(
                                todayRideCard);

                // =====================================================
                // EARNINGS
                // =====================================================

                earningsCard = new StatisticCard(
                                "💰",
                                "Today's Earnings",
                                "৳0.00",
                                "Today",
                                new Color(
                                                39,
                                                174,
                                                96));

                panel.add(
                                earningsCard);

                // =====================================================
                // ONLINE TIME
                // =====================================================

                /*
                 * Online session table is not present in the current DB.
                 *
                 * So we do NOT show fake data here.
                 */

                onlineTimeCard = new StatisticCard(
                                "🕒",
                                "Online Time",
                                "—",
                                "Current Shift",
                                new Color(
                                                52,
                                                152,
                                                219));

                panel.add(
                                onlineTimeCard);

                // =====================================================
                // RATING
                // =====================================================

                ratingCard = new StatisticCard(
                                "⭐",
                                "Rating",
                                "0.0",
                                "0 Reviews",
                                new Color(
                                                241,
                                                196,
                                                15));

                panel.add(
                                ratingCard);

                return panel;
        }

        // =========================================================
        // LOAD DASHBOARD DATA
        // =========================================================

        private void loadDashboardData() {

                User currentUser = SessionManager.getCurrentUser();

                // -----------------------------------------------------
                // No logged-in user
                // -----------------------------------------------------

                if (currentUser == null) {

                        resetStatistics();

                        return;
                }

                int driverId = currentUser.getId();

                // -----------------------------------------------------
                // Validate driver
                // -----------------------------------------------------

                if (driverId <= 0 ||
                                !dashboardDAO.isDriver(driverId)) {

                        resetStatistics();

                        return;
                }

                // -----------------------------------------------------
                // Database work should not block Swing UI
                // -----------------------------------------------------

                SwingWorker<DashboardData, Void> worker = new SwingWorker<>() {

                        @Override
                        protected DashboardData doInBackground() {

                                int todayRides = dashboardDAO
                                                .getTodayCompletedRides(
                                                                driverId);

                                double earnings = dashboardDAO
                                                .getTodayEarnings(
                                                                driverId);

                                double rating = dashboardDAO
                                                .getDriverRating(
                                                                driverId);

                                int reviews = dashboardDAO
                                                .getReviewCount(
                                                                driverId);

                                int requests = dashboardDAO
                                                .getPendingRideRequests(driverId);

                                return new DashboardData(
                                                todayRides,
                                                earnings,
                                                rating,
                                                reviews,
                                                requests);
                        }

                        @Override
                        protected void done() {

                                try {

                                        DashboardData data = get();

                                        updateStatistics(
                                                        data);

                                } catch (Exception e) {

                                        e.printStackTrace();

                                        resetStatistics();
                                }
                        }
                };

                worker.execute();
        }

        // =========================================================
        // UPDATE STATISTICS
        // =========================================================

        private void updateStatistics(
                        DashboardData data) {

                if (data == null) {
                        return;
                }

                // -----------------------------------------------------
                // Today's rides
                // -----------------------------------------------------

                todayRideCard.setValue(
                                String.valueOf(
                                                Math.max(
                                                                0,
                                                                data.todayRides)));

                todayRideCard.setFooter(
                                "Completed");

                // -----------------------------------------------------
                // Earnings
                // -----------------------------------------------------

                earningsCard.setValue(
                                String.format(
                                                "৳%,.2f",
                                                Math.max(
                                                                0,
                                                                data.earnings)));

                earningsCard.setFooter(
                                "Today");

                // -----------------------------------------------------
                // Online Time
                // -----------------------------------------------------

                onlineTimeCard.setValue(
                                "—");

                onlineTimeCard.setFooter(
                                "Current Shift");

                // -----------------------------------------------------
                // Rating
                // -----------------------------------------------------

                ratingCard.setValue(
                                String.format(
                                                "%.1f",
                                                Math.max(
                                                                0,
                                                                data.rating)));

                ratingCard.setFooter(
                                data.reviews
                                                + " Reviews");
        }

        // =========================================================
        // RESET
        // =========================================================

        private void resetStatistics() {

                if (todayRideCard != null) {

                        todayRideCard.setValue(
                                        "0");

                        todayRideCard.setFooter(
                                        "Completed");
                }

                if (earningsCard != null) {

                        earningsCard.setValue(
                                        "৳0.00");

                        earningsCard.setFooter(
                                        "Today");
                }

                if (onlineTimeCard != null) {

                        onlineTimeCard.setValue(
                                        "—");

                        onlineTimeCard.setFooter(
                                        "Current Shift");
                }

                if (ratingCard != null) {

                        ratingCard.setValue(
                                        "0.0");

                        ratingCard.setFooter(
                                        "0 Reviews");
                }
        }

        // =========================================================
        // REFRESH DATABASE DATA
        // =========================================================

        public void refreshDashboard() {

                loadDashboardData();
        }

        // =========================================================
        // MIDDLE SECTION
        // =========================================================

        private JPanel createMiddleSection() {

                JPanel panel = new JPanel(
                                new BorderLayout(
                                                18,
                                                0));

                panel.setOpaque(false);

                panel.setPreferredSize(
                                new Dimension(
                                                0,
                                                625));

                panel.setMinimumSize(
                                new Dimension(
                                                0,
                                                625));

                // =====================================================
                // MAP
                // =====================================================

                RouteMapPanel map = new RouteMapPanel();

                panel.add(
                                map,
                                BorderLayout.CENTER);

                // =====================================================
                // RIGHT SIDE
                // =====================================================

                JPanel rightPanel = new JPanel();

                rightPanel.setOpaque(false);

                rightPanel.setLayout(
                                new BoxLayout(
                                                rightPanel,
                                                BoxLayout.Y_AXIS));

                rightPanel.setPreferredSize(
                                new Dimension(
                                                410,
                                                0));

                rightPanel.setMinimumSize(
                                new Dimension(
                                                410,
                                                0));

                rightPanel.setMaximumSize(
                                new Dimension(
                                                410,
                                                Integer.MAX_VALUE));

                // =====================================================
                // QUICK ACTIONS
                // =====================================================

                QuickActionsPanel quickActions = new QuickActionsPanel();

                quickActions.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                rightPanel.add(
                                quickActions);

                rightPanel.add(
                                Box.createVerticalStrut(
                                                10));

                // =====================================================
                // RIDE REQUEST
                // =====================================================

                RideRequestPanel request = new RideRequestPanel();

                request.setAlignmentX(
                                Component.LEFT_ALIGNMENT);

                rightPanel.add(
                                request);

                panel.add(
                                rightPanel,
                                BorderLayout.EAST);

                return panel;
        }

        // =========================================================
        // DATA HOLDER
        // =========================================================

        private record DashboardData(
                        int todayRides,
                        double earnings,
                        double rating,
                        int reviews,
                        int pendingRequests) {
        }
}
