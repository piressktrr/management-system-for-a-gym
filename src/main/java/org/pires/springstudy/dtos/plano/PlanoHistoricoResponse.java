package org.pires.springstudy.dtos.plano;

import org.pires.springstudy.infrastructure.entity.Plano;

import java.time.LocalDate;


public record PlanoHistoricoResponse(Plano plano, LocalDate dataInicio, LocalDate dataFim) {
}
