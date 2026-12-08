package org.example.matchinquiryservice.validate;

import org.example.matchinquiryservice.web.InquiryRequest;

/**
 * Pattern: Chain of Responsibility.
 * Why: an inquiry goes through several checks whose order matters (cheap local checks before the network
 * call to breed-service); each check either rejects the request or passes it to the next one, so a check
 * can be added, removed or moved without touching the others or the controller.
 * Abstract class (is-a): every check shares the passing-on code. The next check is passed in (aggregation).
 */
public abstract class InquiryCheck {
    private final InquiryCheck next;

    /** next is the check to run after this one; null ends the chain. */
    protected InquiryCheck(InquiryCheck next) {
        this.next = next;
    }

    /** Throws IllegalArgumentException at the first check that fails; the rest of the chain is skipped. */
    public final void check(InquiryRequest request) {
        verify(request);
        if (next != null) {
            next.check(request);
        }
    }

    /** This check's own rule; throws IllegalArgumentException with a message for the buyer. */
    protected abstract void verify(InquiryRequest request);
}
