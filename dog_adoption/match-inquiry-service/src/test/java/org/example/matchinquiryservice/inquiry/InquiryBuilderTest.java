package org.example.matchinquiryservice.inquiry;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class InquiryBuilderTest {
    @Test
    void buildSetsRequiredFieldsAndLeavesMissingOptionalsEmpty() {
        Inquiry inquiry = Inquiry.builder()
                .breed("beagle")
                .buyerName("Ana")
                .email("ana@example.com")
                .contactMethod("log")
                .message("Do you have puppies?")
                .build();

        assertEquals("beagle", inquiry.getBreed());
        assertEquals("Ana", inquiry.getBuyerName());
        assertEquals("ana@example.com", inquiry.getEmail());
        assertEquals("log", inquiry.getContactMethod());
        assertEquals(Optional.of("Do you have puppies?"), inquiry.getMessage());
        assertEquals(Optional.empty(), inquiry.getPhone());
    }
}
