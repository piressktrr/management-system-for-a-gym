package org.pires.springstudy.student.dto;

import org.pires.springstudy.infrastructure.entity.enums.Sexo;


public record AlunoResponseWithoutID(String nome, String sobrenome, Sexo sexo) {
}
