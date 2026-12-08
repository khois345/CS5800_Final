package org.example.notificationworker;

import org.example.notificationworker.listen.AuditListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.RabbitListenerEndpointRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.rabbitmq.RabbitMQContainer;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * UC5 Get notified (FR8, FR9, FR10), against the running worker and a real RabbitMQ in Docker.
 * Inquiries are published to the exchange the way match-inquiry-service does; the mail sender is mocked.
 */
@SpringBootTest
@Testcontainers
public class UC5GetNotifiedAcceptanceTest {
    @Container
    @ServiceConnection
    static final RabbitMQContainer RABBIT = new RabbitMQContainer("rabbitmq:4-management");

    @Autowired
    RabbitTemplate rabbit;

    @Autowired
    RabbitListenerEndpointRegistry listeners;

    @MockitoBean
    JavaMailSender mail;

    @MockitoSpyBean
    AuditListener audit;

    @BeforeEach
    void workerRunning() {
        listeners.start();
    }

    @Test
    void emailInquirySendsAnEmailWithTheBreedInTheSubject() {
        // Given an inquiry that asks for email
        // When it is published
        publish(1, "beagle", "email");

        // Then an email to the buyer arrives with the breed in the subject
        ArgumentCaptor<SimpleMailMessage> sent = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mail, timeout(5000)).send(sent.capture());
        assertArrayEquals(new String[]{"ana@example.com"}, sent.getValue().getTo());
        assertTrue(sent.getValue().getSubject().contains("beagle"));
    }

    @Test
    void logOnlyInquirySendsNoEmail() {
        // Given an inquiry that asks for log only
        // When it is published
        publish(2, "pug", "log");

        // Then the worker logs it and sends no email
        verify(audit, timeout(5000)).onInquiry(any());
        verify(mail, after(1000).never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void auditSubscriberRecordsEveryInquiry() {
        // Given any inquiry
        // When it is published
        publish(3, "husky", "email");

        // Then the audit subscriber records it as well
        verify(audit, timeout(5000)).onInquiry(any());
        verify(mail, timeout(5000)).send(any(SimpleMailMessage.class));
    }

    @Test
    void inquiryWaitsInTheQueueWhileTheWorkerIsStopped() {
        // Given the worker is stopped
        listeners.stop();

        // When an inquiry is published
        publish(4, "boxer", "email");

        // Then nothing is sent yet, and the email goes out after the worker starts
        verify(mail, after(1000).never()).send(any(SimpleMailMessage.class));
        listeners.start();
        verify(mail, timeout(5000)).send(any(SimpleMailMessage.class));
    }

    private void publish(int id, String breed, String contactMethod) {
        rabbit.convertAndSend(RabbitConfig.EXCHANGE, "", Map.of(
                "id", id, "breed", breed, "buyerName", "Ana", "email", "ana@example.com",
                "contactMethod", contactMethod, "message", "Hi"));
    }
}
