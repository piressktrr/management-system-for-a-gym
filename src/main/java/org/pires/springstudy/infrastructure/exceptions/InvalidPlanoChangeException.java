package org.pires.springstudy.infrastructure.exceptions;

public class InvalidPlanoChangeException extends RuntimeException {
    public InvalidPlanoChangeException(String message) {
        super(message);
    }
}
