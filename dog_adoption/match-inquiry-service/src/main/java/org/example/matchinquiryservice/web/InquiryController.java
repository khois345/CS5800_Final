package org.example.matchinquiryservice.web;

import org.example.matchinquiryservice.inquiry.Inquiry;
import org.example.matchinquiryservice.inquiry.InquiryPublisher;
import org.example.matchinquiryservice.inquiry.InquiryStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:8081") // the web page is served by breed-service
@RequestMapping("/api/inquiries")
public class InquiryController {
    private final BreedClient breeds;
    private final InquiryStore store;
    private final InquiryPublisher publisher;

    public InquiryController(BreedClient breeds, InquiryStore store, InquiryPublisher publisher) {
        this.breeds = breeds;
        this.store = store;
        this.publisher = publisher;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody InquiryRequest request) {
        if (request.buyerName() == null || request.buyerName().isBlank()) {
            throw new IllegalArgumentException("Buyer name is required");
        }
        if (request.email() == null || !request.email().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Email must look like name@example.com");
        }
        if (request.breed() == null || !breeds.exists(request.breed())) {
            throw new IllegalArgumentException("Unknown breed: " + request.breed());
        }
        Inquiry inquiry = store.save(Inquiry.builder()
                .breed(request.breed())
                .buyerName(request.buyerName())
                .email(request.email())
                .contactMethod(request.contactMethod())
                .phone(request.phone())
                .message(request.message())
                .build());
        publisher.publish(inquiry);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", inquiry.getId(), "status", "SENT"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Inquiry> find(@PathVariable int id) {
        return ResponseEntity.of(store.find(id));
    }
}
