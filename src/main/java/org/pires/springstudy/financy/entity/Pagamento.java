package org.pires.springstudy.financy.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;
import org.pires.springstudy.matricula.entity.CobrancaMatricula;
import org.pires.springstudy.user.entity.Usuario;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "pagamento")
public class Pagamento {

    public Pagamento(Cobranca cobranca, CobrancaMatricula cobrancaMatricula, MetodoPagamento metodoPagamento,
                     StatusPagamento status, BigDecimal valor, LocalDateTime dataPagamento) {
        this.cobranca = cobranca;
        this.cobrancaMatricula = cobrancaMatricula;
        this.metodoPagamento = metodoPagamento;
        this.status = status;
        this.valor = valor;
        this.dataPagamento = dataPagamento;
    }

    public Pagamento(Cobranca cobranca, Usuario usuario, MetodoPagamento metodoPagamento, StatusPagamento status, BigDecimal valor, LocalDateTime dataPagamento) {
        this.cobranca = cobranca;
        this.usuario = usuario;
        this.metodoPagamento = metodoPagamento;
        this.status = status;
        this.valor = valor;
        this.dataPagamento = dataPagamento;
    }

    public Pagamento(CobrancaMatricula cobrancaMatricula, Usuario usuario, MetodoPagamento metodoPagamento, StatusPagamento status, BigDecimal valor, LocalDateTime dataPagamento) {
        this.cobrancaMatricula = cobrancaMatricula;
        this.usuario = usuario;
        this.metodoPagamento = metodoPagamento;
        this.status = status;
        this.valor = valor;
        this.dataPagamento = dataPagamento;
    }

    public Pagamento(Cobranca cobranca, MetodoPagamento metodoPagamento, StatusPagamento status, BigDecimal valor, LocalDateTime dataPagamento) {
        this.cobranca = cobranca;
        this.metodoPagamento = metodoPagamento;
        this.status = status;
        this.valor = valor;
        this.dataPagamento = dataPagamento;
    }

    public Pagamento(CobrancaMatricula cobrancaMatricula, MetodoPagamento metodoPagamento, StatusPagamento status, BigDecimal valor, LocalDateTime dataPagamento) {
        this.cobrancaMatricula = cobrancaMatricula;
        this.metodoPagamento = metodoPagamento;
        this.status = status;
        this.valor = valor;
        this.dataPagamento = dataPagamento;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cobranca")
    private Cobranca cobranca;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cobranca_matricula")
    private CobrancaMatricula cobrancaMatricula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", updatable = false)
    private Usuario usuario;


    @Column(name = "metodo_pagamento",  nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private MetodoPagamento metodoPagamento;

    @Column(name = "status_pagamento", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private StatusPagamento status;


    @Column(nullable = false, precision = 10, scale = 2, name = "valor_a_pagar")
    private BigDecimal valor;

    @Column(nullable = false, name = "data_pagamento")
    private LocalDateTime dataPagamento;
}
