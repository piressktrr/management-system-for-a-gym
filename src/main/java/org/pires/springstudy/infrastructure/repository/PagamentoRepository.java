package org.pires.springstudy.infrastructure.repository;

import org.pires.springstudy.infrastructure.entity.Aluno;
import org.pires.springstudy.infrastructure.entity.Pagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, UUID> {

    @NativeQuery("""
    SELECT pagamentos FROM pagamento pagamentos
        JOIN cobranca cobrancas ON  pagamentos.id_cobranca = cobrancas.id
        JOIN matricula_plano matriculas_planos ON cobrancas.id_matricula_plano = matriculas_planos.id
        JOIN matricula matriculas ON matriculas_planos.id_matricula = matriculas.id
        JOIN aluno alunos ON matriculas.id_aluno = alunos.id
    WHERE alunos.id = :id
""")
    List<Pagamento> findAllByAluno(@Param("id") UUID id);


}
