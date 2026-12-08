package org.example.notificationworker.notify;

import org.example.notificationworker.listen.InquiryMessage;

/** For buyers who asked not to be emailed: writes one line to the worker's log. */
public class LogNotifier implements Notifier {
    @Override
    public void send(InquiryMessage inquiry) {
        System.out.println("[LOG] Inquiry #" + inquiry.id() + " from " + inquiry.buyerName() + " about "
                + inquiry.breed() + " (no email requested)");
    }
}
