package org.pires.springstudy.financy.dto.pagamento;

import jakarta.validation.constraints.NotNull;
import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;

// aprovado: recusado -> pagamento recusado, cobrança pendente
// aprovado: aprovado -> pagamento paga, proxima mensalidade com a calculadora
// aprovado: dinheiro -> pagamento paga, proxima mensalidade com a caculadora

public record PagamentoRequest(@NotNull MetodoPagamento metodoPagamento, boolean aprovado) { }

