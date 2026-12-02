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

    @Query("""
    SELECT pagamentos FROM  Pagamento pagamentos
        LEFT JOIN pagamentos.cobrancaMatricula cobrancaMatricula
        LEFT JOIN pagamentos.cobranca cobrancas
        JOIN cobrancas.matriculaPlano matriculas_planos
        JOIN matriculas_planos.matricula matriculas
        JOIN matriculas.aluno alunos
    WHERE alunos.id = :id
""")
    List<Pagamento> findAllPagamentoByAlunoId(@Param("id") UUID id);


}
