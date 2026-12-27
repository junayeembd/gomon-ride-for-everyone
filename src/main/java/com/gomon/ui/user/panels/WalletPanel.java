package com.gomon.ui.user.panels;

import java.awt.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.gomon.ui.components.RoundedButton;
import com.gomon.ui.components.ShadowCard;

public class WalletPanel extends ShadowCard {

    private RoundedButton addMoneyButton;

    public WalletPanel() {

        // Fixed dashboard height; width remains responsive.
        setPreferredSize(new Dimension(360, 165));
        setMinimumSize(new Dimension(280, 165));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 165));

        setLayout(new BorderLayout());
        setCardColor(Color.WHITE);

        JPanel root = new JPanel(new BorderLayout(15, 0));
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(15, 16, 15, 16));

        // =====================================
        // Left Side
        // =====================================

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("GOMON Wallet");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(new Color(55, 55, 55));

        JLabel balance = new JLabel("৳ 1,250");
        balance.setFont(new Font("Segoe UI", Font.BOLD, 26));
        balance.setForeground(new Color(35, 35, 35));

        JLabel available = new JLabel("Available Balance");
        available.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        available.setForeground(new Color(120, 120, 120));

        addMoneyButton = new RoundedButton("+ Add Money");
        addMoneyButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        addMoneyButton.setPreferredSize(new Dimension(150, 40));
        addMoneyButton.setMinimumSize(new Dimension(140, 40));
        addMoneyButton.setMaximumSize(new Dimension(160, 40));

        left.add(title);
        left.add(Box.createVerticalStrut(6));
        left.add(balance);
        left.add(Box.createVerticalStrut(4));
        left.add(available);
        left.add(Box.createVerticalGlue());
        left.add(addMoneyButton);

        // =====================================
        // Right Side
        // =====================================

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);

        JLabel walletIcon = new JLabel("💳");
        walletIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        walletIcon.setPreferredSize(new Dimension(55, 55));
        walletIcon.setMinimumSize(new Dimension(55, 55));
        walletIcon.setMaximumSize(new Dimension(55, 55));

        right.add(walletIcon);

        root.add(left, BorderLayout.CENTER);
        root.add(right, BorderLayout.EAST);

        add(root, BorderLayout.CENTER);
    }

    public RoundedButton getAddMoneyButton() {
        return addMoneyButton;
    }
}