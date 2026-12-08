package org.pires.springstudy.matricula.dto.matricula;

import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;

import java.util.UUID;

public record MatriculaContratoResponse(UUID id, StatusMatricula statusMatricula) {
}
