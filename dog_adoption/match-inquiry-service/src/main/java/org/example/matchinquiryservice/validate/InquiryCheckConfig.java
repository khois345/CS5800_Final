package org.example.matchinquiryservice.validate;

import org.example.matchinquiryservice.web.BreedClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Builds the inquiry checks in order; to change the order or add a check, change only this method. */
@Configuration
public class InquiryCheckConfig {

    @Bean
    InquiryCheck inquiryChecks(BreedClient breeds) {
        return new RequiredFields(
                new EmailFormat(
                        new KnownContactMethod(
                                new BreedExists(breeds, null))));
    }
}
