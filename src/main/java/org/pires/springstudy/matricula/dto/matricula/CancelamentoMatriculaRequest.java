package org.pires.springstudy.matricula.dto.matricula;

import jakarta.validation.constraints.NotBlank;


public record CancelamentoMatriculaRequest(@NotBlank String motivoCancelamento) {

}
