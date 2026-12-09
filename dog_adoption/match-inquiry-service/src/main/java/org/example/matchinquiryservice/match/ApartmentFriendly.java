package org.example.matchinquiryservice.match;

import java.util.ArrayList;
import java.util.List;

/** Favors apartment-friendly, small, calm breeds; with kids, also breeds good with kids. */
public class ApartmentFriendly implements MatchStrategy {
    @Override
    public Match score(Traits traits, QuizAnswers answers) {
        int score = 0;
        List<String> reasons = new ArrayList<>();
        if (traits.apartmentFriendly()) {
            score += 3;
            reasons.add("fine in an apartment");
        }
        if (traits.size().equals("small")) {
            score += 2;
            reasons.add("small");
        } else if (traits.size().equals("medium")) {
            score += 1;
        }
        if (answers.energyFits(traits)) {
            score += 1;
            reasons.add(traits.energy() + " energy like you");
        }
        if (answers.kids() && traits.goodWithKids()) {
            score += 1;
            reasons.add("good with kids");
        }
        if (answers.sizeFits(traits)) {
            score += 1;
            reasons.add(traits.size() + " like you wanted");
        }
        return new Match(traits.breed(), score, String.join(", ", reasons));
    }
}
