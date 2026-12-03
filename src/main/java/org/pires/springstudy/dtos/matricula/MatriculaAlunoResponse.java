package org.pires.springstudy.dtos.matricula;


import org.pires.springstudy.dtos.aluno.AlunoResponse;
import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;

import java.time.LocalDateTime;
import java.util.UUID;


public record MatriculaAlunoResponse(UUID idMatricula, AlunoResponse aluno, LocalDateTime dataMatricula, StatusMatricula status) {
}
