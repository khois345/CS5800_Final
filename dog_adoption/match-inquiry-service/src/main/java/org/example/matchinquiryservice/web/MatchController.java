package org.example.matchinquiryservice.web;

import org.example.matchinquiryservice.match.Match;
import org.example.matchinquiryservice.match.Matcher;
import org.example.matchinquiryservice.match.QuizAnswers;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MatchController {
    private final Matcher matcher;
    private final BreedClient breeds;

    public MatchController(Matcher matcher, BreedClient breeds) {
        this.matcher = matcher;
        this.breeds = breeds;
    }

    @PostMapping("/api/matches")
    public List<Match> matches(@RequestBody QuizAnswers answers) {
        return matcher.topThree(answers, breeds.traits());
    }
}
