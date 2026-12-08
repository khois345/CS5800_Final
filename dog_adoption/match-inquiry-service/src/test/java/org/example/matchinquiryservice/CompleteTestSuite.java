package org.example.matchinquiryservice;

import org.example.matchinquiryservice.inquiry.InquiryBuilderTest;
import org.example.matchinquiryservice.inquiry.InquiryPublisherTest;
import org.example.matchinquiryservice.inquiry.InquiryStoreTest;
import org.example.matchinquiryservice.match.MatchStrategyTest;
import org.example.matchinquiryservice.match.MatcherTest;
import org.example.matchinquiryservice.validate.InquiryCheckTest;
import org.example.matchinquiryservice.web.BreedClientTest;
import org.example.matchinquiryservice.web.CorsTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/** Runs every match-inquiry-service unit and acceptance test; run it before and after each refactoring step. */
@Suite
@SelectClasses({
        // Unit tests
        MatchStrategyTest.class,
        MatcherTest.class,
        BreedClientTest.class,
        CorsTest.class,
        InquiryBuilderTest.class,
        InquiryStoreTest.class,
        InquiryPublisherTest.class,
        InquiryCheckTest.class,

        // Acceptance tests, one class per use case
        UC3TakeQuizAcceptanceTest.class,
        UC4SendInquiryAcceptanceTest.class
})
public class CompleteTestSuite {
}
