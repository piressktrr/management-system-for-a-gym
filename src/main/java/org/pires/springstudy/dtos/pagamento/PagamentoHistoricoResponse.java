package org.pires.springstudy.dtos.pagamento;

import org.pires.springstudy.dtos.cobranca.CobrancaResponseSearch;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public record PagamentoHistoricoResponse(TipoCobranca tipoCobranca1, TipoCobranca tipoCobranca2, MetodoPagamento metodoPagamento,
                                         StatusPagamento status, BigDecimal valor, LocalDateTime dataPagamento) {
}
