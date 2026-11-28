package org.pires.springstudy.dtos.plano;

import org.pires.springstudy.infrastructure.entity.enums.TipoPlano;

import java.math.BigDecimal;


public record PlanoResponse(Long id, TipoPlano tipoPlano, BigDecimal valorPlano, Integer duracaoMeses, boolean pessoaExtra) {
}
