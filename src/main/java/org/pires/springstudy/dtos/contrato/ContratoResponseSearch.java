package org.pires.springstudy.dtos.contrato;

import org.pires.springstudy.dtos.matricula.MatriculaAlunoResponse;
import org.pires.springstudy.dtos.matricula.MatriculaContratoResponse;
import org.pires.springstudy.dtos.matricula.MatriculaResponse;
import org.pires.springstudy.dtos.plano.MatriculaPlanoResponse;
import org.pires.springstudy.infrastructure.entity.Matricula;

import java.time.LocalDateTime;

public record ContratoResponseSearch(MatriculaContratoResponse matricula, LocalDateTime dataAssinatura,
                                     String assinatura, String nomeAluno, String sobrenomeAluno, boolean avisoRegistrado) {
}
