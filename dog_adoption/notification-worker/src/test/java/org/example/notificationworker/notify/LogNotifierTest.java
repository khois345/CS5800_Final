package org.example.notificationworker.notify;

import org.example.notificationworker.listen.InquiryMessage;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class LogNotifierTest {
    @Test
    void sendWritesOneLogLineAboutTheInquiry() {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            new LogNotifier().send(new InquiryMessage(2, "pug", "Ben", "ben@example.com", "log", ""));
        } finally {
            System.setOut(original);
        }

        assertTrue(out.toString().contains("Inquiry #2 from Ben about pug"));
    }
}
