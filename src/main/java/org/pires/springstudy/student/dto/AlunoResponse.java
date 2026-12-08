package org.pires.springstudy.student.dto;

import org.pires.springstudy.infrastructure.entity.enums.Sexo;

import java.util.UUID;


public record AlunoResponse(UUID id, String nome, String sobrenome, Sexo sexo) {
}
