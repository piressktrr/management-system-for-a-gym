package org.pires.springstudy.infrastructure.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Audited;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Audited
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "comprovante_pagamento")
public class ComprovantePagamento {
    public ComprovantePagamento(Pagamento pagamento, LocalDate proximaRenovacao, LocalDateTime dataHoraPagamento,
                                BigDecimal valorPagamento) {
        this.pagamento = pagamento;
        this.proximaRenovacao = proximaRenovacao;
        this.dataHoraPagamento = dataHoraPagamento;
        this.valorPagamento = valorPagamento;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_pagamento", nullable = false, unique = true)
    private Pagamento pagamento;

    @Column(updatable = false, nullable = false, columnDefinition = "varchar(100) default 'Obrigado pela confiança em nossa academia!!'")
    private  String textoAgradecimento = "Obrigado pela confiança em nossa academia!!";

    @Column(updatable = false)
    private LocalDate proximaRenovacao;

    @Column(updatable = false, nullable = false)
    private LocalDateTime dataHoraPagamento;

    @Column(updatable = false, nullable = false, precision = 10, scale = 2)
    private BigDecimal valorPagamento;

    @Column(updatable = false, nullable = false, columnDefinition = "varchar(100) default '64.261.115/0001-12'")
    private String cnpjAcademia = "64.261.115/0001-12"; //cnpj ficticio


}
