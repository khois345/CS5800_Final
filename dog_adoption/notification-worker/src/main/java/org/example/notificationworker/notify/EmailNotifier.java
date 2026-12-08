package org.example.notificationworker.notify;

import org.example.notificationworker.listen.InquiryMessage;
import org.springframework.mail.javamail.JavaMailSender;

/** Emails the buyer a confirmation (to the Mailpit test inbox). */
public class EmailNotifier implements Notifier {
    private final JavaMailSender mail;

    public EmailNotifier(JavaMailSender mail) {
        this.mail = mail;
    }

    @Override
    public void send(InquiryMessage inquiry) {
    }
}
