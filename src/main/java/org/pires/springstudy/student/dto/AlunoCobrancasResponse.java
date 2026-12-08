package org.pires.springstudy.student.dto;

import org.pires.springstudy.financy.dto.cobranca.CobrancaResponseSearch;
import org.pires.springstudy.infrastructure.entity.enums.Sexo;

import java.util.List;
import java.util.UUID;


public record AlunoCobrancasResponse (UUID id, String nome, String sobrenome, Sexo sexo, List<CobrancaResponseSearch> cobrancas) {
}
