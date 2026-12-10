package org.pires.springstudy.matricula.dto.plano;

import jakarta.validation.constraints.NotNull;

public record AlterarPlanoRequest(@NotNull Long idPlano) {
}
