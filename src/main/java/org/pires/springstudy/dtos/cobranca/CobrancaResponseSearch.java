package org.pires.springstudy.dtos.cobranca;

import org.pires.springstudy.infrastructure.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CobrancaResponseSearch(UUID id, LocalDate dataDeVencimento, BigDecimal valorAPagar, StatusCobranca statusCobranca) {
}
