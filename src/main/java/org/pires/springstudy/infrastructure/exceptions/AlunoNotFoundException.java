package org.pires.springstudy.infrastructure.exceptions;

// [refactor] 404. Agora herda de ResourceNotFoundException.
public class AlunoNotFoundException extends ResourceNotFoundException {
    public AlunoNotFoundException(String message) {
        super(message);
    }
}
