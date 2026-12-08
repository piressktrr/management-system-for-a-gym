package org.pires.springstudy.financy.dto.cobranca;

import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;

import java.util.UUID;


public record CobrancaMatriculaResponse(UUID id, TipoCobranca tipoCobranca, StatusCobranca statusCobranca) {
}
