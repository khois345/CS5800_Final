package org.example.matchinquiryservice.inquiry;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Pattern: Mediator (RabbitMQ is the mediator; this class is how match-inquiry-service talks to it).
 * Why: match-inquiry-service and notification-worker never call each other. This publisher only knows the
 * "inquiries" exchange, the worker only knows its queues, and the broker delivers between them, so either side
 * can change, restart or be down without the other noticing. Publishes each new inquiry and returns at once.
 * The RabbitTemplate is passed in by Spring (aggregation).
 */
@Component
public class InquiryPublisher {
    public static final String EXCHANGE = "inquiries";

    private final RabbitTemplate rabbit;

    public InquiryPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publish(Inquiry inquiry) {
        InquiryMessage message = new InquiryMessage(inquiry.getId(), inquiry.getBreed(), inquiry.getBuyerName(),
                inquiry.getEmail(), inquiry.getContactMethod(), inquiry.getMessage().orElse(""));
        rabbit.convertAndSend(EXCHANGE, "", message); // fanout ignores the routing key
    }
}
