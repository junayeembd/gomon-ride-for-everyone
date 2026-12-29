package com.gomon.ui.communication;

import com.gomon.model.AppNotification;
import com.gomon.model.User;
import com.gomon.service.NotificationService;
import com.gomon.session.SessionManager;
import com.gomon.ui.components.NotificationButton;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Database-backed notification center shared by passenger and driver headers. */
public final class NotificationCenterController {
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM, HH:mm");

    private final JComponent anchor;
    private final NotificationButton button;
    private final NotificationService service = new NotificationService();
    private final Timer refreshTimer;

    public NotificationCenterController(JComponent anchor, NotificationButton button) {
        this.anchor = anchor;
        this.button = button;
        this.refreshTimer = new Timer(15000, event -> refreshCount());
        this.refreshTimer.setRepeats(true);
    }

    public void start() {
        refreshCount();
        refreshTimer.start();
    }

    public void stop() {
        refreshTimer.stop();
    }

    public void refreshCount() {
        User user = SessionManager.getCurrentUser();
        if (user == null || user.getId() <= 0) {
            button.setNotificationCount(0);
            return;
        }
        int accountId = user.getId();
        new SwingWorker<Integer, Void>() {
            @Override
            protected Integer doInBackground() {
                return service.getUnreadCount(accountId);
            }

            @Override
            protected void done() {
                try { button.setNotificationCount(get()); }
                catch (Exception ignored) { }
            }
        }.execute();
    }

    public void showPopup() {
        User user = SessionManager.getCurrentUser();
        if (user == null || user.getId() <= 0) return;
        int accountId = user.getId();
        showLoadingPopup();
        new SwingWorker<List<AppNotification>, Void>() {
            @Override
            protected List<AppNotification> doInBackground() {
                return service.getNotifications(accountId, 25);
            }

            @Override
            protected void done() {
                try { showNotificationsPopup(get(), accountId); }
                catch (Exception ignored) { }
            }
        }.execute();
    }

    private void showLoadingPopup() {
        JPopupMenu popup = new JPopupMenu();
        JPanel panel = popupPanel();
        panel.add(new JLabel("Loading notifications..."));
        popup.add(panel);
        popup.show(button, -285, button.getHeight());
    }

    private void showNotificationsPopup(List<AppNotification> notifications, int accountId) {
        if (!button.isShowing()) return;
        JPopupMenu popup = new JPopupMenu();
        popup.setPreferredSize(new Dimension(360, Math.min(420, 110 + Math.max(1, notifications.size()) * 58)));
        JPanel panel = popupPanel();
        JLabel title = new JLabel("Notifications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        panel.add(title);
        panel.add(Box.createVerticalStrut(8));

        JPanel items = new JPanel();
        items.setOpaque(false);
        items.setLayout(new BoxLayout(items, BoxLayout.Y_AXIS));
        if (notifications.isEmpty()) {
            JLabel empty = new JLabel("No notifications yet.");
            empty.setForeground(new Color(120, 120, 120));
            items.add(empty);
        } else {
            for (AppNotification notification : notifications) {
                items.add(createNotificationItem(notification, accountId, popup));
            }
        }
        JScrollPane scroll = new JScrollPane(items);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setPreferredSize(new Dimension(320, Math.min(300, Math.max(48, notifications.size() * 58))));
        panel.add(scroll);
        panel.add(Box.createVerticalStrut(8));
        JButton markAll = new JButton("Mark all as read");
        markAll.setBorderPainted(false);
        markAll.setContentAreaFilled(false);
        markAll.setForeground(new Color(98, 71, 255));
        markAll.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        markAll.addActionListener(event -> {
            markAll.setEnabled(false);
            new SwingWorker<Boolean, Void>() {
                @Override protected Boolean doInBackground() { return service.markAllAsRead(accountId); }
                @Override protected void done() {
                    button.setNotificationCount(0);
                    popup.setVisible(false);
                    refreshCount();
                }
            }.execute();
        });
        panel.add(markAll);
        popup.add(panel);
        popup.show(button, -305, button.getHeight());
    }

    private JPanel createNotificationItem(AppNotification notification, int accountId,
            JPopupMenu popup) {
        JPanel item = new JPanel(new BorderLayout(8, 0));
        item.setOpaque(!notification.isRead());
        item.setBackground(new Color(246, 248, 255));
        item.setBorder(BorderFactory.createEmptyBorder(7, 4, 7, 4));
        JLabel text = new JLabel("<html><b>" + safe(notification.getTitle())
                + "</b><br><span style='color:#777777'>" + safe(notification.getMessage())
                + "</span></html>");
        item.add(text, BorderLayout.CENTER);
        JLabel time = new JLabel(formatTime(notification.getCreatedAt()));
        time.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        time.setForeground(new Color(130, 130, 130));
        item.add(time, BorderLayout.EAST);
        if (!notification.isRead()) {
            item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            item.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent event) {
                    new SwingWorker<Boolean, Void>() {
                        @Override protected Boolean doInBackground() {
                            return service.markAsRead(notification.getId(), accountId);
                        }
                        @Override protected void done() {
                            popup.setVisible(false);
                            refreshCount();
                        }
                    }.execute();
                }
            });
        }
        return item;
    }

    private JPanel popupPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private String formatTime(LocalDateTime time) {
        return time == null ? "" : TIME_FORMAT.format(time);
    }

    private String safe(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
