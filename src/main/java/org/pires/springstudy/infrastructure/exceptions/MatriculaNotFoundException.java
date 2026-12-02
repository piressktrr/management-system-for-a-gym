package org.pires.springstudy.infrastructure.exceptions;

public class MatriculaNotFoundException extends ResourceNotFoundException {
    public MatriculaNotFoundException(String message) {
        super(message);
    }
}
