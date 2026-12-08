package org.pires.springstudy.financy.dto.pagamento;

import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;


public record PagamentoResponse(MetodoPagamento metodoPagamento, StatusPagamento statusPagamento)  {

}
