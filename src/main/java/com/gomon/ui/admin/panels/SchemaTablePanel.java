package com.gomon.ui.admin.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import com.gomon.database.DatabaseConnection;

/** Generic read-only table view that never assumes unknown table columns. */
public class SchemaTablePanel extends JPanel {

    private final String tableName;
    private final DefaultTableModel model = new DefaultTableModel();
    private final JLabel state = new JLabel("Loading...");

    public SchemaTablePanel(String title, String tableName) {
        this.tableName = tableName;
        setLayout(new BorderLayout(0, 12));
        setBackground(new Color(245, 247, 251));
        setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 24));
        heading.setForeground(new Color(35, 35, 50));
        add(heading, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setRowHeight(28);
        add(new JScrollPane(table), BorderLayout.CENTER);

        state.setForeground(new Color(110, 110, 125));
        add(state, BorderLayout.SOUTH);
        loadRows();
    }

    private void loadRows() {
        new SwingWorker<TableData, Void>() {
            @Override
            protected TableData doInBackground() throws Exception {
                String sql = "SELECT * FROM `" + tableName + "`";
                try (Connection con = DatabaseConnection.getConnection();
                        PreparedStatement ps = con.prepareStatement(sql);
                        ResultSet rs = ps.executeQuery()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    List<String> columns = new ArrayList<>();
                    for (int i = 1; i <= meta.getColumnCount(); i++) {
                        columns.add(meta.getColumnLabel(i));
                    }
                    List<Object[]> rows = new ArrayList<>();
                    while (rs.next()) {
                        Object[] row = new Object[columns.size()];
                        for (int i = 0; i < row.length; i++) {
                            row[i] = rs.getObject(i + 1);
                        }
                        rows.add(row);
                    }
                    return new TableData(columns.toArray(String[]::new), rows);
                }
            }

            @Override
            protected void done() {
                try {
                    TableData data = get();
                    model.setDataVector(data.rows.toArray(Object[][]::new), data.columns);
                    state.setText(data.rows.size() + " record(s) loaded from " + tableName + ".");
                } catch (Exception e) {
                    state.setText("Unable to load " + tableName + " records.");
                }
            }
        }.execute();
    }

    private record TableData(String[] columns, List<Object[]> rows) {
    }
}
