// com.alok.TutorMatch.exception.InsufficientCoinsException.java
package com.alok.TutorMatch.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.PAYMENT_REQUIRED)
public class InsufficientCoinsException extends RuntimeException {

    public InsufficientCoinsException(String message) {
        super(message);
    }
}