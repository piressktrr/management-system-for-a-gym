package org.pires.springstudy.student.dto.registro;


import org.pires.springstudy.student.dto.AlunoRequest;
import org.pires.springstudy.matricula.dto.contrato.ContratoRequest;
import org.pires.springstudy.matricula.dto.matricula.MatriculaRequest;
import org.pires.springstudy.matricula.dto.plano.PlanoRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record RegistroRequest(@Valid @NotNull AlunoRequest aluno,
                              @Valid @NotNull MatriculaRequest matricula,
                              @Valid @NotNull ContratoRequest contrato,
                              @NotNull PlanoRequest planoId) {
}
