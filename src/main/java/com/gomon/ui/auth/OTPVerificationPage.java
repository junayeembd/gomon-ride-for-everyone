package com.gomon.ui.auth;

import com.gomon.service.AuthenticationService;
import com.gomon.ui.components.GradientPanel;
import com.gomon.ui.components.OTPTextField;
import com.gomon.ui.components.RoundedButton;
import com.gomon.ui.components.ScrollablePanel;
import com.gomon.ui.components.ShadowPanel;
import java.awt.FlowLayout;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class OTPVerificationPage extends JFrame {

        // ============================================================
        // COMPONENTS
        // ============================================================

        private OTPTextField[] otpFields;

        private RoundedButton verifyButton;

        private JButton resendButton;
        private JButton backButton;

        private JLabel timerLabel;

        private final AuthenticationService authenticationService;

        // ============================================================
        // DATA
        // ============================================================

        private final String userEmail;

        /*
         * OTP purpose:
         *
         * Registration
         * Forgot Password
         * Other future OTP purposes
         */
        private final String purpose;

        private Timer timer;

        private int seconds = 120;

        // ============================================================
        // CONSTRUCTOR
        // ============================================================

        /*
         * Backward-compatible constructor.
         *
         * Default purpose = Forgot Password
         */
        public OTPVerificationPage(String email) {

                this(
                                email,
                                AuthenticationService.PURPOSE_PASSWORD_RESET);
        }

        /*
         * Main constructor.
         *
         * This is the constructor used by UserRegisterPage:
         *
         * new OTPVerificationPage(
         * email,
         * AuthenticationService.PURPOSE_REGISTRATION
         * );
         */
        public OTPVerificationPage(
                        String email,
                        String purpose) {

                if (email == null || email.trim().isEmpty()) {

                        throw new IllegalArgumentException(
                                        "Email cannot be empty.");
                }

                if (purpose == null || purpose.trim().isEmpty()) {

                        throw new IllegalArgumentException(
                                        "OTP purpose cannot be empty.");
                }

                this.userEmail = email.trim();
                this.purpose = purpose;
                this.authenticationService = new AuthenticationService();

                initialize();

                startTimer();
        }

        // ============================================================
        // INITIALIZE
        // ============================================================

        private void initialize() {

                setTitle("OTP Verification");

                /*
                 * Load application icon safely.
                 */
                java.net.URL iconURL = getClass().getResource(
                                "/images/logo/logo.png");

                if (iconURL != null) {

                        ImageIcon icon = new ImageIcon(iconURL);

                        setIconImage(icon.getImage());
                }

                setSize(1500, 900);

                setLocationRelativeTo(null);

                setResizable(false);

                setDefaultCloseOperation(
                                JFrame.DISPOSE_ON_CLOSE);

                // ========================================================
                // BACKGROUND
                // ========================================================

                GradientPanel background = new GradientPanel();

                background.setLayout(
                                new BorderLayout());

                // ========================================================
                // SCROLL PANEL
                // ========================================================

                ScrollablePanel scrollPane = new ScrollablePanel();

                background.add(
                                scrollPane,
                                BorderLayout.CENTER);

                setContentPane(background);

                // ========================================================
                // MAIN CARD
                // ========================================================

                createMainCard(
                                scrollPane.getContentPanel());

                setVisible(true);
        }

        // ============================================================
        // MAIN CARD
        // ============================================================

        private void createMainCard(
                        JPanel parent) {

                ShadowPanel card = new ShadowPanel();

                card.setLayout(
                                new javax.swing.BoxLayout(
                                                card,
                                                javax.swing.BoxLayout.Y_AXIS));

                card.setBackground(
                                Color.WHITE);

                card.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                card.setBorder(
                                BorderFactory.createEmptyBorder(
                                                30,
                                                35,
                                                30,
                                                35));

                parent.add(card);

                parent.add(
                                javax.swing.Box.createVerticalStrut(
                                                25));

                // ========================================================
                // LOGO
                // ========================================================

                java.net.URL logoURL = getClass().getResource(
                                "/images/logo/logo.png");

                if (logoURL != null) {

                        ImageIcon logoIcon = new ImageIcon(logoURL);

                        Image image = logoIcon
                                        .getImage()
                                        .getScaledInstance(
                                                        110,
                                                        110,
                                                        Image.SCALE_SMOOTH);

                        JLabel logo = new JLabel(
                                        new ImageIcon(image));

                        logo.setAlignmentX(
                                        Component.CENTER_ALIGNMENT);

                        card.add(logo);

                        card.add(
                                        javax.swing.Box.createVerticalStrut(
                                                        15));
                }

                // ========================================================
                // TITLE
                // ========================================================

                JLabel title = new JLabel(
                                "VERIFY OTP");

                title.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                title.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                28));

                title.setForeground(
                                new Color(
                                                0,
                                                150,
                                                136));

                card.add(title);

                card.add(
                                javax.swing.Box.createVerticalStrut(
                                                8));

                // ========================================================
                // SUBTITLE
                // ========================================================

                JLabel subtitle = new JLabel(
                                "Enter the 6-digit verification code");

                subtitle.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                subtitle.setForeground(
                                Color.GRAY);

                subtitle.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                15));

                card.add(subtitle);

                card.add(
                                javax.swing.Box.createVerticalStrut(
                                                35));

                // ========================================================
                // EMAIL LABEL
                // ========================================================

                JLabel emailLabel = new JLabel(
                                "OTP sent to: "
                                                + userEmail);

                emailLabel.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                emailLabel.setForeground(
                                new Color(
                                                80,
                                                80,
                                                80));

                emailLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                card.add(emailLabel);

                card.add(
                                javax.swing.Box.createVerticalStrut(
                                                20));

                // ========================================================
                // OTP FIELDS
                // ========================================================

                JPanel otpPanel = new JPanel();

                otpPanel.setOpaque(false);

                otpPanel.setLayout(
                                new FlowLayout(
                                                FlowLayout.CENTER,
                                                10,
                                                0));

                otpFields = new OTPTextField[6];

                for (int i = 0; i < 6; i++) {

                        otpFields[i] = new OTPTextField();

                        otpPanel.add(
                                        otpFields[i]);
                }

                // ========================================================
                // OTP FIELD NAVIGATION
                // ========================================================

                for (int i = 0; i < otpFields.length; i++) {

                        if (i > 0) {

                                otpFields[i]
                                                .setPreviousField(
                                                                otpFields[i - 1]);
                        }

                        if (i < otpFields.length - 1) {

                                otpFields[i]
                                                .setNextField(
                                                                otpFields[i + 1]);
                        }
                }

                card.add(otpPanel);

                card.add(
                                javax.swing.Box.createVerticalStrut(
                                                35));

                // ========================================================
                // VERIFY BUTTON
                // ========================================================

                verifyButton = new RoundedButton(
                                "VERIFY OTP");

                verifyButton.setMaximumSize(
                                new Dimension(
                                                380,
                                                45));

                verifyButton.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                verifyButton.addActionListener(
                                e -> verifyOTP());

                card.add(
                                verifyButton);

                // ========================================================
                // TIMER
                // ========================================================

                timerLabel = new JLabel(
                                "Resend OTP in 120s");

                timerLabel.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                timerLabel.setForeground(
                                Color.GRAY);

                timerLabel.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.PLAIN,
                                                13));

                card.add(
                                javax.swing.Box.createVerticalStrut(
                                                15));

                card.add(
                                timerLabel);

                card.add(
                                javax.swing.Box.createVerticalStrut(
                                                20));

                // ========================================================
                // RESEND BUTTON
                // ========================================================

                resendButton = new JButton(
                                "Resend OTP");

                resendButton.setBorderPainted(
                                false);

                resendButton.setContentAreaFilled(
                                false);

                resendButton.setFocusPainted(
                                false);

                resendButton.setCursor(
                                new Cursor(
                                                Cursor.HAND_CURSOR));

                resendButton.setForeground(
                                new Color(
                                                0,
                                                150,
                                                136));

                resendButton.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                14));

                resendButton.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                resendButton.addActionListener(
                                e -> resendOTP());

                card.add(
                                resendButton);

                card.add(
                                javax.swing.Box.createVerticalStrut(
                                                10));

                // ========================================================
                // BACK BUTTON
                // ========================================================

                backButton = new JButton(
                                "← Back");

                backButton.setBorderPainted(
                                false);

                backButton.setContentAreaFilled(
                                false);

                backButton.setFocusPainted(
                                false);

                backButton.setCursor(
                                new Cursor(
                                                Cursor.HAND_CURSOR));

                backButton.setForeground(
                                new Color(
                                                0,
                                                150,
                                                136));

                backButton.setFont(
                                new Font(
                                                "Segoe UI",
                                                Font.BOLD,
                                                14));

                backButton.setAlignmentX(
                                Component.CENTER_ALIGNMENT);

                backButton.addActionListener(
                                e -> goBack());

                card.add(
                                backButton);

                card.add(
                                javax.swing.Box.createVerticalStrut(
                                                20));

                // ========================================================
                // AUTO FOCUS
                // ========================================================

                SwingUtilities.invokeLater(
                                () -> {

                                        if (otpFields != null
                                                        && otpFields.length > 0) {

                                                otpFields[0]
                                                                .requestFieldFocus();
                                        }
                                });
        }

        // ============================================================
        // VERIFY OTP
        // ============================================================

        private void verifyOTP() {

                StringBuilder otp = new StringBuilder();

                // ========================================================
                // VALIDATE ALL FIELDS
                // ========================================================

                for (OTPTextField field : otpFields) {

                        if (!field.isFilled()) {

                                field.setError();

                                JOptionPane.showMessageDialog(
                                                this,
                                                "Please enter the complete 6-digit OTP.",
                                                "OTP Required",
                                                JOptionPane.WARNING_MESSAGE);

                                field.requestFieldFocus();

                                return;
                        }

                        otp.append(
                                        field.getDigit());
                }

                String enteredOTP = otp.toString();

                // ========================================================
                // VERIFY
                // ========================================================

                try {

                        boolean verified = authenticationService.verifyOTP(
                                        userEmail,
                                        enteredOTP,
                                        purpose);

                        if (verified) {

                                // Stop timer
                                if (timer != null
                                                && timer.isRunning()) {

                                        timer.stop();
                                }

                                JOptionPane.showMessageDialog(
                                                this,
                                                "OTP Verified Successfully!",
                                                "Verification Successful",
                                                JOptionPane.INFORMATION_MESSAGE);

                                dispose();

                                // =================================================
                                // REGISTRATION
                                // =================================================

                                if (AuthenticationService.PURPOSE_REGISTRATION
                                                .equals(purpose)) {

                                        boolean completed = authenticationService
                                                        .completePendingRegistration(
                                                                        userEmail);

                                        if (!completed) {

                                                JOptionPane.showMessageDialog(
                                                                this,
                                                                "OTP verified, but we could not "
                                                                                + "complete your registration.\n"
                                                                                + "Please try again.",
                                                                "Registration Error",
                                                                JOptionPane.ERROR_MESSAGE);

                                                return;
                                        }

                                        JOptionPane.showMessageDialog(
                                                        this,
                                                        "Your account has been created successfully!",
                                                        "Registration Successful",
                                                        JOptionPane.INFORMATION_MESSAGE);

                                        new LoginPage();

                                        return;
                                }

                                // =================================================
                                // FORGOT PASSWORD
                                // =================================================

                                if (AuthenticationService.PURPOSE_PASSWORD_RESET
                                                .equals(purpose)) {

                                        new ResetPasswordPage(
                                                        userEmail);

                                        return;
                                }

                                // =================================================
                                // FUTURE OTP PURPOSE
                                // =================================================

                                JOptionPane.showMessageDialog(
                                                null,
                                                "OTP verified successfully.",
                                                "Success",
                                                JOptionPane.INFORMATION_MESSAGE);

                        } else {

                                showInvalidOTP();
                        }

                } catch (Exception ex) {

                        ex.printStackTrace();

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Unable to verify OTP.\n"
                                                        + "Please try again.",
                                        "System Error",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }

        // ============================================================
        // INVALID OTP
        // ============================================================

        private void showInvalidOTP() {

                JOptionPane.showMessageDialog(
                                this,
                                "Invalid or expired OTP!",
                                "Verification Failed",
                                JOptionPane.ERROR_MESSAGE);

                clearOTPFields();

                if (otpFields != null
                                && otpFields.length > 0) {

                        otpFields[0]
                                        .requestFieldFocus();
                }
        }

        // ============================================================
        // CLEAR OTP
        // ============================================================

        private void clearOTPFields() {

                if (otpFields == null) {
                        return;
                }

                for (OTPTextField field : otpFields) {

                        field.clearDigit();
                        field.setNormal();
                }
        }

        // ============================================================
        // RESEND OTP
        // ============================================================

        private void resendOTP() {

                try {

                        long remainingSeconds = authenticationService
                                        .getResendRemainingSeconds(
                                                        userEmail,
                                                        purpose);

                        if (remainingSeconds > 0) {

                                JOptionPane.showMessageDialog(
                                                this,
                                                "Please wait "
                                                                + remainingSeconds
                                                                + " seconds before requesting another OTP.",
                                                "Resend Cooldown",
                                                JOptionPane.WARNING_MESSAGE);

                                return;
                        }

                        if (!authenticationService.canResendOTP(
                                        userEmail,
                                        purpose)) {

                                JOptionPane.showMessageDialog(
                                                this,
                                                "The OTP resend limit has been reached."
                                                                + " Please request a new verification flow.",
                                                "Resend Limit",
                                                JOptionPane.ERROR_MESSAGE);

                                return;
                        }

                        /*
                         * IMPORTANT:
                         *
                         * The actual OTP generation/sending must be handled
                         * by AuthenticationService.
                         *
                         * We are NOT pretending that an OTP was sent.
                         */
                        boolean sent = authenticationService.sendOTP(
                                        userEmail,
                                        purpose);

                        if (!sent) {

                                JOptionPane.showMessageDialog(
                                                this,
                                                "Failed to send OTP.\n"
                                                                + "Please try again.",
                                                "OTP Error",
                                                JOptionPane.ERROR_MESSAGE);

                                return;
                        }

                        JOptionPane.showMessageDialog(
                                        this,
                                        "A new OTP has been sent to your email.",
                                        "OTP Sent",
                                        JOptionPane.INFORMATION_MESSAGE);

                        // Restart timer
                        startTimer();

                        // Clear old OTP
                        clearOTPFields();

                        // Focus first field
                        otpFields[0]
                                        .requestFieldFocus();

                } catch (Exception ex) {

                        ex.printStackTrace();

                        JOptionPane.showMessageDialog(
                                        this,
                                        "Something went wrong while sending OTP.",
                                        "System Error",
                                        JOptionPane.ERROR_MESSAGE);
                }
        }

        // ============================================================
        // BACK
        // ============================================================

        private void goBack() {

                if (timer != null
                                && timer.isRunning()) {

                        timer.stop();
                }

                dispose();

                /*
                 * Registration
                 */
                if (AuthenticationService.PURPOSE_REGISTRATION
                                .equals(purpose)) {

                        new UserRegisterPage();

                        return;
                }

                /*
                 * Forgot password
                 */
                if (AuthenticationService.PURPOSE_PASSWORD_RESET
                                .equals(purpose)) {

                        new ForgotPasswordPage();

                        return;
                }

                /*
                 * Default
                 */
                new LoginPage();
        }

        // ============================================================
        // TIMER
        // ============================================================

        private void startTimer() {

                // Stop previous timer
                if (timer != null
                                && timer.isRunning()) {

                        timer.stop();
                }

                seconds = 120;

                if (resendButton != null) {

                        resendButton.setEnabled(
                                        false);
                }

                if (timerLabel != null) {

                        timerLabel.setText(
                                        "Resend OTP in "
                                                        + seconds
                                                        + "s");
                }

                timer = new Timer(
                                1000,
                                e -> {

                                        seconds--;

                                        if (timerLabel != null) {

                                                timerLabel.setText(
                                                                "Resend OTP in "
                                                                                + seconds
                                                                                + "s");
                                        }

                                        if (seconds <= 0) {

                                                timer.stop();

                                                if (timerLabel != null) {

                                                        timerLabel.setText(
                                                                        "Didn't receive the code?");
                                                }

                                                if (resendButton != null) {

                                                        resendButton.setEnabled(
                                                                        true);
                                                }
                                        }
                                });

                timer.start();
        }

        // ============================================================
        // WINDOW CLOSE
        // ============================================================

        @Override
        public void dispose() {

                if (timer != null
                                && timer.isRunning()) {

                        timer.stop();
                }

                super.dispose();
        }
}
