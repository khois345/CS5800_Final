package org.example.matchinquiryservice.match;

/** Our copy of breed-service's trait JSON; services share no code. */
public record Traits(String breed, String size, String energy, boolean goodWithKids, boolean apartmentFriendly) {
}
