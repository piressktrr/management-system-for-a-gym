package org.pires.springstudy.infrastructure.exceptions;

// BASE 409. O pedido é válido, mas conflita com o estado atual (regra de negócio). Específicas herdam desta.
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
