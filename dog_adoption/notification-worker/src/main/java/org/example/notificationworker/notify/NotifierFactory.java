package org.example.notificationworker.notify;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * Pattern: Factory method.
 * Why: the listener never picks the concrete notifier; it asks for one by the buyer's contact method.
 * A new channel is one new class plus one case. The mail sender is passed in by Spring (aggregation).
 */
@Component
public class NotifierFactory {
    private final JavaMailSender mail;

    public NotifierFactory(JavaMailSender mail) {
        this.mail = mail;
    }

    public Notifier create(String contactMethod) {
        return switch (contactMethod) {
            case "email" -> new EmailNotifier(mail);
            case "log" -> new LogNotifier();
            default -> throw new IllegalArgumentException("Unknown contact method: " + contactMethod);
        };
    }
}
