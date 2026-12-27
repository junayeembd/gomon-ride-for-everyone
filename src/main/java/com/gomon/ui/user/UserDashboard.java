package com.gomon.ui.user;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import com.gomon.ui.user.panels.BookRidePanel;
import com.gomon.ui.user.panels.MyRidesPanel;
import com.gomon.ui.user.panels.RideHistoryPanel;

public class UserDashboard extends JFrame {

        // =========================================================
        // COMPONENTS
        // =========================================================

        private SidebarPanel sidebar;
        private HeaderPanel header;
        private DashboardHomePanel dashboard;

        private JScrollPane currentScrollPane;

        private JScrollPane dashboardScrollPane;
        private JPanel mainPanel;
        private BookRidePanel bookRidePanel;
        private MyRidesPanel myRidesPanel;
        private RideHistoryPanel rideHistoryPanel;

        // =========================================================
        // COLORS
        // =========================================================

        private static final Color BACKGROUND_COLOR = new Color(245, 247, 252);

        // =========================================================
        // WINDOW SIZE
        // =========================================================

        private static final int MIN_WIDTH = 1400;
        private static final int MIN_HEIGHT = 850;

        // =========================================================
        // CONSTRUCTOR
        // =========================================================

        public UserDashboard() {

                initialize();
        }

        // =========================================================
        // INITIALIZE
        // =========================================================

        private void initialize() {

                try {

                        // -------------------------------------------------
                        // Basic JFrame configuration
                        // -------------------------------------------------

                        setTitle(
                                        "GOMON - Ride for Everyone");

                        setDefaultCloseOperation(
                                        JFrame.EXIT_ON_CLOSE);

                        setMinimumSize(
                                        new Dimension(
                                                        MIN_WIDTH,
                                                        MIN_HEIGHT));

                        setLayout(
                                        new BorderLayout());

                        // -------------------------------------------------
                        // Main UI
                        // -------------------------------------------------

                        initializeComponents();

                        initializeLayout();

                        // -------------------------------------------------
                        // Window Position
                        // -------------------------------------------------

                        setLocationRelativeTo(null);

                        // -------------------------------------------------
                        // Maximize
                        // -------------------------------------------------

                        setExtendedState(
                                        JFrame.MAXIMIZED_BOTH);

                        // -------------------------------------------------
                        // Refresh UI
                        // -------------------------------------------------

                        revalidate();
                        repaint();

                } catch (Exception e) {

                        handleInitializationError(e);
                }
        }

        // =========================================================
        // INITIALIZE COMPONENTS
        // =========================================================

