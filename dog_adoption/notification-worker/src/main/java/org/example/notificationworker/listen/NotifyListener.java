package org.example.notificationworker.listen;

import org.example.notificationworker.notify.NotifierFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Observer subscriber 1: contacts the buyer about every inquiry, from its own queue. */
@Component
public class NotifyListener {
    public static final String QUEUE = "inquiry.notify";

    private final NotifierFactory factory;

    public NotifyListener(NotifierFactory factory) {
        this.factory = factory;
    }

    @RabbitListener(queues = QUEUE)
    public void onInquiry(InquiryMessage inquiry) {
        factory.create(inquiry.contactMethod()).send(inquiry);
    }
}
