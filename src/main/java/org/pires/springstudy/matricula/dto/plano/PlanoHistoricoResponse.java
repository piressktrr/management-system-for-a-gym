package org.pires.springstudy.matricula.dto.plano;

import org.pires.springstudy.matricula.entity.Plano;

import java.time.LocalDate;


public record PlanoHistoricoResponse(Plano plano, LocalDate dataInicio, LocalDate dataFim) {
}
