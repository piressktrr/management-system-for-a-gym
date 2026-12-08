package org.pires.springstudy.matricula.dto.rematricula;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RematriculaRegister (@NotNull UUID alunoId, @NotNull Long planoId, @NotBlank String assinaturaAluno,
                                   @NotEmpty String descricaoSaude) {
}
