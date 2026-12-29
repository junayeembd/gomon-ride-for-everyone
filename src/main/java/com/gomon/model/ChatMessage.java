package com.gomon.model;

import java.time.LocalDateTime;

public final class ChatMessage {
    private final int id;
    private final int senderAccountId;
    private final int receiverAccountId;
    private final int rideId;
    private final String message;
    private final String messageType;
    private final boolean read;
    private final LocalDateTime sentAt;
    private final String senderName;

    public ChatMessage(int id, int senderAccountId, int receiverAccountId,
            int rideId, String message, String messageType, boolean read,
            LocalDateTime sentAt, String senderName) {
        this.id = id;
        this.senderAccountId = senderAccountId;
        this.receiverAccountId = receiverAccountId;
        this.rideId = rideId;
        this.message = message;
        this.messageType = messageType;
        this.read = read;
        this.sentAt = sentAt;
        this.senderName = senderName;
    }

    public int getId() { return id; }
    public int getSenderAccountId() { return senderAccountId; }
    public int getReceiverAccountId() { return receiverAccountId; }
    public int getRideId() { return rideId; }
    public String getMessage() { return message; }
    public String getMessageType() { return messageType; }
    public boolean isRead() { return read; }
    public LocalDateTime getSentAt() { return sentAt; }
    public String getSenderName() { return senderName; }
}
