package org.pires.springstudy.dtos.resumo;

public record ResumoResponse(long quantidadeAlunos,
                             long quantidadeContratosAtivos,
                             long quantidadeContratosBloqueados,
                             long quantidadeCobrancasPendentes) {
}
