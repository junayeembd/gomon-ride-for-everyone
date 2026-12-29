package com.gomon.ui.admin.panels;

import com.gomon.dao.PaymentDAO;
import com.gomon.service.AdminAuthorizationService;
import com.gomon.session.SessionManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Read-only payment and earnings management using verified payment records. */
public class PaymentManagementPanel extends JPanel {

    private static final Color BG = new Color(245, 247, 251);
    private static final Color CARD = Color.WHITE;
    private static final Color TEXT = new Color(35, 35, 50);
    private static final Color MUTED = new Color(110, 110, 125);
    private static final Color PURPLE = new Color(98, 71, 255);

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[] {"Payment ID", "Ride ID", "Passenger", "Amount", "Method",
                    "Status", "Transaction ID", "Date"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[] {
            "All Statuses", "PENDING", "PAID", "FAILED", "REFUNDED"});
    private final JComboBox<String> methodFilter = new JComboBox<>(new String[] {
            "All Methods", "CASH", "BKASH", "NAGAD", "CARD"});
    private final JTextField fromField = new JTextField();
    private final JTextField toField = new JTextField();
    private final JLabel paidEarnings = new JLabel("Loading...");
    private final JLabel todayEarnings = new JLabel("Loading...");
    private final JLabel paidCount = new JLabel("Loading...");
    private final JLabel pendingCount = new JLabel("Loading...");
    private final JLabel stateLabel = new JLabel("Loading payments...");

