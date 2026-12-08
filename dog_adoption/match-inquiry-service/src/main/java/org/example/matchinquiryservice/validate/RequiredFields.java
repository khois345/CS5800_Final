package org.example.matchinquiryservice.validate;

import org.example.matchinquiryservice.web.InquiryRequest;

/** Breed, buyer name and email must be present. */
public class RequiredFields extends InquiryCheck {
    public RequiredFields(InquiryCheck next) {
        super(next);
    }

    @Override
    protected void verify(InquiryRequest request) {
        require(request.buyerName(), "Buyer name is required");
        require(request.email(), "Email is required");
        require(request.breed(), "Breed is required");
    }

    private static void require(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
