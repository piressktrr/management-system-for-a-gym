package org.pires.springstudy.dtos.request;

import jakarta.validation.constraints.NotBlank;
import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;

import java.util.UUID;
// aprovado: recusado -> pagamento recusado, cobrança pendente
// aprovado: aprovado -> pagamento paga, proxima mensalidade com a calculadora
// aprovado: dinheiro -> pagamento paga, proxima mensalidade com a caculadora
public record PagamentoRequest(UUID idCobranca, @NotBlank MetodoPagamento metodoPagamento,  boolean aprovado) {



}
