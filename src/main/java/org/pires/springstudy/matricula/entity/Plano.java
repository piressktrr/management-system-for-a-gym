package org.pires.springstudy.matricula.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.pires.springstudy.infrastructure.entity.enums.TipoPlano;

import java.math.BigDecimal;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Table(name = "plano")
public class Plano {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(nullable = false)
    private Long id;

    @Column(nullable = false, length = 30, unique = true)
    @Enumerated(EnumType.STRING)
    private TipoPlano tipoPlano; // vou expor isso aqui pra matricula associar o idCobranca do planoId

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorPlano;

    @Column(nullable = false)
    private Integer duracaoMeses;

    @Column(nullable = false) // sim ou nao
    private boolean permitePessoaExtra;
}
