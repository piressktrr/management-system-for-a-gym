package org.pires.springstudy.dtos.cobranca;

import org.pires.springstudy.infrastructure.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CobrancaResponseSearch(LocalDate dataDeVencimento, BigDecimal valorAPagar, StatusCobranca statusCobranca) {
}
