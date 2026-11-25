package org.pires.springstudy.infrastructure.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Audited;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Audited
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name = "cobranca_matricula")
public class CobrancaMatricula {
    // criei essa classe pra desacoplar tudo da cobranca,
    // acho que nao funcionar os dois tipos de taxas estarem em 1 tipo de cobranca só


    public CobrancaMatricula(Matricula matricula, LocalDate dataDaCobranca, BigDecimal valorAPagar, TipoCobranca tipoCobranca, StatusCobranca statusCobranca) {
        this.matricula = matricula;
        this.dataDaCobranca = dataDaCobranca;
        this.valorAPagar = valorAPagar;
        this.tipoCobranca = tipoCobranca;
        this.statusCobranca = statusCobranca;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "id_matricula")
    private Matricula matricula;

    @Column(nullable = false, name = "data_cobranca")
    private LocalDate dataDaCobranca;


    @Column(nullable = false, precision = 10, scale = 2, name = "valor_a_pagar")
    private BigDecimal valorAPagar;


    @Column(nullable = false, length = 30, name = "tipo_cobranca")
    @Enumerated(EnumType.STRING)
    private TipoCobranca tipoCobranca;


    @Column(nullable = false, length = 30, name = "status_cobranca")
    @Enumerated(EnumType.STRING)
    private StatusCobranca statusCobranca;
}
