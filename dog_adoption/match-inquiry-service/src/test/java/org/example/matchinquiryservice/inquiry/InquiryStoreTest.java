package org.example.matchinquiryservice.inquiry;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InquiryStoreTest {
    private final InquiryStore store = new InquiryStore();
    private final Inquiry inquiry = Inquiry.builder().breed("pug").buyerName("Ana").email("ana@example.com").build();

    @Test
    void saveGivesEachInquiryTheNextId() {
        Inquiry first = store.save(inquiry);
        Inquiry second = store.save(inquiry);

        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertEquals("pug", second.getBreed());
    }

    @Test
    void findReturnsSavedInquiriesOnly() {
        Inquiry saved = store.save(inquiry);

        assertEquals(saved, store.find(saved.getId()).orElseThrow());
        assertTrue(store.find(99).isEmpty());
    }
}
