package org.example.notificationworker.listen;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class AuditListenerTest {
    @Test
    void onInquiryWritesAnAuditLine() {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            new AuditListener().onInquiry(new InquiryMessage(3, "husky", "Cy", "cy@example.com", "email", ""));
        } finally {
            System.setOut(original);
        }

        assertTrue(out.toString().contains("[AUDIT] Inquiry #3: Cy (cy@example.com) about husky"));
    }
}
