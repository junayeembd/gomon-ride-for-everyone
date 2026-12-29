package com.gomon.ui.admin.panels;

import com.gomon.dao.VehicleDAO;
import com.gomon.service.AdminAuthorizationService;
import com.gomon.session.SessionManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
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
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Timestamp;
import java.util.List;

/** Admin vehicle management backed by the documented vehicles schema. */
public class VehicleManagementPanel extends JPanel {

    private static final Color BG = new Color(245, 247, 251);
    private static final Color CARD = Color.WHITE;
    private static final Color TEXT = new Color(35, 35, 50);
    private static final Color MUTED = new Color(110, 110, 125);
    private static final Color PURPLE = new Color(98, 71, 255);
    private static final Color RED = new Color(231, 76, 60);

    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[] {"ID", "Driver Account", "Driver", "Vehicle Number", "Type",
                    "Model", "Color", "Status", "Created At"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> typeFilter = new JComboBox<>(new String[] {"All Types"});
    private final JComboBox<String> statusFilter = new JComboBox<>(
            new String[] {"All Statuses", "ACTIVE", "INACTIVE", "SUSPENDED"});
    private final JLabel stateLabel = new JLabel("Loading vehicles...");

    public VehicleManagementPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);
        if (!AdminAuthorizationService.hasPermission(SessionManager.getCurrentUser(), "manage_drivers")) {
            add(new UnsupportedFeaturePanel("Vehicle Management",
                    "Your account does not have permission to manage vehicles."), BorderLayout.CENTER);
            return;
        }
        add(createContent(), BorderLayout.CENTER);
        refreshTypes();
        loadVehicles();
    }

    private JPanel createContent() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setBackground(BG);
        main.setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Vehicle Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 27));
        title.setForeground(TEXT);
        JLabel subtitle = new JLabel("Manage registered vehicles without deleting audit records.");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);
        header.add(heading, BorderLayout.WEST);

        JButton add = button("Add Vehicle", PURPLE);
        add.addActionListener(e -> loadDriversAndShowDialog(null));
        header.add(add, BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(createToolbar(), BorderLayout.NORTH);
        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        body.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        stateLabel.setForeground(MUTED);
        footer.add(stateLabel, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton view = button("View Details", new Color(52, 152, 219));
        JButton edit = button("Edit", new Color(39, 174, 96));
        JButton status = button("Change Status", RED);
        view.addActionListener(e -> viewSelected());
        edit.addActionListener(e -> editSelected());
        status.addActionListener(e -> changeStatusSelected());
        actions.add(view);
        actions.add(edit);
        actions.add(status);
        footer.add(actions, BorderLayout.EAST);
        body.add(footer, BorderLayout.SOUTH);
        main.add(body, BorderLayout.CENTER);
        return main;
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new GridLayout(1, 4, 10, 0));
        toolbar.setBackground(CARD);
        toolbar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        searchField.setToolTipText("Search vehicle number or driver");
        toolbar.add(searchField);
        toolbar.add(typeFilter);
        toolbar.add(statusFilter);
        JButton clear = button("Clear Filters", new Color(110, 110, 125));
        clear.addActionListener(e -> {
            searchField.setText("");
            typeFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            loadVehicles();
        });
        toolbar.add(clear);
        DocumentListener listener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { loadVehicles(); }
            @Override public void removeUpdate(DocumentEvent e) { loadVehicles(); }
            @Override public void changedUpdate(DocumentEvent e) { loadVehicles(); }
        };
        searchField.getDocument().addDocumentListener(listener);
        typeFilter.addActionListener(e -> loadVehicles());
        statusFilter.addActionListener(e -> loadVehicles());
        return toolbar;
    }

    private JButton button(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        return button;
    }

    private void refreshTypes() {
        new SwingWorker<List<String>, Void>() {
            @Override protected List<String> doInBackground() throws Exception {
                return vehicleDAO.findVehicleTypes();
            }
            @Override protected void done() {
                try {
                    List<String> types = get();
                    typeFilter.removeAllItems();
                    typeFilter.addItem("All Types");
                    for (String type : types) typeFilter.addItem(type);
                } catch (Exception e) {
                    stateLabel.setText("Vehicle types could not be loaded.");
                }
            }
        }.execute();
    }

    private void loadVehicles() {
        String search = searchField.getText();
        String type = String.valueOf(typeFilter.getSelectedItem());
        String status = String.valueOf(statusFilter.getSelectedItem());
        new SwingWorker<List<VehicleDAO.VehicleRecord>, Void>() {
            @Override protected List<VehicleDAO.VehicleRecord> doInBackground() throws Exception {
                return vehicleDAO.findVehicles(search, type, status);
            }
            @Override protected void done() {
                try {
                    List<VehicleDAO.VehicleRecord> vehicles = get();
                    tableModel.setRowCount(0);
                    for (VehicleDAO.VehicleRecord vehicle : vehicles) {
                        tableModel.addRow(new Object[] {
                                vehicle.id(), vehicle.driverAccountId(), driverLabel(vehicle),
                                vehicle.vehicleNumber(), vehicle.vehicleType(), vehicle.vehicleModel(),
                                vehicle.vehicleColor(), vehicle.status(), format(vehicle.createdAt())
                        });
                    }
                    stateLabel.setText(vehicles.size() + " vehicle record(s) loaded.");
                } catch (Exception e) {
                    stateLabel.setText("Unable to load vehicle records.");
                    showError("Vehicle records could not be loaded.", e);
                }
            }
        }.execute();
    }

    private String driverLabel(VehicleDAO.VehicleRecord vehicle) {
        String name = vehicle.driverName() == null ? "" : vehicle.driverName().trim();
        String username = vehicle.driverUsername() == null ? "" : vehicle.driverUsername().trim();
        return name.isEmpty() ? username : name + (username.isEmpty() ? "" : " (" + username + ")");
    }

    private Integer selectedVehicleId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select a vehicle first.", null);
            return null;
        }
        return (Integer) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void viewSelected() {
        Integer id = selectedVehicleId();
        if (id == null) return;
        runVehicleLookup(id, vehicle -> JOptionPane.showMessageDialog(this,
                vehicleDetails(vehicle), "Vehicle Details", JOptionPane.INFORMATION_MESSAGE));
    }

    private void editSelected() {
        Integer id = selectedVehicleId();
        if (id == null) return;
        new SwingWorker<DialogData, Void>() {
            @Override protected DialogData doInBackground() throws Exception {
                return new DialogData(vehicleDAO.findById(id), vehicleDAO.findActiveDrivers());
            }
            @Override protected void done() {
                try {
                    DialogData data = get();
                    if (data.vehicle() == null) throw new IllegalStateException("Vehicle not found.");
                    showVehicleDialog(data.vehicle(), data.drivers());
                } catch (Exception e) {
                    showError("Vehicle details could not be loaded.", e);
                }
            }
        }.execute();
    }

    private void loadDriversAndShowDialog(VehicleDAO.VehicleRecord current) {
        new SwingWorker<List<VehicleDAO.DriverOption>, Void>() {
            @Override protected List<VehicleDAO.DriverOption> doInBackground() throws Exception {
                return vehicleDAO.findActiveDrivers();
            }
            @Override protected void done() {
                try {
                    showVehicleDialog(current, get());
                } catch (Exception e) {
                    showError("Active drivers could not be loaded.", e);
                }
            }
        }.execute();
    }

    private void showVehicleDialog(VehicleDAO.VehicleRecord current,
            List<VehicleDAO.DriverOption> drivers) {
        if (drivers.isEmpty()) {
            showError("No active driver with driver_info is available.", null);
            return;
        }
        JDialog dialog = new JDialog(
                javax.swing.SwingUtilities.getWindowAncestor(this),
                current == null ? "Add Vehicle" : "Edit Vehicle",
                Dialog.ModalityType.APPLICATION_MODAL);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        JComboBox<VehicleDAO.DriverOption> driver = new JComboBox<>(drivers.toArray(VehicleDAO.DriverOption[]::new));
        JTextField type = new JTextField(value(current == null ? null : current.vehicleType()));
        JTextField number = new JTextField(value(current == null ? null : current.vehicleNumber()));
        JTextField model = new JTextField(value(current == null ? null : current.vehicleModel()));
        JTextField color = new JTextField(value(current == null ? null : current.vehicleColor()));
        JComboBox<String> status = new JComboBox<>(new String[] {"ACTIVE", "INACTIVE", "SUSPENDED"});
        boolean currentDriverAvailable = current == null;
        if (current != null) {
            status.setSelectedItem(current.status());
            for (int i = 0; i < driver.getItemCount(); i++) {
                if (driver.getItemAt(i).id() == current.driverAccountId()) {
                    driver.setSelectedIndex(i);
                    currentDriverAvailable = true;
                    break;
                }
            }
            if (!currentDriverAvailable) {
                showError("This vehicle cannot be edited because its assigned driver is not ACTIVE.", null);
                return;
            }
        }
        form.add(new JLabel("Driver")); form.add(driver);
        form.add(new JLabel("Vehicle Type")); form.add(type);
        form.add(new JLabel("Vehicle Number")); form.add(number);
        form.add(new JLabel("Vehicle Model")); form.add(model);
        form.add(new JLabel("Vehicle Color")); form.add(color);
        form.add(new JLabel("Status")); form.add(status);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancel = new JButton("Cancel");
        JButton save = button("Save", PURPLE);
        cancel.addActionListener(e -> dialog.dispose());
        save.addActionListener(e -> {
            VehicleDAO.DriverOption selected = (VehicleDAO.DriverOption) driver.getSelectedItem();
            VehicleDAO.VehicleInput input = new VehicleDAO.VehicleInput(
                    current == null ? null : current.id(), selected.id(), type.getText(), number.getText(),
                    model.getText(), color.getText(), String.valueOf(status.getSelectedItem()));
            saveVehicle(dialog, input);
        });
        buttons.add(cancel); buttons.add(save);
        JPanel root = new JPanel(new BorderLayout());
        root.add(form, BorderLayout.CENTER); root.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(460, 300));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void saveVehicle(JDialog dialog, VehicleDAO.VehicleInput input) {
        new SwingWorker<Integer, Void>() {
            @Override protected Integer doInBackground() throws Exception { return vehicleDAO.save(input); }
            @Override protected void done() {
                try {
                    get();
                    dialog.dispose();
                    loadVehicles();
                    refreshTypes();
                } catch (Exception e) {
                    showError("Vehicle could not be saved.", e);
                }
            }
        }.execute();
    }

    private void changeStatusSelected() {
        Integer id = selectedVehicleId();
        if (id == null) return;
        String status = String.valueOf(JOptionPane.showInputDialog(
                this, "Select the new status:", "Vehicle Status",
                JOptionPane.QUESTION_MESSAGE, null,
                new String[] {"ACTIVE", "INACTIVE", "SUSPENDED"}, "ACTIVE"));
        if (status == null) return;
        new SwingWorker<Integer, Void>() {
            @Override protected Integer doInBackground() throws Exception { return vehicleDAO.updateStatus(id, status); }
            @Override protected void done() {
                try { get(); loadVehicles(); }
                catch (Exception e) { showError("Vehicle status could not be updated.", e); }
            }
        }.execute();
    }

    private void runVehicleLookup(int id, java.util.function.Consumer<VehicleDAO.VehicleRecord> consumer) {
        new SwingWorker<VehicleDAO.VehicleRecord, Void>() {
            @Override protected VehicleDAO.VehicleRecord doInBackground() throws Exception { return vehicleDAO.findById(id); }
            @Override protected void done() {
                try {
                    VehicleDAO.VehicleRecord vehicle = get();
                    if (vehicle == null) throw new IllegalStateException("Vehicle not found.");
                    consumer.accept(vehicle);
                } catch (Exception e) { showError("Vehicle details could not be loaded.", e); }
            }
        }.execute();
    }

    private String vehicleDetails(VehicleDAO.VehicleRecord vehicle) {
        return "ID: " + vehicle.id()
                + "\nDriver: " + driverLabel(vehicle)
                + "\nVehicle number: " + vehicle.vehicleNumber()
                + "\nType: " + vehicle.vehicleType()
                + "\nModel: " + vehicle.vehicleModel()
                + "\nColor: " + vehicle.vehicleColor()
                + "\nStatus: " + vehicle.status()
                + "\nCreated: " + format(vehicle.createdAt());
    }

    private String value(String value) { return value == null ? "" : value; }

    private String format(Timestamp timestamp) { return timestamp == null ? "—" : timestamp.toString(); }

    private void showError(String message, Exception exception) {
        String detail = exception == null || exception.getMessage() == null
                ? "" : "\n\n" + exception.getMessage();
        JOptionPane.showMessageDialog(this, message + detail, "Vehicle Management Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private record DialogData(VehicleDAO.VehicleRecord vehicle, List<VehicleDAO.DriverOption> drivers) {
    }
}
