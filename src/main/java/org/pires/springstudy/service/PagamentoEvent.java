package org.pires.springstudy.service;

import lombok.Getter;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;
import org.springframework.context.ApplicationEvent;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.UUID;

@Getter
public class PagamentoEvent {
    private Cobranca cobranca;
    private BigDecimal valor;
    private MetodoPagamento metodoPagamento;
    private StatusPagamento statusPagamento;
    private UUID id;
    public PagamentoEvent(UUID id, Cobranca cobranca, BigDecimal valor, MetodoPagamento metodoPagamento,
                          StatusPagamento statusPagamento) {
        this.cobranca = cobranca;
        this.valor = valor;
        this.metodoPagamento = metodoPagamento;
        this.statusPagamento = statusPagamento;
        this.id = id;
    }
}
