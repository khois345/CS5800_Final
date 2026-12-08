package org.example.matchinquiryservice.match;

import java.util.ArrayList;
import java.util.List;

/** Favors high-energy breeds for active owners. */
public class ActiveOwner implements MatchStrategy {
    @Override
    public Match score(Traits traits, QuizAnswers answers) {
        int score = 0;
        List<String> reasons = new ArrayList<>();
        if (traits.energy().equals("high")) {
            score += 3;
            reasons.add("high energy");
        } else if (traits.energy().equals("medium")) {
            score += 1;
        }
        if (answers.kids() && traits.goodWithKids()) {
            score += 1;
            reasons.add("good with kids");
        }
        if (answers.home().equals("apartment") && traits.apartmentFriendly()) {
            score += 1;
            reasons.add("fine in an apartment");
        }
        if (answers.sizeFits(traits)) {
            score += 1;
            reasons.add(traits.size() + " like you wanted");
        }
        return new Match(traits.breed(), score, String.join(", ", reasons));
    }
}
