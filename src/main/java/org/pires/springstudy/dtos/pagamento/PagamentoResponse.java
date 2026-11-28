package org.pires.springstudy.dtos.pagamento;

import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;


public record PagamentoResponse(MetodoPagamento metodoPagamento, StatusPagamento statusPagamento)  {

}
