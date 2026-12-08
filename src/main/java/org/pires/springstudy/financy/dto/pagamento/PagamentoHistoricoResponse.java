package org.pires.springstudy.financy.dto.pagamento;

import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public record PagamentoHistoricoResponse(TipoCobranca tipoCobranca, MetodoPagamento metodoPagamento,
                                         StatusPagamento status, BigDecimal valor, LocalDateTime dataPagamento) {
}
