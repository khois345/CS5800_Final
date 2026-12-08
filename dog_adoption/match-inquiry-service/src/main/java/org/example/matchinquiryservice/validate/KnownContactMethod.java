package org.example.matchinquiryservice.validate;

import org.example.matchinquiryservice.web.InquiryRequest;

import java.util.List;

/** The contact method must be one the notification worker handles; missing means email. */
public class KnownContactMethod extends InquiryCheck {
    private static final List<String> KNOWN = List.of("email", "log");

    public KnownContactMethod(InquiryCheck next) {
        super(next);
    }

    @Override
    protected void verify(InquiryRequest request) {
        if (request.contactMethod() != null && !KNOWN.contains(request.contactMethod())) {
            throw new IllegalArgumentException("Contact method must be email or log");
        }
    }
}
