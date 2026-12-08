package org.example.matchinquiryservice.match;

/** home: apartment or house; activity: low or high; kids: true or false; priority: apartment, activity or kids. */
public record QuizAnswers(String home, String activity, Boolean kids, String priority) {

    /** Throws IllegalArgumentException naming the first missing or unknown answer. */
    public void check() {
        require(home, "home must be apartment or house", "apartment", "house");
        require(activity, "activity must be low or high", "low", "high");
        if (kids == null) {
            throw new IllegalArgumentException("kids must be true or false");
        }
        require(priority, "priority must be apartment, activity or kids", "apartment", "activity", "kids");
    }

    private static void require(String answer, String message, String... allowed) {
        if (answer == null || !java.util.List.of(allowed).contains(answer)) {
            throw new IllegalArgumentException(message);
        }
    }

    /** True when the breed's energy fits the owner's activity level (low with low, high with high). */
    public boolean energyFits(Traits traits) {
        return traits.energy().equals(activity);
    }
}