        private void initializeComponents() {

                // -----------------------------------------------------
                // Sidebar
                // -----------------------------------------------------

                sidebar = new SidebarPanel();

                // -----------------------------------------------------
                // Header
                // -----------------------------------------------------

                header = new HeaderPanel();

                // -----------------------------------------------------
                // Dashboard
                // -----------------------------------------------------

                dashboard = new DashboardHomePanel();

                // -----------------------------------------------------
                // Book Ride
                // -----------------------------------------------------

                bookRidePanel = new BookRidePanel();

                myRidesPanel = new MyRidesPanel();
                rideHistoryPanel = new RideHistoryPanel();

                // -----------------------------------------------------
                // Sidebar Navigation
                // -----------------------------------------------------

                sidebar.setSidebarListener(
                                page -> {

                                        switch (page) {

                                                case DASHBOARD:

                                                        showDashboardPage();

                                                        break;

                                                case BOOK_RIDE:

                                                        showBookRidePage();

                                                        break;
                                                case MY_RIDES:
                                                        showMyRidesPage();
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
        }

        // =========================================================
        // INITIALIZE LAYOUT
        // =========================================================

        private void initializeLayout() {

                // -----------------------------------------------------
                // Sidebar
                // -----------------------------------------------------

                add(
                                sidebar,
                                BorderLayout.WEST);

                // -----------------------------------------------------
                // Main Panel
                // -----------------------------------------------------

                mainPanel = new JPanel(
                                new BorderLayout());

                mainPanel.setBackground(
                                BACKGROUND_COLOR);

                mainPanel.setMinimumSize(
                                new Dimension(
                                                0,
                                                0));

                // -----------------------------------------------------
                // Header
                // -----------------------------------------------------

                mainPanel.add(
                                header,
                                BorderLayout.NORTH);

                // -----------------------------------------------------
                // Dashboard Scroll Pane
                // -----------------------------------------------------

                dashboardScrollPane = createDashboardScrollPane();

                currentScrollPane = dashboardScrollPane;

                mainPanel.add(
                                currentScrollPane,
                                BorderLayout.CENTER);

                // -----------------------------------------------------
                // Add Main Panel
                // -----------------------------------------------------

                add(
                                mainPanel,
                                BorderLayout.CENTER);
        }

        // =========================================================
        // CREATE DASHBOARD SCROLL PANE
        // =========================================================

        private JScrollPane createDashboardScrollPane() {

                return createScrollPane(dashboard);
        }

        // =========================================================
        // COMMON SCROLL PANE
        // =========================================================
        //
        // All dashboard pages use the same scroll configuration.
        // Horizontal scrolling stays disabled, while the page width
        // follows the available content area.
        //
        // =========================================================

        private JScrollPane createScrollPane(JPanel page) {

                JScrollPane scrollPane = new JScrollPane(
                                page,
                                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

                scrollPane.setBorder(null);
                scrollPane.setOpaque(true);
                scrollPane.setBackground(BACKGROUND_COLOR);

                scrollPane.getViewport().setOpaque(true);
                scrollPane.getViewport().setBackground(BACKGROUND_COLOR);

                scrollPane.getVerticalScrollBar().setUnitIncrement(18);
                scrollPane.getHorizontalScrollBar().setUnitIncrement(18);

                // Keep the page width aligned with the visible dashboard area.
                // This prevents the right side of cards from being cut off when
                // the window is resized.
                scrollPane.getViewport().addComponentListener(
                                new java.awt.event.ComponentAdapter() {

                                        @Override
                                        public void componentResized(
                                                        java.awt.event.ComponentEvent e) {

                                                updatePageWidth(scrollPane);
                                        }
                                });

                SwingUtilities.invokeLater(
                                () -> {
                                        updatePageWidth(scrollPane);

                                        if (scrollPane.getVerticalScrollBar() != null) {
                                                scrollPane.getVerticalScrollBar().setValue(0);
                                        }
                                });

                return scrollPane;
        }

        private void updatePageWidth(JScrollPane scrollPane) {

                if (scrollPane == null
                                || scrollPane.getViewport() == null
                                || scrollPane.getViewport().getView() == null) {

                        return;
                }

                java.awt.Component view = scrollPane.getViewport().getView();

                int viewportWidth = scrollPane.getViewport().getWidth();

                if (viewportWidth <= 0) {
                        return;
                }

                Dimension preferred = view.getPreferredSize();

                // The dashboard is designed to be responsive horizontally.
                // Never force it wider than the viewport; this keeps the
                // fixed-height cards aligned and prevents unnecessary
                // horizontal clipping.
                int width = viewportWidth;

                int height = Math.max(
                                preferred.height,
                                view.getMinimumSize().height);

                view.setMinimumSize(
                                new Dimension(
                                                viewportWidth,
                                                height));

                view.setPreferredSize(
                                new Dimension(
                                                width,
                                                height));

                view.setMaximumSize(
                                new Dimension(
                                                Integer.MAX_VALUE,
                                                Integer.MAX_VALUE));

                view.revalidate();
                scrollPane.revalidate();
                scrollPane.repaint();
        }

        // =========================================================
        // SHOW DASHBOARD PAGE
        // =========================================================

        private void showDashboardPage() {

                showPage(createDashboardScrollPane());

                SwingUtilities.invokeLater(
                                () -> {

                                        if (dashboard != null) {

                                                dashboard.revalidate();
                                                dashboard.repaint();
                                        }

                                        if (dashboardScrollPane != null) {

                                                dashboardScrollPane
                                                                .getVerticalScrollBar()
                                                                .setValue(0);
                                        }
                                });
        }

        // =========================================================
        // SHOW BOOK RIDE PAGE
        // =========================================================

        private void showBookRidePage() {

                showPage(
                                createScrollPane(
                                                bookRidePanel));
        }

        // =========================================================
        // SHOW MY RIDES PAGE
        // =========================================================

        private void showMyRidesPage() {

                showPage(
                                createScrollPane(
                                                myRidesPanel));

                SwingUtilities.invokeLater(
                                () -> {

                                        myRidesPanel.refresh();

                                        myRidesPanel.revalidate();
                                        myRidesPanel.repaint();
                                });
        }

        // =========================================================
        // SHOW RIDE HISTORY PAGE
        // =========================================================

        private void showRideHistoryPage() {

                showPage(
                                createScrollPane(
                                                rideHistoryPanel));

                SwingUtilities.invokeLater(
                                () -> {

                                        rideHistoryPanel.refresh();

                                        rideHistoryPanel.revalidate();
                                        rideHistoryPanel.repaint();
                });
        }

        /** Refreshes dashboard statistics after a booking or cancellation. */
        public void refreshDashboardData() {

                if (dashboard != null) {
                        dashboard.refreshDashboard();
                }
        }

        // =========================================================
        // COMMON PAGE SWITCHER
        // =========================================================

        private void showPage(
                        JScrollPane newScrollPane) {

                if (newScrollPane == null) {
                        return;
                }

                if (currentScrollPane != null) {

                        mainPanel.remove(
                                        currentScrollPane);
                }

                currentScrollPane = newScrollPane;

                if (newScrollPane != dashboardScrollPane
                                && newScrollPane.getViewport().getView() == dashboard) {

                        dashboardScrollPane = newScrollPane;
                }

                mainPanel.add(
                                currentScrollPane,
                                BorderLayout.CENTER);

                mainPanel.revalidate();
                mainPanel.repaint();

                SwingUtilities.invokeLater(
                                () -> {

                                        updatePageWidth(
                                                        currentScrollPane);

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

        public SidebarPanel getSidebar() {

                return sidebar;
        }

        public HeaderPanel getHeader() {

                return header;
        }

        public DashboardHomePanel getDashboard() {

                return dashboard;
        }

        public JScrollPane getDashboardScrollPane() {

                return dashboardScrollPane;
        }

        // =========================================================
        // REFRESH DASHBOARD
        // =========================================================

        public void refreshDashboard() {

                if (dashboard == null) {
                        return;
                }

                SwingUtilities.invokeLater(
                                () -> {

                                        dashboard.revalidate();

                                        dashboard.repaint();

                                });

                // -----------------------------------------------------
                // Refresh Header User Information
                // -----------------------------------------------------

                if (header != null) {

                        header.refreshUser();
                }
        }

        // =========================================================
        // REFRESH USER INFORMATION
        // =========================================================

        public void refreshUserInformation() {

                if (header == null) {
                        return;
                }

                SwingUtilities.invokeLater(
                                () -> {

                                        header.refreshUser();

                                });
        }

        // =========================================================
        // SHOW DASHBOARD
        // =========================================================

        public void showDashboard() {

                SwingUtilities.invokeLater(
                                () -> {

                                        setVisible(true);

                                        toFront();

                                        requestFocus();

                                });
        }

        // =========================================================
        // OPEN DASHBOARD
        // =========================================================

        public static void openDashboard() {

                if (SwingUtilities.isEventDispatchThread()) {

                        UserDashboard dashboard = new UserDashboard();

                        dashboard.setVisible(true);

                        return;
                }

                SwingUtilities.invokeLater(
                                () -> {

                                        UserDashboard dashboard = new UserDashboard();

                                        dashboard.setVisible(true);

                                });
        }

        // =========================================================
        // MAIN METHOD
        // =========================================================
        //
        // This is mainly useful for testing.
        // Your normal application should open this page
        // after successful login.
        //
        // =========================================================

        public static void main(
                        String[] args) {

                EventQueue.invokeLater(
                                () -> {

                                        try {

                                                UserDashboard dashboard = new UserDashboard();

                                                dashboard.setVisible(true);

                                        } catch (Exception e) {

                                                e.printStackTrace();

                                                JOptionPane.showMessageDialog(
                                                                null,
                                                                "Unable to start GOMON User Dashboard.\n\n"
                                                                                + e.getMessage(),
                                                                "GOMON - Dashboard Error",
                                                                JOptionPane.ERROR_MESSAGE);
                                        }

                                });
        }

        // =========================================================
        // ERROR HANDLING
        // =========================================================

        private void handleInitializationError(
                        Exception e) {

                e.printStackTrace();

                String message = e.getMessage();

                if (message == null
                                ||
                                message.isBlank()) {

                        message = "An unexpected error occurred while "
                                        + "loading the User Dashboard.";
                }

                JOptionPane.showMessageDialog(
                                this,
                                message,
                                "Dashboard Error",
                                JOptionPane.ERROR_MESSAGE);

                dispose();
        }
}
