package org.pires.springstudy.dtos.registro;


import org.pires.springstudy.dtos.aluno.AlunoResponseWithoutID;
import org.pires.springstudy.dtos.cobranca.CobrancaMatriculaResponse;
import org.pires.springstudy.dtos.cobranca.CobrancaResponse;
import org.pires.springstudy.dtos.contrato.ContratoResponse;
import org.pires.springstudy.dtos.plano.MatriculaPlanoResponse;
import org.pires.springstudy.dtos.matricula.MatriculaResponse;
import org.pires.springstudy.dtos.plano.PlanoResumoResponse;

public record RegistroResponse(AlunoResponseWithoutID aluno,
                               MatriculaResponse matricula,
                               ContratoResponse contrato,
                               PlanoResumoResponse plano,
                               MatriculaPlanoResponse matriculaPlanoResponse,
                               CobrancaMatriculaResponse cobrancaMatricula,
                               CobrancaResponse cobrancaPlanoResponse) {
}
