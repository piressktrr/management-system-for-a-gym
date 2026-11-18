package org.pires.springstudy.dtos;

import org.pires.springstudy.dtos.response.PagamentoResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ComprovantePagamentoResponse (PagamentoResponse pagamentoResponse, LocalDate proximaRenovacao,
                                            LocalDateTime dataHoraPagamento, BigDecimal valorPagamento){

    public ComprovantePagamentoResponse(PagamentoResponse pagamentoResponse, LocalDate proximaRenovacao,
                                        LocalDateTime dataHoraPagamento, BigDecimal valorPagamento) {
        this.pagamentoResponse = pagamentoResponse;
        this.proximaRenovacao = proximaRenovacao;
        this.dataHoraPagamento = dataHoraPagamento;
        this.valorPagamento = valorPagamento;
    }

    public ComprovantePagamentoResponse(PagamentoResponse pagamentoResponse) {
        this(pagamentoResponse, null, null, null);
    }
}
