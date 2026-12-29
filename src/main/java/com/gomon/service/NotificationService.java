package com.gomon.service;

import com.gomon.dao.NotificationDAO;
import com.gomon.model.AppNotification;

import java.util.List;

public class NotificationService {
    private final NotificationDAO notificationDAO = new NotificationDAO();

    public List<AppNotification> getNotifications(int accountId, int limit) {
        return notificationDAO.getNotifications(accountId, limit);
    }

    public int getUnreadCount(int accountId) {
        return accountId > 0 ? notificationDAO.getUnreadCount(accountId) : 0;
    }

    public boolean markAsRead(int notificationId, int accountId) {
        return notificationId > 0 && accountId > 0
                && notificationDAO.markAsRead(notificationId, accountId);
    }

    public boolean markAllAsRead(int accountId) {
        return accountId > 0 && notificationDAO.markAllAsRead(accountId);
    }
}
