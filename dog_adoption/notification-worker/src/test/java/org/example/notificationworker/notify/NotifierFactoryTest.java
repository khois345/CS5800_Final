package org.example.notificationworker.notify;

import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class NotifierFactoryTest {
    private final NotifierFactory factory = new NotifierFactory(mock(JavaMailSender.class));

    @Test
    void createReturnsTheNotifierForTheContactMethod() {
        assertInstanceOf(EmailNotifier.class, factory.create("email"));
        assertInstanceOf(LogNotifier.class, factory.create("log"));
        assertThrows(IllegalArgumentException.class, () -> factory.create("pigeon"));
    }
}
