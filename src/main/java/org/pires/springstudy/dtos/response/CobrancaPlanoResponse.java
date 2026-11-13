package org.pires.springstudy.dtos.response;

import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;

import java.util.UUID;

public record CobrancaPlanoResponse(UUID id, TipoCobranca tipoCobranca, StatusCobranca statusCobranca) {
}
