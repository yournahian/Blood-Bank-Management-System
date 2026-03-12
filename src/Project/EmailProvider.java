package Project;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;
import javax.swing.JOptionPane;

public class EmailProvider {

    public static void sendEmail(String recipientEmail, String donorName, String donorId) {
        
        // --- YOUR GMAIL CONFIGURATION ---
        final String username = "gerholdt.rhys.2019@gmail.com"; // KEEP YOUR EMAIL HERE
        final String password = "ozgg pqto lwwr ibba";  // KEEP YOUR APP PASSWORD HERE
        // --------------------------------

        Properties prop = new Properties();
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(prop,
                new javax.mail.Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, password);
                    }
                });

        try {
            Message message = new MimeMessage(session);
            
            // --- THIS IS THE CHANGE ---
            // Sets the custom display name "Blood Bank Management System"
            message.setFrom(new InternetAddress(username, "Blood Bank Management System"));
            // --------------------------
            
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(recipientEmail)
            );
            
            message.setSubject("Welcome to the Blood Bank Family!");
            
            String msgContent = "Dear " + donorName + ",\n\n"
                    + "Thank you for registering as a donor.\n"
                    + "Your Unique Donor ID is: " + donorId + "\n\n"
                    + "Together we save lives!\n"
                    + "- Blood Bank Management System";
            
            message.setText(msgContent);

            Transport.send(message);

        } catch (Exception e) { // Changed to catch 'Exception'
            JOptionPane.showMessageDialog(null, "Could not send email: " + e.getMessage());
        }
    }
}