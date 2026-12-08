package org.example.matchinquiryservice.match;

import java.util.ArrayList;
import java.util.List;

/** Favors breeds of the size the owner wants. */
public class RightSize implements MatchStrategy {
    @Override
    public Match score(Traits traits, QuizAnswers answers) {
        int score = 0;
        List<String> reasons = new ArrayList<>();
        if (answers.sizeFits(traits)) {
            score += 3;
            reasons.add(traits.size() + " like you wanted");
        }
        if (answers.energyFits(traits)) {
            score += 1;
            reasons.add(traits.energy() + " energy like you");
        }
        if (answers.kids() && traits.goodWithKids()) {
            score += 1;
            reasons.add("good with kids");
        }
        if (answers.home().equals("apartment") && traits.apartmentFriendly()) {
            score += 1;
            reasons.add("fine in an apartment");
        }
        return new Match(traits.breed(), score, String.join(", ", reasons));
    }
}
