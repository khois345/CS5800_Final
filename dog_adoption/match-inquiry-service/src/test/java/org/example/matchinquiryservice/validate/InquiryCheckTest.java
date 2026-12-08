package org.example.matchinquiryservice.validate;

import org.example.matchinquiryservice.web.BreedClient;
import org.example.matchinquiryservice.web.InquiryRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** One test per check, plus one for how the chain passes a request on. */
public class InquiryCheckTest {
    private final BreedClient breeds = mock(BreedClient.class);

    private static InquiryRequest request(String breed, String name, String email, String contactMethod) {
        return new InquiryRequest(breed, name, email, contactMethod, null, null);
    }

    private static String failure(InquiryCheck check, InquiryRequest request) {
        return assertThrows(IllegalArgumentException.class, () -> check.check(request)).getMessage();
    }

    @Test
    void requiredFieldsRejectsAMissingBuyerName() {
        assertEquals("Buyer name is required",
                failure(new RequiredFields(null), request("beagle", " ", "ana@example.com", "email")));
    }

    @Test
    void emailFormatRejectsAnEmailWithoutADomain() {
        assertEquals("Email must look like name@example.com",
                failure(new EmailFormat(null), request("beagle", "Ana", "ana@", "email")));
    }

    @Test
    void knownContactMethodRejectsAnUnknownChannel() {
        assertEquals("Contact method must be email or log",
                failure(new KnownContactMethod(null), request("beagle", "Ana", "ana@example.com", "pigeon")));
    }

    @Test
    void breedExistsRejectsABreedThatBreedServiceDoesNotList() {
        when(breeds.exists("unicorn")).thenReturn(false);

        assertEquals("Unknown breed: unicorn",
                failure(new BreedExists(breeds, null), request("unicorn", "Ana", "ana@example.com", "email")));
    }

    @Test
    void checkPassesAValidRequestOnAndStopsAtTheFirstFailure() {
        when(breeds.exists("beagle")).thenReturn(true);
        InquiryCheck chain = new EmailFormat(new BreedExists(breeds, null));

        chain.check(request("beagle", "Ana", "ana@example.com", "email"));
        failure(chain, request("beagle", "Ana", "bad", "email"));

        verify(breeds, times(1)).exists("beagle");
    }
}
