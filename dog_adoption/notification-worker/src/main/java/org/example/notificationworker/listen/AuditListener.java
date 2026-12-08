package org.example.notificationworker.listen;

import org.springframework.stereotype.Component;

/** Observer subscriber 2: records every inquiry for the breeder, from its own queue. */
@Component
public class AuditListener {
    public static final String QUEUE = "inquiry.audit";

    public void onInquiry(InquiryMessage inquiry) {
    }
}
