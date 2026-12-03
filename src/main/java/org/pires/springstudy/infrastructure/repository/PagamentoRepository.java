package org.pires.springstudy.infrastructure.repository;

import org.pires.springstudy.infrastructure.entity.Aluno;
import org.pires.springstudy.infrastructure.entity.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, UUID> {
// LEFT JOIN PARA PEGAR TUDO DA TABELA ESQUERDA E SÓ OS CORRESPONDENTES DA DIREITA
    // OR PARA CASO NAO ACHAR COBRANCAS DE MENSALIDADE PROCURAR COBRANCAS MATRICULAS
    @Query("""
                SELECT pagamentos FROM  Pagamento pagamentos
                    LEFT JOIN pagamentos.cobranca cobrancas
                    LEFT JOIN cobrancas.matriculaPlano matriculas_planos
                    LEFT JOIN matriculas_planos.matricula matriculas
                    LEFT JOIN matriculas.aluno alunos
                WHERE alunos.id = :id
                             or pagamentos in
                (SELECT pagamentos2 FROM Pagamento  pagamentos2
                LEFT JOIN pagamentos2.cobrancaMatricula cm
                LEFT JOIN cm.matricula m
                LEFT JOIN m.aluno a
                WHERE a.id = :id)
            """)
    List<Pagamento> findAllPagamentoByAlunoId(@Param("id") UUID id);


}
