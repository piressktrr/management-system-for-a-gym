package org.pires.springstudy.dtos;

import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResponseSearch(MetodoPagamento metodoPagamento,
                                      StatusPagamento status, BigDecimal valor, LocalDateTime dataPagamento) {
}
