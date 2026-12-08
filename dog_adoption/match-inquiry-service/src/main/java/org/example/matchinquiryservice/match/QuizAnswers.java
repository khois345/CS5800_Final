package org.example.matchinquiryservice.match;

/**
 * home: apartment or house; activity: low, medium or high; kids: true or false;
 * size: small, medium, large or any (missing means any); priority: apartment, activity, kids or size.
 */
public record QuizAnswers(String home, String activity, Boolean kids, String size, String priority) {

    public QuizAnswers {
        size = size == null ? "any" : size;
    }

    /** Throws IllegalArgumentException naming the first missing or unknown answer. */
    public void check() {
        require(home, "home must be apartment or house", "apartment", "house");
        require(activity, "activity must be low, medium or high", "low", "medium", "high");
        if (kids == null) {
            throw new IllegalArgumentException("kids must be true or false");
        }
        require(size, "size must be small, medium, large or any", "small", "medium", "large", "any");
        require(priority, "priority must be apartment, activity, kids or size", "apartment", "activity", "kids", "size");
    }

    private static void require(String answer, String message, String... allowed) {
        if (answer == null || !java.util.List.of(allowed).contains(answer)) {
            throw new IllegalArgumentException(message);
        }
    }

    /** True when the breed's energy fits the owner's activity level (the same level: low, medium or high). */
    public boolean energyFits(Traits traits) {
        return traits.energy().equals(activity);
    }

    /** True when the owner named a size and the breed has it; "any" never counts as a fit. */
    public boolean sizeFits(Traits traits) {
        return traits.size().equals(size);
    }
}
