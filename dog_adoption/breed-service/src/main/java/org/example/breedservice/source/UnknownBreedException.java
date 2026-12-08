package org.example.breedservice.source;

public class UnknownBreedException extends RuntimeException {
    public UnknownBreedException(String breed) {
        super("Unknown breed: " + breed);
    }
}
