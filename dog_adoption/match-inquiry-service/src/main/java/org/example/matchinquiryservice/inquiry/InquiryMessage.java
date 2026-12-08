package org.example.matchinquiryservice.inquiry;

/** What goes on the queue: the inquiry as plain data, so the worker needs none of our classes. */
public record InquiryMessage(int id, String breed, String buyerName, String email, String contactMethod, String message) {
}
