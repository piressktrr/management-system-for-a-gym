package org.pires.springstudy.matricula.dto.contrato;

import org.pires.springstudy.matricula.dto.matricula.MatriculaContratoResponse;

import java.time.LocalDateTime;

public record ContratoResponseSearch(MatriculaContratoResponse matricula, LocalDateTime dataAssinatura,
                                     String assinatura, String nomeAluno, String sobrenomeAluno, boolean avisoRegistrado) {
}
