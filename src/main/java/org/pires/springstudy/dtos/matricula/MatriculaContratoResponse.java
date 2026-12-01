package org.pires.springstudy.dtos.matricula;

import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;

import java.util.UUID;

public record MatriculaContratoResponse(UUID id, StatusMatricula statusMatricula) {
}
