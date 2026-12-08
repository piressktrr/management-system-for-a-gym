package org.pires.springstudy.matricula.dto.plano;

import org.pires.springstudy.infrastructure.entity.enums.TipoPlano;

import java.math.BigDecimal;


public record PlanoResumoResponse(TipoPlano tipoPlano, BigDecimal valorPlano) {
}
