package org.example.matchinquiryservice.match;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MatchStrategyTest {
    private final Traits pug = new Traits("pug", "small", "low", true, true);
    private final Traits husky = new Traits("husky", "large", "high", true, false);
    private final Traits chihuahua = new Traits("chihuahua", "small", "medium", false, true);

    @Test
    void apartmentFriendlyScoresSmallCalmApartmentDogsHigher() {
        QuizAnswers answers = new QuizAnswers("apartment", "low", false, "any", "apartment");
        MatchStrategy rule = new ApartmentFriendly();

        assertTrue(rule.score(pug, answers).score() > rule.score(husky, answers).score());
    }

    @Test
    void apartmentFriendlyPrefersDogsGoodWithKidsWhenThereAreKids() {
        QuizAnswers answers = new QuizAnswers("apartment", "low", true, "any", "apartment");
        Traits goodWithKids = new Traits("a", "small", "low", true, true);
        Traits notGoodWithKids = new Traits("b", "small", "low", false, true);
        MatchStrategy rule = new ApartmentFriendly();

        assertTrue(rule.score(goodWithKids, answers).score() > rule.score(notGoodWithKids, answers).score());
    }

    @Test
    void activeOwnerScoresHighEnergyDogsHigher() {
        QuizAnswers answers = new QuizAnswers("house", "high", false, "any", "activity");
        MatchStrategy rule = new ActiveOwner();

        assertTrue(rule.score(husky, answers).score() > rule.score(pug, answers).score());
    }

    @Test
    void familyWithKidsGivesZeroToDogsNotGoodWithKids() {
        QuizAnswers answers = new QuizAnswers("house", "low", true, "any", "kids");
        MatchStrategy rule = new FamilyWithKids();

        assertEquals(0, rule.score(chihuahua, answers).score());
        assertTrue(rule.score(pug, answers).score() > 0);
    }

    @Test
    void rightSizeScoresThePreferredSizeHigher() {
        QuizAnswers answers = new QuizAnswers("house", "medium", false, "large", "size");
        MatchStrategy rule = new RightSize();

        assertTrue(rule.score(husky, answers).score() > rule.score(pug, answers).score());
    }
}
