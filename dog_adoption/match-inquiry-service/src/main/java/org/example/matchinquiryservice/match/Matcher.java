package org.example.matchinquiryservice.match;

import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/** Picks the scoring rule from the quiz answers and keeps the best 3 breeds. */
@Component
public class Matcher {

    public List<Match> topThree(QuizAnswers answers, List<Traits> all) {
        answers.check();
        MatchStrategy rule = strategyFor(answers.priority());
        return all.stream()
                .map(traits -> rule.score(traits, answers))
                .sorted(Comparator.comparingInt(Match::score).reversed().thenComparing(Match::breed))
                .limit(3)
                .toList();
    }

    /** The caller's answer picks the algorithm (Strategy). */
    private MatchStrategy strategyFor(String priority) {
        return switch (priority) {
            case "apartment" -> new ApartmentFriendly();
            case "activity" -> new ActiveOwner();
            case "size" -> new RightSize();
            default -> new FamilyWithKids();
        };
    }
}
