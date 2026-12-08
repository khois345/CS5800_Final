package org.example.breedservice.source;

/** Our own unchecked exception, so callers never see the HTTP library's exceptions. */
public class BreedSourceException extends RuntimeException {
    public BreedSourceException(String message, Throwable cause) {
        super(message, cause);
    }
}
