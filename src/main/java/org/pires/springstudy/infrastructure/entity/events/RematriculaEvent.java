package org.pires.springstudy.infrastructure.entity.events;

import lombok.Getter;
import org.pires.springstudy.infrastructure.entity.Matricula;
import org.pires.springstudy.infrastructure.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.Plano;
import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;
import org.pires.springstudy.infrastructure.entity.enums.TipoPlano;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class RematriculaEvent {
    UUID id;
    StatusMatricula matricula;
    TipoPlano plano;
    BigDecimal valorTaxa;

    public RematriculaEvent(UUID id, StatusMatricula matricula, TipoPlano plano, BigDecimal valorTaxa) {
        this.id = id;
        this.matricula = matricula;
        this.plano = plano;
        this.valorTaxa = valorTaxa;
    }
}
