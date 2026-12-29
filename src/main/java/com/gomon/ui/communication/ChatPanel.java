package com.gomon.ui.communication;

import com.gomon.model.ChatMessage;
import com.gomon.model.RideSummary;
import com.gomon.model.User;
import com.gomon.service.ChatService;
import com.gomon.session.SessionManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

/** Shared ride chat widget. Authorization is enforced again by ChatDAO. */
public class ChatPanel extends JPanel {
    private final ChatService service = new ChatService();
    private final JTextArea transcript = new JTextArea();
    private final JTextField input = new JTextField();
    private final JButton sendButton = new JButton("Send");
    private final JLabel statusLabel = new JLabel("Select an assigned ride to chat.");
    private final Timer pollingTimer;
    private int rideId;
    private boolean loading;

    public ChatPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 238)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        setAlignmentX(LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(760, 260));

        JLabel title = new JLabel("Ride chat");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(title, BorderLayout.WEST);
        statusLabel.setForeground(new Color(120, 120, 120));
        north.add(statusLabel, BorderLayout.EAST);
        add(north, BorderLayout.NORTH);

        transcript.setEditable(false);
        transcript.setLineWrap(true);
        transcript.setWrapStyleWord(true);
        transcript.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        transcript.setBackground(new Color(249, 250, 253));
        JScrollPane scroll = new JScrollPane(transcript);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(235, 238, 244)));
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(8, 0));
        south.setOpaque(false);
        input.setToolTipText("Type a message (maximum 2000 characters)");
        sendButton.addActionListener(event -> send());
        input.addActionListener(event -> send());
        south.add(input, BorderLayout.CENTER);
        south.add(sendButton, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);
        setEnabledState(false);

        pollingTimer = new Timer(5000, event -> refreshMessages());
        pollingTimer.setRepeats(true);
    }

    public void setRide(RideSummary ride) {
        int nextRideId = ride == null ? 0 : ride.getId();
        if (nextRideId == rideId && nextRideId > 0) return;
        rideId = nextRideId;
        transcript.setText("");
        input.setText("");
        boolean enabled = rideId > 0;
        setEnabledState(enabled);
        statusLabel.setText(enabled ? "Loading..." : "Select an assigned ride to chat.");
        if (enabled) {
            refreshMessages();
            pollingTimer.start();
        } else {
            pollingTimer.stop();
        }
    }

    @Override
    public void removeNotify() {
        pollingTimer.stop();
        super.removeNotify();
    }

    private void refreshMessages() {
        if (rideId <= 0 || loading) return;
        User user = SessionManager.getCurrentUser();
        if (user == null || user.getId() <= 0) return;
        int requestedRideId = rideId;
        int accountId = user.getId();
        loading = true;
        new SwingWorker<List<ChatMessage>, Void>() {
            @Override protected List<ChatMessage> doInBackground() {
                List<ChatMessage> messages = service.getRideMessages(requestedRideId, accountId);
                service.markRideMessagesRead(requestedRideId, accountId);
                return messages;
            }
            @Override protected void done() {
                loading = false;
                if (requestedRideId != rideId) return;
                try { render(get()); statusLabel.setText("Connected"); }
                catch (Exception e) { statusLabel.setText("Chat unavailable"); }
            }
        }.execute();
    }

    private void render(List<ChatMessage> messages) {
        StringBuilder text = new StringBuilder();
        for (ChatMessage message : messages) {
            text.append(message.getSenderName() == null ? "Participant" : message.getSenderName())
                    .append(": ").append(message.getMessage()).append('\n');
        }
        transcript.setText(text.toString());
        transcript.setCaretPosition(transcript.getDocument().getLength());
    }

    private void send() {
        if (rideId <= 0 || loading) return;
        String message = input.getText().trim();
        if (message.isEmpty() || message.length() > 2000) {
            statusLabel.setText("Enter a message up to 2000 characters.");
            return;
        }
        User user = SessionManager.getCurrentUser();
        if (user == null || user.getId() <= 0) return;
        int requestedRideId = rideId;
        input.setEnabled(false);
        sendButton.setEnabled(false);
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() {
                return service.sendTextMessage(requestedRideId, user.getId(), message);
            }
            @Override protected void done() {
                input.setEnabled(true);
                sendButton.setEnabled(true);
                try {
                    if (get()) { input.setText(""); statusLabel.setText("Sent"); refreshMessages(); }
                    else statusLabel.setText("Message could not be sent.");
                } catch (Exception e) { statusLabel.setText("Message could not be sent."); }
            }
        }.execute();
    }

    private void setEnabledState(boolean enabled) {
        input.setEnabled(enabled);
        sendButton.setEnabled(enabled);
    }
}
