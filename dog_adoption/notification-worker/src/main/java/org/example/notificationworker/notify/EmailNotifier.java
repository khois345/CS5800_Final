package org.example.notificationworker.notify;

import org.example.notificationworker.listen.InquiryMessage;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

/** Emails the buyer a confirmation (to the Mailpit test inbox). */
public class EmailNotifier implements Notifier {
    private final JavaMailSender mail;

    public EmailNotifier(JavaMailSender mail) {
        this.mail = mail;
    }

    @Override
    public void send(InquiryMessage inquiry) {
        SimpleMailMessage email = new SimpleMailMessage();
        email.setFrom("no-reply@dog-adoption.local");
        email.setTo(inquiry.email());
        email.setSubject("Your inquiry #" + inquiry.id() + " about the " + inquiry.breed());
        email.setText("Hi " + inquiry.buyerName() + ",\n\nWe received your inquiry about the " + inquiry.breed()
                + ". A breeder will contact you soon.\n\nYour message: " + inquiry.message());
        mail.send(email);
    }
}
