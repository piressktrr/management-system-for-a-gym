package org.pires.springstudy.dtos.aluno;

import org.pires.springstudy.dtos.cobranca.CobrancaResponseSearch;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.enums.Sexo;

import java.util.List;
import java.util.UUID;


public record AlunoCobrancasResponse (UUID id, String nome, String sobrenome, Sexo sexo, List<CobrancaResponseSearch> cobrancas) {
}
