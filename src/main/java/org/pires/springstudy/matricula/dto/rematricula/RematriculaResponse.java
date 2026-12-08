package org.pires.springstudy.matricula.dto.rematricula;

import org.pires.springstudy.student.dto.AlunoResponseWithoutID;
import org.pires.springstudy.financy.dto.cobranca.CobrancaMatriculaResponse;
import org.pires.springstudy.financy.dto.cobranca.CobrancaResponse;
import org.pires.springstudy.matricula.dto.contrato.ContratoResponse;
import org.pires.springstudy.matricula.dto.matricula.MatriculaResponse;
import org.pires.springstudy.matricula.dto.plano.MatriculaPlanoResponse;
import org.pires.springstudy.matricula.dto.plano.PlanoResumoResponse;

public record RematriculaResponse(AlunoResponseWithoutID aluno,
                                 MatriculaResponse matricula,
                                 ContratoResponse contrato,
                                 PlanoResumoResponse plano,
                                 MatriculaPlanoResponse matriculaPlanoResponse,
                                 CobrancaMatriculaResponse cobrancaMatricula,
                                 CobrancaResponse cobrancaPlanoResponse) {
}
