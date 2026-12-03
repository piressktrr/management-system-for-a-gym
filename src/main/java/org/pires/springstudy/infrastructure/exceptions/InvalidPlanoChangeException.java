package org.pires.springstudy.infrastructure.exceptions;

//  409. Troca de plano não permitida (RN25). Agora herda de BusinessRuleException.
public class InvalidPlanoChangeException extends BusinessRuleException {
    public InvalidPlanoChangeException(String message) {
        super(message);
    }
}
