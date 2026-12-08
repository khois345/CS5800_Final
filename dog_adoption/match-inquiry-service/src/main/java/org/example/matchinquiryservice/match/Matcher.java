package org.example.matchinquiryservice.match;

import org.springframework.stereotype.Component;

import java.util.List;

/** Picks the scoring rule from the quiz answers and keeps the best 3 breeds. */
@Component
public class Matcher {

    public List<Match> topThree(QuizAnswers answers, List<Traits> all) {
        return List.of();
    }
}