    public PaymentManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);
        if (!AdminAuthorizationService.hasPermission(SessionManager.getCurrentUser(), "manage_finance")) {
            add(new UnsupportedFeaturePanel("Payment Management",
                    "Your account does not have permission to manage payment records."), BorderLayout.CENTER);
            return;
        }
        add(createContent(), BorderLayout.CENTER);
        loadPayments();
    }

    private JPanel createContent() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBackground(BG);
        main.setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Payment & Earnings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Actual payment records; earnings include PAID records only.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);
        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);
        main.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(createStatistics(), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(createToolbar(), BorderLayout.NORTH);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        stateLabel.setForeground(MUTED);
        footer.add(stateLabel, BorderLayout.WEST);
        JButton view = new JButton("View Details");
        view.setBackground(PURPLE);
        view.setForeground(Color.WHITE);
        view.setFocusPainted(false);
        view.addActionListener(e -> viewSelected());
        footer.add(view, BorderLayout.EAST);
        center.add(footer, BorderLayout.SOUTH);
        body.add(center, BorderLayout.CENTER);
        main.add(body, BorderLayout.CENTER);
        return main;
    }

    private JPanel createStatistics() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 14, 0));
        panel.setOpaque(false);
        panel.add(statCard("Paid Earnings", paidEarnings, new Color(39, 174, 96)));
        panel.add(statCard("Today's Paid Earnings", todayEarnings, new Color(52, 152, 219)));
        panel.add(statCard("Paid Payments", paidCount, PURPLE));
        panel.add(statCard("Pending Payments", pendingCount, new Color(230, 126, 34)));
        return panel;
    }

    private JPanel statCard(String title, JLabel value, Color accent) {
        JPanel card = new JPanel();
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 232, 238)),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel label = new JLabel(title);
        label.setForeground(MUTED);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        value.setForeground(accent);
        value.setFont(new Font("Segoe UI", Font.BOLD, 23));
        card.add(label);
        card.add(Box.createVerticalStrut(7));
        card.add(value);
        return card;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new GridLayout(2, 4, 8, 8));
        toolbar.setBackground(CARD);
        toolbar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        searchField.setToolTipText("Search payment, ride, passenger or transaction ID");
        fromField.setToolTipText("From date: yyyy-MM-dd");
        toField.setToolTipText("To date: yyyy-MM-dd");
        toolbar.add(searchField);
        toolbar.add(statusFilter);
        toolbar.add(methodFilter);
        toolbar.add(new JLabel("Dates use yyyy-MM-dd"));
        toolbar.add(fromField);
        toolbar.add(toField);
        JButton apply = new JButton("Apply Filters");
        apply.addActionListener(e -> loadPayments());
        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> {
            searchField.setText("");
            statusFilter.setSelectedIndex(0);
            methodFilter.setSelectedIndex(0);
            fromField.setText("");
            toField.setText("");
            loadPayments();
        });
        toolbar.add(apply);
        toolbar.add(clear);
        DocumentListener listener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { loadPayments(); }
            @Override public void removeUpdate(DocumentEvent e) { loadPayments(); }
            @Override public void changedUpdate(DocumentEvent e) { loadPayments(); }
        };
        searchField.getDocument().addDocumentListener(listener);
        return toolbar;
    }

    private void loadPayments() {
        LocalDate from;
        LocalDate to;
        try {
            from = parseDate(fromField.getText());
            to = parseDate(toField.getText());
            if (from != null && to != null && from.isAfter(to)) {
                throw new DateTimeParseException("From date is after To date.", "", 0);
            }
        } catch (DateTimeParseException e) {
            stateLabel.setText("Invalid date filter.");
            return;
        }
        String search = searchField.getText();
        String status = String.valueOf(statusFilter.getSelectedItem());
        String method = String.valueOf(methodFilter.getSelectedItem());
        new SwingWorker<PaymentDAO.PaymentData, Void>() {
            @Override protected PaymentDAO.PaymentData doInBackground() throws Exception {
                return paymentDAO.findPayments(search, status, method, from, to);
            }
            @Override protected void done() {
                try {
                    PaymentDAO.PaymentData data = get();
                    tableModel.setRowCount(0);
                    for (PaymentDAO.PaymentRecord record : data.records()) {
                        tableModel.addRow(new Object[] {
                                record.id(), record.rideId(), passengerLabel(record),
                                String.format("৳ %.2f", record.amount()), record.paymentMethod(),
                                record.paymentStatus(), safe(record.transactionId()), format(record.date())
                        });
                    }
                    PaymentDAO.PaymentStatistics stats = data.statistics();
                    paidEarnings.setText(String.format("৳ %.2f", stats.paidEarnings()));
                    todayEarnings.setText(String.format("৳ %.2f", stats.todayEarnings()));
                    paidCount.setText(String.valueOf(stats.paidCount()));
                    pendingCount.setText(String.valueOf(stats.pendingCount()));
                    stateLabel.setText(data.records().size() + " payment record(s) loaded.");
                } catch (Exception e) {
                    stateLabel.setText("Unable to load payment records.");
                    showError("Payment records could not be loaded.", e);
                }
            }
        }.execute();
    }

    private void viewSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select a payment first.", null);
            return;
        }
        int modelRow = table.convertRowIndexToModel(row);
        JOptionPane.showMessageDialog(this,
                "Payment ID: " + tableModel.getValueAt(modelRow, 0)
                        + "\nRide ID: " + tableModel.getValueAt(modelRow, 1)
                        + "\nPassenger: " + tableModel.getValueAt(modelRow, 2)
                        + "\nAmount: " + tableModel.getValueAt(modelRow, 3)
                        + "\nMethod: " + tableModel.getValueAt(modelRow, 4)
                        + "\nStatus: " + tableModel.getValueAt(modelRow, 5)
                        + "\nTransaction ID: " + tableModel.getValueAt(modelRow, 6)
                        + "\nDate: " + tableModel.getValueAt(modelRow, 7),
                "Payment Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private LocalDate parseDate(String value) {
        return value == null || value.isBlank() ? null : LocalDate.parse(value.trim());
    }

    private String passengerLabel(PaymentDAO.PaymentRecord record) {
        String name = safe(record.passengerName());
        String username = safe(record.passengerUsername());
        return name.isBlank() ? username : name + (username.isBlank() ? "" : " (" + username + ")");
    }

    private String safe(String value) { return value == null || value.isBlank() ? "—" : value; }

    private String format(Timestamp timestamp) { return timestamp == null ? "—" : timestamp.toString(); }

    private void showError(String message, Exception exception) {
        String detail = exception == null || exception.getMessage() == null
                ? "" : "\n\n" + exception.getMessage();
        JOptionPane.showMessageDialog(this, message + detail, "Payment Management Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
