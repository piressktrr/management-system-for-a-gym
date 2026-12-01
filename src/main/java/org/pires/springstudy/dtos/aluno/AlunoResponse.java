package org.pires.springstudy.dtos.aluno;

import org.pires.springstudy.infrastructure.entity.enums.Sexo;

import java.util.UUID;


public record AlunoResponse(UUID id, String nome, String sobrenome, Sexo sexo) {
}
