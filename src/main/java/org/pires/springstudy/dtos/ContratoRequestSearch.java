package org.pires.springstudy.dtos;

import jakarta.validation.constraints.NotBlank;
import org.pires.springstudy.infrastructure.entity.enums.StatusContrato;

public record ContratoRequestSearch(@NotBlank StatusContrato statusContrato) {
}
