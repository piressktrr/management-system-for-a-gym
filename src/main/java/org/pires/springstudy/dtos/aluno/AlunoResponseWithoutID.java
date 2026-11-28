package org.pires.springstudy.dtos.aluno;

import org.pires.springstudy.infrastructure.entity.enums.Sexo;


public record AlunoResponseWithoutID(String nome, String sobrenome, Sexo sexo) {
}
