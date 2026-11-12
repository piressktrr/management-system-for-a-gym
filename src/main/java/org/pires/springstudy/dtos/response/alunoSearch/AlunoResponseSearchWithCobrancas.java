package org.pires.springstudy.dtos.response.alunoSearch;

import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.enums.Sexo;

import java.util.List;
import java.util.UUID;

public record AlunoResponseSearchWithCobrancas (UUID id, String nome, String sobrenome, Sexo sexo, List<Cobranca> cobrancas) {
}
