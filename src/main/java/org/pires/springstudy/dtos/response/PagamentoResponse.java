package org.pires.springstudy.dtos.response;

import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;

import java.math.BigDecimal;

public record PagamentoResponse(MetodoPagamento metodoPagamento, StatusPagamento statusPagamento, BigDecimal valor)  {

}
