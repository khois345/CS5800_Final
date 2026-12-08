package org.example.notificationworker.listen;

/** Our copy of the inquiry JSON published by match-inquiry-service; services share no code. */
public record InquiryMessage(int id, String breed, String buyerName, String email, String contactMethod, String message) {
}
