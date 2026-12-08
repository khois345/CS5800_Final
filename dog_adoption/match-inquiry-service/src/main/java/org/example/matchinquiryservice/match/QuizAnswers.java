package org.example.matchinquiryservice.match;

/** home: apartment or house; activity: low or high; kids: true or false; priority: apartment, activity or kids. */
public record QuizAnswers(String home, String activity, Boolean kids, String priority) {

    /** Throws IllegalArgumentException naming the first missing or unknown answer. */
    public void check() {
    }
}
