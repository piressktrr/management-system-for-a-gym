package org.pires.springstudy.financy.dto.cobranca;

import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CobrancaResponseSearch(UUID id, LocalDate dataDeVencimento, BigDecimal valorAPagar, StatusCobranca statusCobranca) {
}
