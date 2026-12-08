package org.example.notificationworker.listen;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Observer subscriber 2: records every inquiry for the breeder, from its own queue. */
@Component
public class AuditListener {
    public static final String QUEUE = "inquiry.audit";

    @RabbitListener(queues = QUEUE)
    public void onInquiry(InquiryMessage inquiry) {
        System.out.println("[AUDIT] Inquiry #" + inquiry.id() + ": " + inquiry.buyerName() + " ("
                + inquiry.email() + ") about " + inquiry.breed());
    }
}
