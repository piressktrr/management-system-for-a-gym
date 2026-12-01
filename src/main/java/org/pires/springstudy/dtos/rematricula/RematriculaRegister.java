package org.pires.springstudy.dtos.rematricula;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RematriculaRegister (@NotNull UUID alunoId, @NotNull Long planoId) {
}
