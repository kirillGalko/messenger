package com.example.messenger.exceptions;

public class IncorrectUserException extends RuntimeException {

    public IncorrectUserException(String message) {
        super(message);
    }
}
