package org.example.matchinquiryservice.web;

/** The JSON the web page sends; phone and message may be missing. */
public record InquiryRequest(String breed, String buyerName, String email, String contactMethod, String phone,
                             String message) {
}
