package org.example.matchinquiryservice.validate;

import org.example.matchinquiryservice.web.BreedClient;
import org.example.matchinquiryservice.web.InquiryRequest;

/** The breed must be one breed-service lists. Last in the chain, because it is a network call. */
public class BreedExists extends InquiryCheck {
    private final BreedClient breeds;

    public BreedExists(BreedClient breeds, InquiryCheck next) {
        super(next);
        this.breeds = breeds;
    }

    @Override
    protected void verify(InquiryRequest request) {
        if (request.breed() == null || !breeds.exists(request.breed())) {
            throw new IllegalArgumentException("Unknown breed: " + request.breed());
        }
    }
}
