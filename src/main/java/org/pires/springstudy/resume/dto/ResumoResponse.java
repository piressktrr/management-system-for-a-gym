package org.pires.springstudy.resume.dto;

public record ResumoResponse(long quantidadeAlunos,
                             long quantidadeContratosAtivos,
                             long quantidadeContratosBloqueados,
                             long quantidadeCobrancasPendentes) {
}
