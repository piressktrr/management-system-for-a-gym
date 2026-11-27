package org.pires.springstudy.dtos;

import org.pires.springstudy.infrastructure.entity.Plano;

import java.time.LocalDate;

public record MatriculaPlanoResponseSearch(Plano plano, LocalDate dataInicio, LocalDate dataFim) {
}
