package com.gomon.utils;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.Properties;

import jakarta.mail.*;
import jakarta.mail.internet.*;

public class EmailSender {

    private static final Dotenv DOTENV = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    private static final String EMAIL = DOTENV.get(
            "GOMON_EMAIL");

    private static final String APP_PASSWORD = DOTENV.get(
            "GOMON_EMAIL_APP_PASSWORD");

    public static boolean sendOTP(
            String toEmail,
            String otp) {

        return sendOTP(toEmail, otp, "REGISTRATION");
    }

    public static boolean sendOTP(
            String toEmail,
            String otp,
            String purpose) {

        if (EMAIL == null
                || EMAIL.isBlank()
                || APP_PASSWORD == null
                || APP_PASSWORD.isBlank()) {

            System.err.println(
                    "Email delivery credentials are not configured.");

            return false;
        }

        if (toEmail == null
                || toEmail.isBlank()) {

            System.err.println(
                    "Recipient email is empty.");

            return false;
        }

        Properties properties = new Properties();

        properties.put(
                "mail.smtp.auth",
                "true");

        properties.put(
                "mail.smtp.starttls.enable",
                "true");

        properties.put(
                "mail.smtp.host",
                "smtp.gmail.com");

        properties.put(
                "mail.smtp.port",
                "587");

        Session session = Session.getInstance(
                properties,
                new Authenticator() {

                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {

                        return new PasswordAuthentication(
                                EMAIL,
                                APP_PASSWORD);
                    }
                });

        try {

            Message message = new MimeMessage(session);

            message.setFrom(
                    new InternetAddress(
                            EMAIL,
                            "GOMON Ride for Everyone"));

            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(
                            toEmail));

            message.setSubject(
                    getSubject(purpose));

            message.setText(
                    "Hello,\n\n"
                            + "Your GOMON verification OTP is: "
                            + otp
                            + "\n\n"
                            + "This OTP is valid for 5 minutes."
                            + "\n"
                            + "Please do not share this OTP with anyone."
                            + "\n\n"
                            + "Regards,\n"
                            + "GOMON Ride for Everyone");

            Transport.send(message);

            System.out.println(
                    "OTP email sent successfully to: "
                            + toEmail);

            return true;

        } catch (MessagingException e) {

            System.err.println(
                    "Failed to send OTP email.");

            e.printStackTrace();

            return false;

        } catch (Exception e) {

            e.printStackTrace();

            return false;
        }
    }

    private static String getSubject(String purpose) {

        if ("PASSWORD_RESET".equalsIgnoreCase(purpose)) {
            return "GOMON - Password Reset OTP";
        }

        if ("REGISTRATION".equalsIgnoreCase(purpose)) {
            return "GOMON - Email Verification OTP";
        }

        return "GOMON - Verification OTP";
    }
}
