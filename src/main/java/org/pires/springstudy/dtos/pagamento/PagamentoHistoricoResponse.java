package org.pires.springstudy.dtos.pagamento;

import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public record PagamentoHistoricoResponse(MetodoPagamento metodoPagamento,
                                      StatusPagamento status, BigDecimal valor, LocalDateTime dataPagamento) {
}
