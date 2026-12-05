package org.pires.springstudy.infrastructure.entity.events;

import lombok.Getter;
import org.pires.springstudy.infrastructure.entity.Matricula;
import org.pires.springstudy.infrastructure.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.Plano;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class RematriculaEvent {
    Matricula matricula;
    MatriculaPlano plano;
    BigDecimal valorTaxa;
    UUID id;
    public RematriculaEvent(Matricula matricula, MatriculaPlano plano, BigDecimal valorTaxa) {
        this.matricula = matricula;
        this.plano = plano;
        this.valorTaxa = valorTaxa;
    }
}
