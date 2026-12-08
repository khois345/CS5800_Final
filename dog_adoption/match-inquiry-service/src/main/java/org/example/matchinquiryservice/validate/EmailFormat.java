package org.example.matchinquiryservice.validate;

import org.example.matchinquiryservice.web.InquiryRequest;

/** The email must look like name@example.com. */
public class EmailFormat extends InquiryCheck {
    private static final String EMAIL = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";

    public EmailFormat(InquiryCheck next) {
        super(next);
    }

    @Override
    protected void verify(InquiryRequest request) {
        if (request.email() == null || !request.email().matches(EMAIL)) {
            throw new IllegalArgumentException("Email must look like name@example.com");
        }
    }
}
