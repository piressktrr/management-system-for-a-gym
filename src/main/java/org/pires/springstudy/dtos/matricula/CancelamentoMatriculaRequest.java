package org.pires.springstudy.dtos.matricula;

import jakarta.validation.constraints.NotBlank;


public record CancelamentoMatriculaRequest(@NotBlank String motivoCancelamento) {

}
