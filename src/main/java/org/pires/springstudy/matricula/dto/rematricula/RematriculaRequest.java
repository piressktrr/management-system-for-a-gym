package org.pires.springstudy.matricula.dto.rematricula;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

// Corpo do POST /alunos/{alunoId}/matriculas. O alunoId vem da URL

public record RematriculaRequest(@NotNull Long planoId, @NotBlank String assinaturaAluno,
                                 @NotEmpty String descricaoSaude) {
}
