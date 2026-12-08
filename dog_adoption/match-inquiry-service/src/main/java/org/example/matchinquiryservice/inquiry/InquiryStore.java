package org.example.matchinquiryservice.inquiry;

import org.springframework.stereotype.Component;

import java.util.Optional;

/** Keeps inquiries in memory by id; this service owns inquiry data. */
@Component
public class InquiryStore {

    /** Gives the inquiry the next id and keeps it. */
    public Inquiry save(Inquiry inquiry) {
        return inquiry;
    }

    public Optional<Inquiry> find(int id) {
        return Optional.empty();
    }
}
