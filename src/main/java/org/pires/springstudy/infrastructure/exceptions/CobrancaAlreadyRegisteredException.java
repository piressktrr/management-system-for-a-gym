package org.pires.springstudy.infrastructure.exceptions;

public class CobrancaAlreadyRegisteredException extends BusinessRuleException {
    public CobrancaAlreadyRegisteredException(String message) {
        super(message);
    }
}
