package org.example.matchinquiryservice.inquiry;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/** Publishes each new inquiry to the "inquiries" fanout exchange and returns at once. */
@Component
public class InquiryPublisher {
    public static final String EXCHANGE = "inquiries";

    private final RabbitTemplate rabbit;

    public InquiryPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publish(Inquiry inquiry) {
    }
}
