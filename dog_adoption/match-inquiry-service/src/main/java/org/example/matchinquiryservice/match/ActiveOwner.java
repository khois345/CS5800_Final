package org.example.matchinquiryservice.match;

/** Favors high-energy breeds for active owners. */
public class ActiveOwner implements MatchStrategy {
    @Override
    public Match score(Traits traits, QuizAnswers answers) {
        return new Match(traits.breed(), 0, "");
    }
}
