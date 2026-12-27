package com.gomon.model;

public class UserDashboardStats {

    private final int totalRides;
    private final int completedRides;
    private final int cancelledRides;
    private final double totalSpent;
    private final int unreadNotifications;

    public UserDashboardStats(
            int totalRides,
            int completedRides,
            int cancelledRides,
            double totalSpent,
            int unreadNotifications) {

        this.totalRides = totalRides;
        this.completedRides = completedRides;
        this.cancelledRides = cancelledRides;
        this.totalSpent = totalSpent;
        this.unreadNotifications = unreadNotifications;
    }

    public int getTotalRides() {
        return totalRides;
    }

    public int getCompletedRides() {
        return completedRides;
    }

    public int getCancelledRides() {
        return cancelledRides;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public int getUnreadNotifications() {
        return unreadNotifications;
    }
}