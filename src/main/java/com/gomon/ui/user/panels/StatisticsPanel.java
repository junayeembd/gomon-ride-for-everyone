package com.gomon.ui.user.panels;

import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import com.gomon.model.UserDashboardStats;
import com.gomon.ui.user.components.StatCard;

public class StatisticsPanel extends JPanel {

        // =========================================================
        // STAT CARDS
        // =========================================================

        private final StatCard totalRidesCard;

        private final StatCard totalSpentCard;

        private final StatCard rewardCard;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public StatisticsPanel() {

                setOpaque(false);

                // Fixed height to match the dashboard statistics row.
                // Width remains responsive.
                setPreferredSize(
                                new java.awt.Dimension(0, 165));

                setMinimumSize(
                                new java.awt.Dimension(300, 165));

                setMaximumSize(
                                new java.awt.Dimension(
                                                Integer.MAX_VALUE,
                                                165));

                setBorder(
                                new EmptyBorder(
                                                0,
                                                0,
                                                0,
                                                0));

                setLayout(
                                new GridLayout(
                                                1,
                                                3,
                                                12,
                                                0));

                // =====================================================
                // TOTAL RIDES
                // =====================================================

                totalRidesCard = new StatCard(
                                new Color(
                                                95,
                                                70,
                                                255),
                                "🚗",
                                "Total Rides",
                                "0",
                                "No rides yet");

                // =====================================================
                // TOTAL SPENT
                // =====================================================

                totalSpentCard = new StatCard(
                                new Color(
                                                30,
                                                200,
                                                100),
                                "💰",
                                "Total Spent",
                                "৳0.00",
                                "Completed Rides");

                // =====================================================
                // REWARD
                // =====================================================

                rewardCard = new StatCard(
                                new Color(
                                                255,
                                                180,
                                                0),
                                "⭐",
                                "Your Reward",
                                "0",
                                "Reward points");

                // =====================================================
                // ADD CARDS
                // =====================================================

                add(
                                totalRidesCard);

                add(
                                totalSpentCard);

                add(
                                rewardCard);
        }

        // =========================================================
        // UPDATE STATISTICS
        // =========================================================

        public void updateStats(
                        UserDashboardStats stats) {

                // -----------------------------------------------------
                // Safety check
                // -----------------------------------------------------

                if (stats == null) {

                        resetStats();

                        return;
                }

                // =====================================================
                // TOTAL RIDES
                // =====================================================

                int totalRides = Math.max(
                                0,
                                stats.getTotalRides());

                totalRidesCard.setValue(
                                String.valueOf(
                                                totalRides));

                // -----------------------------------------------------
                // Ride footer
                // -----------------------------------------------------

                int completed = Math.max(
                                0,
                                stats.getCompletedRides());

                int cancelled = Math.max(
                                0,
                                stats.getCancelledRides());

                if (totalRides == 0) {

                        totalRidesCard.setFooter(
                                        "No rides yet");

                } else {

                        totalRidesCard.setFooter(
                                        completed
                                                        + " Completed • "
                                                        + cancelled
                                                        + " Cancelled");
                }

                // =====================================================
                // TOTAL SPENT
                // =====================================================

                double totalSpent = Math.max(
                                0,
                                stats.getTotalSpent());

                totalSpentCard.setValue(
                                formatCurrency(
                                                totalSpent));

                totalSpentCard.setFooter(
                                "Completed Rides");

                // =====================================================
                // REWARD
                // =====================================================
                //
                // Reward system is not yet available in the current DB.
                // So we intentionally keep this as 0 instead of showing
                // fake/hard-coded points.
                //
                // Later this can be connected to a reward_points table.
                //
                // =====================================================

                rewardCard.setValue(
                                "0");

                rewardCard.setFooter(
                                "Reward points");
        }

        // =========================================================
        // RESET STATISTICS
        // =========================================================

        public void resetStats() {

                totalRidesCard.setValue(
                                "0");

                totalRidesCard.setFooter(
                                "No rides yet");

                totalSpentCard.setValue(
                                "৳0.00");

                totalSpentCard.setFooter(
                                "Completed Rides");

                rewardCard.setValue(
                                "0");

                rewardCard.setFooter(
                                "Reward points");
        }

        // =========================================================
        // CURRENCY FORMAT
        // =========================================================

        private String formatCurrency(
                        double amount) {

                return String.format(
                                "৳%,.2f",
                                amount);
        }

        // =========================================================
        // GETTERS
        // =========================================================

        public StatCard getTotalRidesCard() {

                return totalRidesCard;
        }

        public StatCard getTotalSpentCard() {

                return totalSpentCard;
        }

        public StatCard getRewardCard() {

                return rewardCard;
        }
}