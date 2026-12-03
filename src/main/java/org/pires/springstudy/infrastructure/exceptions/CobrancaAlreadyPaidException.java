package org.pires.springstudy.infrastructure.exceptions;
import org.pires.springstudy.infrastructure.exceptions.BusinessRuleException;
import org.pires.springstudy.infrastructure.exceptions.CobrancaAlreadyPaidException;

//  409. Cobrança já paga.
public class CobrancaAlreadyPaidException extends BusinessRuleException {
    public CobrancaAlreadyPaidException(String message) {
        super(message);
    }
}
