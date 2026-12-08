package org.example.matchinquiryservice.match;

/** Favors apartment-friendly, small, calm breeds. */
public class ApartmentFriendly implements MatchStrategy {
    @Override
    public Match score(Traits traits, QuizAnswers answers) {
        return new Match(traits.breed(), 0, "");
    }
}
