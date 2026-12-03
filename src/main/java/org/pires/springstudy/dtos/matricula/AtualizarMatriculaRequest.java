package org.pires.springstudy.dtos.matricula;

import jakarta.validation.constraints.*;


public record AtualizarMatriculaRequest(@NotNull String descricaoSaude,
                                         @NotNull @Pattern(regexp = "^\\d{2}\\s?\\d{9}$",
                                                 message = "Formato de telefone inválido") String telefone,
                                         @NotNull @Email String email) {
}
