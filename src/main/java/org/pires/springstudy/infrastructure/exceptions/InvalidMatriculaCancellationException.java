package org.pires.springstudy.infrastructure.exceptions;

//  409. Agora herda de BusinessRuleException.
public class InvalidMatriculaCancellationException extends BusinessRuleException {
    public InvalidMatriculaCancellationException(String message) {
        super(message);
    }
}
