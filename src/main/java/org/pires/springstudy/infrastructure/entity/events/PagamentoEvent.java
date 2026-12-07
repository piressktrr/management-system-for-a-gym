package org.pires.springstudy.infrastructure.entity.events;

import lombok.Getter;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class PagamentoEvent {
    private UUID id;
    private TipoCobranca cobranca;
    private BigDecimal valor;
    private MetodoPagamento metodoPagamento;
    private StatusPagamento statusPagamento;

    public PagamentoEvent(UUID id, TipoCobranca cobranca, BigDecimal valor, MetodoPagamento metodoPagamento, StatusPagamento statusPagamento) {
        this.id = id;
        this.cobranca = cobranca;
        this.valor = valor;
        this.metodoPagamento = metodoPagamento;
        this.statusPagamento = statusPagamento;
    }
}
