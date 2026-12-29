package com.gomon.model;

import java.time.LocalDateTime;

public final class AppNotification {
    private final int id;
    private final int accountId;
    private final String notificationType;
    private final String title;
    private final String message;
    private final String referenceType;
    private final Integer referenceId;
    private final boolean read;
    private final LocalDateTime createdAt;

    public AppNotification(int id, int accountId, String notificationType,
            String title, String message, String referenceType,
            Integer referenceId, boolean read, LocalDateTime createdAt) {
        this.id = id;
        this.accountId = accountId;
        this.notificationType = notificationType;
        this.title = title;
        this.message = message;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.read = read;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getAccountId() { return accountId; }
    public String getNotificationType() { return notificationType; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getReferenceType() { return referenceType; }
    public Integer getReferenceId() { return referenceId; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
