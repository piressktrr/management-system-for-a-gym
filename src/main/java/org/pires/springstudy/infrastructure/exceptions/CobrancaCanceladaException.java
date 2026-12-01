package org.pires.springstudy.infrastructure.exceptions;

// 409. Cobrança cancelada não pode ser paga.
public class CobrancaCanceladaException extends BusinessRuleException {
    public CobrancaCanceladaException(String message) {
        super(message);
    }
}
