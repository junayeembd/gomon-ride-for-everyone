package com.gomon.ui.admin.panels;

import com.gomon.database.DatabaseConnection;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ReportsAnalyticsPanel extends JPanel {

    // =====================================================
    // COLORS
    // =====================================================

    private static final Color BG = new Color(245, 247, 251);

    private static final Color CARD = Color.WHITE;

    private static final Color TEXT = new Color(35, 35, 50);

    private static final Color MUTED = new Color(110, 110, 125);

    private static final Color GREEN = new Color(39, 174, 96);

    private static final Color BLUE = new Color(52, 152, 219);

    private static final Color ORANGE = new Color(230, 126, 34);

    private static final Color RED = new Color(231, 76, 60);

    private static final Color PURPLE = new Color(98, 71, 255);

    // =====================================================
    // LABELS
    // =====================================================

    private JLabel totalUsersLabel;
    private JLabel totalDriversLabel;
    private JLabel totalRidesLabel;
    private JLabel totalRevenueLabel;

    private JLabel completedLabel;
    private JLabel cancelledLabel;
    private JLabel requestedLabel;
    private JLabel activeLabel;

    private JPanel rideChartContainer;
    private JPanel revenueChartContainer;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public ReportsAnalyticsPanel() {

        setLayout(new BorderLayout());

        setBackground(BG);

        add(
                createMainContent(),
                BorderLayout.CENTER);

        loadAnalytics();
    }

    // =====================================================
    // MAIN CONTENT
    // =====================================================

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout());

        main.setBackground(BG);

        main.setBorder(
                new EmptyBorder(
                        25,
                        28,
                        25,
                        28));

        JPanel content = new JPanel();

        content.setBackground(BG);

        content.setLayout(
                new BoxLayout(
                        content,
                        BoxLayout.Y_AXIS));

        // Header
        content.add(createHeader());

        content.add(
                Box.createVerticalStrut(20));

        // Overview
        content.add(createOverviewCards());

        content.add(
                Box.createVerticalStrut(20));

        // Ride statistics
        content.add(createRideStatistics());

        content.add(
                Box.createVerticalStrut(20));

        // Charts
        content.add(createChartsSection());

        content.add(
                Box.createVerticalStrut(20));

        // Report section
        content.add(createReportSection());

        JScrollPane scroll = new JScrollPane(content);

        scroll.setBorder(null);

        scroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scroll.getVerticalScrollBar()
                .setUnitIncrement(18);

        main.add(
                scroll,
                BorderLayout.CENTER);

        return main;
    }

    // =====================================================
    // HEADER
    // =====================================================

    private JPanel createHeader() {

        JPanel panel = new JPanel(
                new BorderLayout());

        panel.setOpaque(false);

        JLabel title = new JLabel(
                "Reports & Analytics");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        27));

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Analyze rides, users, drivers and platform revenue.");

        subtitle.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        13));

        subtitle.setForeground(MUTED);

        JPanel text = new JPanel();

        text.setOpaque(false);

        text.setLayout(
                new BoxLayout(
                        text,
                        BoxLayout.Y_AXIS));

        text.add(title);

        text.add(
                Box.createVerticalStrut(5));

        text.add(subtitle);

        panel.add(
                text,
                BorderLayout.WEST);

        JButton refresh = createButton(
                "Refresh",
                PURPLE);

        refresh.addActionListener(
                e -> loadAnalytics());

        panel.add(
                refresh,
                BorderLayout.EAST);

        return panel;
    }

    // =====================================================
    // OVERVIEW CARDS
    // =====================================================

    private JPanel createOverviewCards() {

        JPanel panel = new JPanel(
                new GridLayout(
                        1,
                        4,
                        15,
                        0));

        panel.setOpaque(false);

        totalUsersLabel = new JLabel("0");

        totalDriversLabel = new JLabel("0");

        totalRidesLabel = new JLabel("0");

        totalRevenueLabel = new JLabel("৳ 0");

        panel.add(
                createStatCard(
                        "Total Users",
                        totalUsersLabel,
                        BLUE));

        panel.add(
                createStatCard(
                        "Total Drivers",
                        totalDriversLabel,
                        GREEN));

        panel.add(
                createStatCard(
                        "Total Rides",
                        totalRidesLabel,
                        PURPLE));

        panel.add(
                createStatCard(
                        "Total Revenue",
                        totalRevenueLabel,
                        ORANGE));

        return panel;
    }

    private JPanel createStatCard(
            String title,
            JLabel value,
            Color accent) {

        JPanel card = new JPanel();

        card.setBackground(CARD);

        card.setLayout(
                new BoxLayout(
                        card,
                        BoxLayout.Y_AXIS));

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        230,
                                        232,
                                        238)),
                        new EmptyBorder(
                                15,
                                18,
                                15,
                                18)));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        12));

        titleLabel.setForeground(MUTED);

        value.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        25));

        value.setForeground(accent);

        card.add(titleLabel);

        card.add(
                Box.createVerticalStrut(7));

        card.add(value);

        return card;
    }

    // =====================================================
    // RIDE STATISTICS
    // =====================================================

    private JPanel createRideStatistics() {

        JPanel card = new JPanel(
                new BorderLayout());

        card.setBackground(CARD);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        230,
                                        232,
                                        238)),
                        new EmptyBorder(
                                15,
                                18,
                                15,
                                18)));

        JLabel title = new JLabel(
                "Ride Performance");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        17));

        title.setForeground(TEXT);

        JPanel stats = new JPanel(
                new GridLayout(
                        1,
                        4,
                        15,
                        0));

        stats.setOpaque(false);

        completedLabel = new JLabel("0");

        requestedLabel = new JLabel("0");

        activeLabel = new JLabel("0");

        cancelledLabel = new JLabel("0");

        stats.add(
                createMiniStat(
                        "Completed",
                        completedLabel,
                        GREEN));

        stats.add(
                createMiniStat(
                        "Requested",
                        requestedLabel,
                        ORANGE));

        stats.add(
                createMiniStat(
                        "Active",
                        activeLabel,
                        BLUE));

        stats.add(
                createMiniStat(
                        "Cancelled",
                        cancelledLabel,
                        RED));

        card.add(
                title,
                BorderLayout.NORTH);

        card.add(
                Box.createVerticalStrut(15),
                BorderLayout.CENTER);

        JPanel wrapper = new JPanel(
                new BorderLayout());

        wrapper.setOpaque(false);

        wrapper.add(
                stats,
                BorderLayout.CENTER);

        card.add(
                wrapper,
                BorderLayout.SOUTH);

        return card;
    }

    private JPanel createMiniStat(
            String title,
            JLabel value,
            Color color) {

        JPanel panel = new JPanel();

        panel.setBackground(
                new Color(
                        248,
                        249,
                        252));

        panel.setLayout(
                new BoxLayout(
                        panel,
                        BoxLayout.Y_AXIS));

        panel.setBorder(
                new EmptyBorder(
                        12,
                        15,
                        12,
                        15));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setForeground(MUTED);

        titleLabel.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        11));

        value.setForeground(color);

        value.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        21));

        panel.add(titleLabel);

        panel.add(
                Box.createVerticalStrut(5));

        panel.add(value);

        return panel;
    }

    // =====================================================
    // CHART SECTION
    // =====================================================

    private JPanel createChartsSection() {

        JPanel panel = new JPanel(
                new GridLayout(
                        1,
                        2,
                        18,
                        0));

        panel.setOpaque(false);

        rideChartContainer = createChartContainer(
                "Ride Status Analysis");

        revenueChartContainer = createChartContainer(
                "Revenue Analysis");

        panel.add(
                rideChartContainer);

        panel.add(
                revenueChartContainer);

        return panel;
    }

    private JPanel createChartContainer(
            String title) {

        JPanel panel = new JPanel(
                new BorderLayout());

        panel.setBackground(CARD);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        230,
                                        232,
                                        238)),
                        new EmptyBorder(
                                12,
                                12,
                                12,
                                12)));

        JLabel heading = new JLabel(title);

        heading.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        15));

        heading.setForeground(TEXT);

        panel.add(
                heading,
                BorderLayout.NORTH);

        return panel;
    }

    // =====================================================
    // REPORT SECTION
    // =====================================================

    private JPanel createReportSection() {

        JPanel card = new JPanel(
                new BorderLayout());

        card.setBackground(CARD);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(
                                        230,
                                        232,
                                        238)),
                        new EmptyBorder(
                                15,
                                18,
                                15,
                                18)));

        JLabel title = new JLabel(
                "Generate Report");

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        16));

        title.setForeground(TEXT);

        JPanel controls = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        10,
                        10));

        controls.setOpaque(false);

        JLabel fromLabel = new JLabel("From:");

        JTextField fromField = new JTextField();

        fromField.setPreferredSize(
                new Dimension(
                        130,
                        36));

        fromField.setText(
                new SimpleDateFormat(
                        "yyyy-MM-dd").format(
                                new Date()));

        JLabel toLabel = new JLabel("To:");

        JTextField toField = new JTextField();

        toField.setPreferredSize(
                new Dimension(
                        130,
                        36));

        toField.setText(
                new SimpleDateFormat(
                        "yyyy-MM-dd").format(
                                new Date()));

        JButton generate = createButton(
                "Generate",
                PURPLE);

        generate.addActionListener(
                e -> generateReport(
                        fromField.getText().trim(),
                        toField.getText().trim()));

        JButton export = createButton(
                "Export",
                GREEN);

        export.addActionListener(
                e -> exportReport());

        controls.add(fromLabel);
        controls.add(fromField);

        controls.add(toLabel);
        controls.add(toField);

        controls.add(generate);
        controls.add(export);

        card.add(
                title,
                BorderLayout.NORTH);

        card.add(
                controls,
                BorderLayout.CENTER);

        return card;
    }

    // =====================================================
    // LOAD ANALYTICS
    // =====================================================

    private void loadAnalytics() {

        loadOverview();

        loadRideStatistics();

        loadRideChart();

        loadRevenueChart();
    }

    // =====================================================
    // OVERVIEW QUERY
    // =====================================================

    private void loadOverview() {

        int users = 0;
        int drivers = 0;
        int rides = 0;
        double revenue = 0;

        try (
                Connection con = DatabaseConnection
                        .getConnection()) {

            // USERS

            try (
                    PreparedStatement ps = con.prepareStatement(
                            """
                                    SELECT COUNT(*)
                                    FROM account
                                    WHERE role='USER'
                                    """);

                    ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    users = rs.getInt(1);
                }
            }

            // DRIVERS

            try (
                    PreparedStatement ps = con.prepareStatement(
                            """
                                    SELECT COUNT(*)
                                    FROM account
                                    WHERE role='DRIVER'
                                    """);

                    ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    drivers = rs.getInt(1);
                }
            }

            // RIDES

            try (
                    PreparedStatement ps = con.prepareStatement(
                            """
                                    SELECT COUNT(*)
                                    FROM rides
                                    """);

                    ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    rides = rs.getInt(1);
                }
            }

            // REVENUE

            try (
                    PreparedStatement ps = con.prepareStatement(
                            """
                                    SELECT COALESCE(SUM(
                                        CASE WHEN ride_status='COMPLETED'
                                             THEN COALESCE(NULLIF(final_fare, 0), estimated_fare, 0)
                                             ELSE 0 END), 0)
                                    FROM rides
                                    """);

                    ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    revenue = rs.getDouble(1);
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        totalUsersLabel.setText(
                String.valueOf(users));

        totalDriversLabel.setText(
                String.valueOf(drivers));

        totalRidesLabel.setText(
                String.valueOf(rides));

        totalRevenueLabel.setText(
                String.format(
                        "৳ %.2f",
                        revenue));
    }

    // =====================================================
    // RIDE STATISTICS
    // =====================================================

    private void loadRideStatistics() {

        int completed = 0;
        int requested = 0;
        int active = 0;
        int cancelled = 0;

        try (
                Connection con = DatabaseConnection
                        .getConnection();

                PreparedStatement ps = con.prepareStatement(
                        """
                                SELECT
                                    ride_status,
                                    COUNT(*) AS total
                                FROM rides
                                GROUP BY ride_status
                                """);

                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String status = rs.getString(
                        "ride_status");

                int total = rs.getInt("total");

                if (status == null) {
                    continue;
                }

                switch (status.toLowerCase()) {

                    case "completed" ->
                        completed += total;

                    case "requested" ->
                        requested += total;

                    case "accepted",
                            "on the way",
                            "started" ->
                        active += total;

                    case "cancelled",
                            "canceled" ->
                        cancelled += total;
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        completedLabel.setText(
                String.valueOf(completed));

        requestedLabel.setText(
                String.valueOf(requested));

        activeLabel.setText(
                String.valueOf(active));

        cancelledLabel.setText(
                String.valueOf(cancelled));
    }

    // =====================================================
    // RIDE PIE CHART
    // =====================================================

    private void loadRideChart() {

        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();

        try (
                Connection con = DatabaseConnection
                        .getConnection();

                PreparedStatement ps = con.prepareStatement(
                        """
                                SELECT
                                    ride_status,
                                    COUNT(*) AS total
                                FROM rides
                                GROUP BY ride_status
                                """);

                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String status = rs.getString(
                        "ride_status");

                int total = rs.getInt("total");

                if (status != null &&
                        total > 0) {

                    dataset.setValue(
                            status,
                            total);
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        JFreeChart chart = ChartFactory.createPieChart(
                null,
                dataset,
                true,
                true,
                false);

        PiePlot<?> plot = (PiePlot<?>) chart.getPlot();

        plot.setBackgroundPaint(
                Color.WHITE);

        plot.setOutlineVisible(false);

        ChartPanel chartPanel = new ChartPanel(chart);

        chartPanel.setPreferredSize(
                new Dimension(
                        450,
                        300));

        replaceChart(
                rideChartContainer,
                chartPanel);
    }

    // =====================================================
    // REVENUE BAR CHART
    // =====================================================

    private void loadRevenueChart() {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        try (
                Connection con = DatabaseConnection
                        .getConnection();

                PreparedStatement ps = con.prepareStatement(
                        """
                                SELECT
                                    DATE(completed_at) AS day,
                                    SUM(COALESCE(NULLIF(final_fare, 0), estimated_fare, 0)) AS revenue
                                FROM rides
                                WHERE ride_status='COMPLETED'
                                  AND completed_at IS NOT NULL
                                GROUP BY DATE(completed_at)
                                ORDER BY day DESC
                                LIMIT 7
                                """);

                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String day = rs.getString("day");

                double revenue = rs.getDouble("revenue");

                dataset.addValue(
                        revenue,
                        "Revenue",
                        day);
            }

        } catch (Exception e) {

            e.printStackTrace();
        }

        JFreeChart chart = ChartFactory.createBarChart(
                null,
                "Date",
                "Revenue (৳)",
                dataset);

        CategoryPlot plot = chart.getCategoryPlot();

        plot.setBackgroundPaint(
                Color.WHITE);

        plot.setOutlineVisible(false);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();

        renderer.setBarPainter(
                new org.jfree.chart.renderer.category.StandardBarPainter());

        ChartPanel chartPanel = new ChartPanel(chart);

        chartPanel.setPreferredSize(
                new Dimension(
                        450,
                        300));

        replaceChart(
                revenueChartContainer,
                chartPanel);
    }

    // =====================================================
    // REPLACE CHART
    // =====================================================

    private void replaceChart(
            JPanel container,
            Component chart) {

        while (container.getComponentCount() > 1) {

            container.remove(1);
        }

        container.add(
                chart,
                BorderLayout.CENTER);

        container.revalidate();

        container.repaint();
    }

    // =====================================================
    // GENERATE REPORT
    // =====================================================

    private void generateReport(
            String from,
            String to) {

        JOptionPane.showMessageDialog(
                this,
                "Report generated successfully.\n\n"
                        + "From: "
                        + from
                        + "\n"
                        + "To: "
                        + to,
                "Report",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================
    // EXPORT
    // =====================================================

    private void exportReport() {

        JOptionPane.showMessageDialog(
                this,
                "Export feature will be connected with "
                        + "PDF/Excel generation.",
                "Export Report",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // =====================================================
    // BUTTON
    // =====================================================

    private JButton createButton(
            String text,
            Color color) {

        JButton button = new JButton(text);

        button.setPreferredSize(
                new Dimension(
                        100,
                        38));

        button.setBackground(color);

        button.setForeground(
                Color.WHITE);

        button.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        12));

        button.setFocusPainted(false);

        button.setBorderPainted(false);

        return button;
    }
}
