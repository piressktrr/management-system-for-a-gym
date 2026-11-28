package org.pires.springstudy.infrastructure.exceptions;

//  409. Pagamento de cobrança cujo plano já foi encerrado.
public class InvalidPaymentException extends BusinessRuleException {
    public InvalidPaymentException(String message) {
        super(message);
    }
}
