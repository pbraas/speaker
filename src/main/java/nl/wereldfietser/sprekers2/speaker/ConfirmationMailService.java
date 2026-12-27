package nl.wereldfietser.sprekers2.speaker;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

@ApplicationScoped
public class ConfirmationMailService {

    private static final String FROM = "noreply@sprekers.wereldfietser.nl";

    public void sendConfirmation(String recipient) throws MessagingException {
        String password = System.getProperty("confirmation.mail.password");
        if (password == null || password.isBlank()) {
            throw new MessagingException("Confirmation mail password is not configured.");
        }

        Properties properties = new Properties();
        properties.setProperty("mail.smtp.host", "mail.sprekers.wereldfietser.nl");
        properties.setProperty("mail.smtp.port", "587");
        properties.setProperty("mail.smtp.auth", "true");
        properties.setProperty("mail.smtp.starttls.enable", "true");
        properties.setProperty("mail.smtp.starttls.required", "true");
        properties.setProperty("mail.smtp.ssl.checkserveridentity", "true");
        properties.setProperty("mail.smtp.connectiontimeout", "10000");
        properties.setProperty("mail.smtp.timeout", "10000");
        properties.setProperty("mail.smtp.writetimeout", "10000");

        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM, password);
            }
        });

        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(FROM));
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(recipient, true));
        message.setSubject("Bevestiging van je aanmelding", "UTF-8");
        message.setText(
                "Beste spreker,\n\n"
                        + "Bedankt voor je aanmelding. Je gegevens zijn ontvangen.\n\n"
                        + "Met vriendelijke groet,\n"
                        + "Het sprekersteam",
                "UTF-8"
        );

        Transport.send(message);
    }
}