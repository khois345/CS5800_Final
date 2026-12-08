package org.example.matchinquiryservice.web;

import org.example.matchinquiryservice.inquiry.Inquiry;
import org.example.matchinquiryservice.inquiry.InquiryPublisher;
import org.example.matchinquiryservice.inquiry.InquiryStore;
import org.example.matchinquiryservice.validate.InquiryCheck;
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
    private final InquiryCheck checks;
    private final InquiryStore store;
    private final InquiryPublisher publisher;

    public InquiryController(InquiryCheck checks, InquiryStore store, InquiryPublisher publisher) {
        this.checks = checks;
        this.store = store;
        this.publisher = publisher;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody InquiryRequest request) {
        checks.check(request);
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
