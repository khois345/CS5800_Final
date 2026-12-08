package org.example.notificationworker.listen;

import org.example.notificationworker.notify.NotifierFactory;
import org.springframework.stereotype.Component;

/** Observer subscriber 1: contacts the buyer about every inquiry, from its own queue. */
@Component
public class NotifyListener {
    public static final String QUEUE = "inquiry.notify";

    private final NotifierFactory factory;

    public NotifyListener(NotifierFactory factory) {
        this.factory = factory;
    }

    public void onInquiry(InquiryMessage inquiry) {
    }
}
