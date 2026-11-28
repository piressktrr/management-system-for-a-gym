package org.pires.springstudy.dtos.registro;


import org.pires.springstudy.dtos.aluno.AlunoRequest;
import org.pires.springstudy.dtos.contrato.ContratoRequest;
import org.pires.springstudy.dtos.plano.MatriculaPlanoRequest;
import org.pires.springstudy.dtos.matricula.MatriculaRequest;
import org.pires.springstudy.dtos.plano.PlanoRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record RegistroRequest(@Valid @NotNull AlunoRequest aluno,
                              @Valid @NotNull MatriculaRequest matricula,
                              @Valid @NotNull ContratoRequest contrato,
                              @NotNull PlanoRequest planoId,
                              @Valid @NotNull MatriculaPlanoRequest matriculaPlano) {
}
