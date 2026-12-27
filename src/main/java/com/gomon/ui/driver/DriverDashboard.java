package com.gomon.ui.driver;

import java.awt.*;
import javax.swing.*;

import com.gomon.ui.driver.panels.ActiveRidePanel;
import com.gomon.ui.driver.panels.RideHistoryPanel;
import com.gomon.ui.driver.panels.RideRequestPanel;

public class DriverDashboard extends JFrame {

    private DriverSidebarPanel sidebar;
    private DriverHeaderPanel header;

    private DriverDashboardHomePanel dashboard;

    private JPanel mainPanel;
    private JScrollPane currentScrollPane;

    // Pages
    private RideRequestPanel rideRequestPanel;
    private RideHistoryPanel rideHistoryPanel;
    private ActiveRidePanel activeRidePanel;

    private static final Color BACKGROUND_COLOR = new Color(245, 247, 252);

    public DriverDashboard() {

        try {

            initialize();

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Driver Dashboard Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================
    // INITIALIZE
    // =========================================================

    private void initialize() {

        setTitle(
                "GOMON - Driver Dashboard");

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE);

        setExtendedState(
                JFrame.MAXIMIZED_BOTH);

        setMinimumSize(
                new Dimension(
                        1400,
                        850));

        setLocationRelativeTo(null);

        setLayout(
                new BorderLayout());

        // =====================================================
        // SIDEBAR
        // =====================================================

        sidebar = new DriverSidebarPanel();

        add(
                sidebar,
                BorderLayout.WEST);

        // =====================================================
        // MAIN PANEL
        // =====================================================

        mainPanel = new JPanel(
                new BorderLayout());

        mainPanel.setBackground(
                BACKGROUND_COLOR);

        // =====================================================
        // HEADER
        // =====================================================

        header = new DriverHeaderPanel();

        mainPanel.add(
                header,
                BorderLayout.NORTH);

        // =====================================================
        // PAGES
        // =====================================================

        dashboard = new DriverDashboardHomePanel();

        rideRequestPanel = new RideRequestPanel();

        rideHistoryPanel = new RideHistoryPanel();

        activeRidePanel = new ActiveRidePanel();

        // =====================================================
        // SIDEBAR NAVIGATION
        // =====================================================

        sidebar.setSidebarListener(
                page -> {

                    switch (page) {

                        case DASHBOARD:

                            showDashboardPage();

                            break;

                        case RIDE_REQUESTS:

                            showRideRequestPage();

                            break;

                        case ACTIVE_RIDE:

                            showActiveRidePage();

                            break;

                        case RIDE_HISTORY:

                            showRideHistoryPage();

                            break;

                        default:

                            JOptionPane.showMessageDialog(
                                    this,
                                    page + " page is coming soon.",
                                    "GOMON",
                                    JOptionPane.INFORMATION_MESSAGE);

                            break;
                    }
                });

        // =====================================================
        // DEFAULT PAGE
        // =====================================================

        showDashboardPage();

        // =====================================================
        // ADD MAIN
        // =====================================================

        add(
                mainPanel,
                BorderLayout.CENTER);

        SwingUtilities.invokeLater(
                () -> {

                    revalidate();
                    repaint();

                });
    }

    // =========================================================
    // DASHBOARD
    // =========================================================

    private void showDashboardPage() {

        if (dashboard != null) {
            dashboard.refreshDashboard();
        }

        showPage(
                createScrollPane(
                        dashboard));

        SwingUtilities.invokeLater(
                () -> {

                    if (dashboard != null) {

                        dashboard.revalidate();
                        dashboard.repaint();
                    }

                    if (currentScrollPane != null) {

                        currentScrollPane
                                .getVerticalScrollBar()
                                .setValue(0);
                    }
                });
    }

    // =========================================================
    // RIDE REQUESTS
    // =========================================================

    private void showRideRequestPage() {

        if (rideRequestPanel == null) {

            rideRequestPanel = new RideRequestPanel();
        }

        rideRequestPanel.refreshRideRequests();

        showPage(
                createScrollPane(
                        rideRequestPanel));
    }

    // =========================================================
    // ACTIVE RIDE / MY TRIP
    // =========================================================

    private void showActiveRidePage() {

        if (activeRidePanel == null) {

            activeRidePanel = new ActiveRidePanel();
        }

        activeRidePanel.refreshActiveRide();

        showPage(
                createScrollPane(
                        activeRidePanel));
    }

    // =========================================================
    // RIDE HISTORY
    // =========================================================

    private void showRideHistoryPage() {

        if (rideHistoryPanel == null) {

            rideHistoryPanel = new RideHistoryPanel();
        }

        rideHistoryPanel.refreshRideHistory();

        showPage(
                createScrollPane(
                        rideHistoryPanel));
    }

    // =========================================================
    // CREATE SCROLL PANE
    // =========================================================

    private JScrollPane createScrollPane(
            JPanel page) {

        JScrollPane scroll = new JScrollPane(
                page,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.setBorder(null);

        scroll.setOpaque(true);

        scroll.setBackground(
                BACKGROUND_COLOR);

        scroll.getViewport()
                .setOpaque(true);

        scroll.getViewport()
                .setBackground(
                        BACKGROUND_COLOR);

        scroll.getVerticalScrollBar()
                .setUnitIncrement(18);

        scroll.getHorizontalScrollBar()
                .setUnitIncrement(18);

        return scroll;
    }

    // =========================================================
    // PAGE SWITCHER
    // =========================================================

    private void showPage(
            JScrollPane newScrollPane) {

        if (newScrollPane == null) {

            return;
        }

        // Remove old page
        if (currentScrollPane != null) {

            mainPanel.remove(
                    currentScrollPane);
        }

        // New page
        currentScrollPane = newScrollPane;

        mainPanel.add(
                currentScrollPane,
                BorderLayout.CENTER);

        mainPanel.revalidate();

        mainPanel.repaint();

        SwingUtilities.invokeLater(
                () -> {

                    currentScrollPane
                            .getVerticalScrollBar()
                            .setValue(0);

                    currentScrollPane.revalidate();

                    currentScrollPane.repaint();
                });
    }

    // =========================================================
    // GETTERS
    // =========================================================

    public DriverSidebarPanel getSidebar() {

        return sidebar;
    }

    public DriverHeaderPanel getHeader() {

        return header;
    }

    public DriverDashboardHomePanel getDashboard() {

        return dashboard;
    }
}
