package org.example.notificationworker.listen;

import org.example.notificationworker.notify.NotifierFactory;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class NotifyListenerTest {
    @Test
    void onInquiryUsesTheNotifierTheBuyerAskedFor() {
        JavaMailSender mail = mock(JavaMailSender.class);
        NotifyListener listener = new NotifyListener(new NotifierFactory(mail));

        listener.onInquiry(new InquiryMessage(1, "beagle", "Ana", "ana@example.com", "email", ""));
        listener.onInquiry(new InquiryMessage(2, "pug", "Ben", "ben@example.com", "log", ""));

        verify(mail, times(1)).send(any(SimpleMailMessage.class));
    }
}
