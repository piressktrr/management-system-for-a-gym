package org.pires.springstudy.infrastructure.exceptions;
import org.pires.springstudy.infrastructure.exceptions.PaymentRefusedException;

// 422. Pagamento recusado (RN11). Fica fora do 409 de propósito: não é conflito de estado, é a operação que foi recusada.
// O PagamentoService usa noRollbackFor com ela, para a tentativa recusada continuar gravada.
public class PaymentRefusedException extends RuntimeException {
    public PaymentRefusedException(String message) {
        super(message);
    }
}
