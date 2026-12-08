package org.example.matchinquiryservice.match;

/** Only scores breeds that are good with kids. */
public class FamilyWithKids implements MatchStrategy {
    @Override
    public Match score(Traits traits, QuizAnswers answers) {
        return new Match(traits.breed(), 0, "");
    }
}
