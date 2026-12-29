package com.gomon.ui.admin.panels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/** Honest UI state for a feature whose required table is not in the schema. */
public class UnsupportedFeaturePanel extends JPanel {

    public UnsupportedFeaturePanel(String title, String reason) {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 247, 251));
        setBorder(new EmptyBorder(40, 40, 40, 40));

        JLabel label = new JLabel(
                "<html><div style='text-align:center'><h2>" + escape(title)
                        + "</h2><p>" + escape(reason)
                        + "</p></div></html>",
                SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(new Color(80, 80, 95));
        add(label, BorderLayout.CENTER);
    }

    private String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
