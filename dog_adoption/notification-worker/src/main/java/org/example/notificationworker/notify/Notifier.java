package org.example.notificationworker.notify;

import org.example.notificationworker.listen.InquiryMessage;

/** Interface (can-do): contacts the buyer about their inquiry. */
public interface Notifier {
    void send(InquiryMessage inquiry);
}
