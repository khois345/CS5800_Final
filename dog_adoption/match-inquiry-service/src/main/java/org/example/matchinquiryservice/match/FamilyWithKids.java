package org.example.matchinquiryservice.match;

import java.util.ArrayList;
import java.util.List;

/** Only scores breeds that are good with kids. */
public class FamilyWithKids implements MatchStrategy {
    @Override
    public Match score(Traits traits, QuizAnswers answers) {
        if (!traits.goodWithKids()) {
            return new Match(traits.breed(), 0, "not recommended with young kids");
        }
        int score = 3;
        List<String> reasons = new ArrayList<>(List.of("good with kids"));
        if (answers.energyFits(traits)) {
            score += 1;
            reasons.add(traits.energy() + " energy like you");
        }
        if (answers.home().equals("apartment") && traits.apartmentFriendly()) {
            score += 1;
            reasons.add("fine in an apartment");
        }
        return new Match(traits.breed(), score, String.join(", ", reasons));
    }
}
