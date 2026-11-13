package org.pires.springstudy.dtos.response.alunoRegister;

import org.pires.springstudy.dtos.response.CobrancaPlanoResponse;

public record RegisterResponse(AlunoResponse aluno,
                               MatriculaResponse matricula,
                               ContratoResponse contrato,
                               PlanoResponse plano,
                               MatriculaPlanoResponse matriculaPlanoResponse,
                               CobrancaMatriculaResponse cobrancaMatricula,
                               CobrancaPlanoResponse cobrancaPlanoResponse) {
}
