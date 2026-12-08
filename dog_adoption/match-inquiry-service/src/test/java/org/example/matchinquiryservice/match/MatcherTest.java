package org.example.matchinquiryservice.match;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MatcherTest {
    @Test
    void topThreeKeepsTheBestThreeUnderThePriorityRule() {
        List<Traits> all = List.of(
                new Traits("pug", "small", "low", true, true),
                new Traits("husky", "large", "high", true, false),
                new Traits("boxer", "large", "high", true, false),
                new Traits("beagle", "medium", "high", true, false),
                new Traits("chihuahua", "small", "medium", false, true));

        List<Match> top = new Matcher().topThree(new QuizAnswers("house", "high", false, "any", "activity"), all);

        assertEquals(3, top.size());
        assertTrue(top.get(0).score() >= top.get(1).score());
        assertFalse(top.stream().anyMatch(m -> m.breed().equals("pug")));
    }
}
