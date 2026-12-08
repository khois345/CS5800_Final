package org.example.matchinquiryservice.match;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MatchStrategyTest {
    private final Traits pug = new Traits("pug", "small", "low", true, true);
    private final Traits husky = new Traits("husky", "large", "high", true, false);
    private final Traits chihuahua = new Traits("chihuahua", "small", "medium", false, true);

    @Test
    void apartmentFriendlyScoresSmallCalmApartmentDogsHigher() {
        QuizAnswers answers = new QuizAnswers("apartment", "low", false, "apartment");
        MatchStrategy rule = new ApartmentFriendly();

        assertTrue(rule.score(pug, answers).score() > rule.score(husky, answers).score());
    }

    @Test
    void activeOwnerScoresHighEnergyDogsHigher() {
        QuizAnswers answers = new QuizAnswers("house", "high", false, "activity");
        MatchStrategy rule = new ActiveOwner();

        assertTrue(rule.score(husky, answers).score() > rule.score(pug, answers).score());
    }

    @Test
    void familyWithKidsGivesZeroToDogsNotGoodWithKids() {
        QuizAnswers answers = new QuizAnswers("house", "low", true, "kids");
        MatchStrategy rule = new FamilyWithKids();

        assertEquals(0, rule.score(chihuahua, answers).score());
        assertTrue(rule.score(pug, answers).score() > 0);
    }
}
