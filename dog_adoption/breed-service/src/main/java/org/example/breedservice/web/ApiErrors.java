package org.example.breedservice.web;

import org.example.breedservice.source.BreedSourceException;
import org.example.breedservice.source.UnknownBreedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** Turns our exceptions into clear JSON errors instead of stack traces. */
@RestControllerAdvice
public class ApiErrors {

    @ExceptionHandler(BreedSourceException.class)
    public ResponseEntity<Map<String, String>> breedDataUnavailable(BreedSourceException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(UnknownBreedException.class)
    public ResponseEntity<Map<String, String>> unknownBreed(UnknownBreedException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }
}
