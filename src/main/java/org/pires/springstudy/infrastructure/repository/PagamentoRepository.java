package org.pires.springstudy.infrastructure.repository;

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
    SELECT * FROM pagamento
        JOIN public.cobranca c ON pagamento.id_cobranca = c.id
        JOIN public.matricula_plano mp ON mp.id = c.id_matricula_plano
        JOIN public.matricula m ON m.id = mp.id_matricula
        JOIN public.aluno a ON a.id = m.id_aluno
        WHERE a.id = :id
    """)
    List<Pagamento> findPagamentoByAluno(@Param("idAluno") UUID id);

}
