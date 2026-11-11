package org.pires.springstudy.dtos.response.alunoRegister;

import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;

import java.util.UUID;

public record CobrancaMatriculaResponse(UUID id, TipoCobranca tipoCobranca, StatusCobranca statusCobranca) {
}
