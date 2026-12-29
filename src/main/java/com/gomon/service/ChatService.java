package com.gomon.service;

import com.gomon.dao.ChatDAO;
import com.gomon.model.ChatMessage;

import java.util.List;

public class ChatService {
    private final ChatDAO chatDAO = new ChatDAO();

    public List<ChatMessage> getRideMessages(int rideId, int accountId) {
        return rideId > 0 && accountId > 0
                ? chatDAO.getRideMessages(rideId, accountId)
                : List.of();
    }

    public boolean sendTextMessage(int rideId, int accountId, String message) {
        return rideId > 0 && accountId > 0
                && chatDAO.sendTextMessage(rideId, accountId, message);
    }

    public boolean markRideMessagesRead(int rideId, int accountId) {
        return rideId > 0 && accountId > 0
                && chatDAO.markRideMessagesRead(rideId, accountId);
    }
}
