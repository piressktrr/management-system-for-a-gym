package org.pires.springstudy.financy.dto.pagamento;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


public record ComprovantePagamentoResponse (PagamentoResponse pagamentoResponse, LocalDate proximaRenovacao,
                                            LocalDateTime dataHoraPagamento, BigDecimal valorPagamento){

    public ComprovantePagamentoResponse(PagamentoResponse pagamentoResponse) {
        this(pagamentoResponse, null, null, null);
    }
}
