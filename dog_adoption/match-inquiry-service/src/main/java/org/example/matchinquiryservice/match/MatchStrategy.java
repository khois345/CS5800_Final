package org.example.matchinquiryservice.match;

/**
 * Pattern: Strategy.
 * Why: the rule used to score breeds depends on what matters most to the person, chosen at run time
 * from their quiz answer; a new rule is one new class.
 */
public interface MatchStrategy {
    Match score(Traits traits, QuizAnswers answers);
}
