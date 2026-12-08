package org.example.notificationworker.notify;

import org.example.notificationworker.listen.InquiryMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class EmailNotifierTest {
    @Test
    void sendEmailsTheBuyerWithTheBreedInTheSubject() {
        JavaMailSender mail = mock(JavaMailSender.class);
        InquiryMessage inquiry = new InquiryMessage(1, "beagle", "Ana", "ana@example.com", "email", "Hi");

        new EmailNotifier(mail).send(inquiry);

        ArgumentCaptor<SimpleMailMessage> sent = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail).send(sent.capture());
        assertArrayEquals(new String[]{"ana@example.com"}, sent.getValue().getTo());
        assertTrue(sent.getValue().getSubject().contains("beagle"));
    }
}
