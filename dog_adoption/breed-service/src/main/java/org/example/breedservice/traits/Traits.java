package org.example.breedservice.traits;

/** Our own breed data; Dog CEO only has names and photos. */
public record Traits(String breed, String size, String energy, boolean goodWithKids, boolean apartmentFriendly) {
}
