package org.example.matchinquiryservice.inquiry;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Keeps inquiries in memory by id; this service owns inquiry data. */
@Component
public class InquiryStore {
    private final Map<Integer, Inquiry> inquiries = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    /** Gives the inquiry the next id and keeps it. */
    public Inquiry save(Inquiry inquiry) {
        Inquiry saved = inquiry.withId(nextId.getAndIncrement());
        inquiries.put(saved.getId(), saved);
        return saved;
    }

    public Optional<Inquiry> find(int id) {
        return Optional.ofNullable(inquiries.get(id));
    }
}
