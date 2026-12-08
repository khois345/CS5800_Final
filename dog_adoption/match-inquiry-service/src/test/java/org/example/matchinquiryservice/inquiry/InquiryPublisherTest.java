package org.example.matchinquiryservice.inquiry;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.Mockito.*;

public class InquiryPublisherTest {
    @Test
    void publishSendsTheInquiryToTheFanoutExchange() {
        RabbitTemplate rabbit = mock(RabbitTemplate.class);
        Inquiry inquiry = new InquiryStore().save(Inquiry.builder()
                .breed("pug").buyerName("Ana").email("ana@example.com").message("Hi").build());

        new InquiryPublisher(rabbit).publish(inquiry);

        verify(rabbit).convertAndSend("inquiries", "",
                new InquiryMessage(1, "pug", "Ana", "ana@example.com", "email", "Hi"));
    }
}
