package org.example.matchinquiryservice.web;

import org.example.matchinquiryservice.inquiry.Inquiry;
import org.example.matchinquiryservice.inquiry.InquiryPublisher;
import org.example.matchinquiryservice.inquiry.InquiryStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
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
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public Inquiry find(@PathVariable int id) {
        return null;
    }
}
