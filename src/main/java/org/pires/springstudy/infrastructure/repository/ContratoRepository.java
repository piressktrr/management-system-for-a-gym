package org.pires.springstudy.infrastructure.repository;

import org.pires.springstudy.infrastructure.entity.Aluno;
import org.pires.springstudy.infrastructure.entity.Contrato;
import org.pires.springstudy.infrastructure.entity.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContratoRepository extends JpaRepository<Contrato, UUID> {
    // Recupera o contrato que será encerrado junto com a matrícula.
    Optional<Contrato> findByMatricula(Matricula matricula);

    @Query("""
    SELECT ct from Contrato  ct JOIN FETCH ct.matricula m JOIN FETCH m.aluno a WHERE m.id IN
    (
    SELECT m1.id FROM Cobranca c JOIN c.matriculaPlano cmp JOIN cmp.matricula m1
    WHERE c.dataDeVencimento < :dataAtual - 20 DAY AND c.statusCobranca = 'PENDENTE' and m1.status = 'ATIVA'
    AND c.id IN (SELECT avc.id FROM Aviso av JOIN av.cobranca avc)
    )
    ORDER BY a.nome ASC
""")
    List<Contrato> findContratosBloqueadosComAviso(@Param("dataAtual") LocalDate dataAtual);

    @Query("""
    SELECT ct from Contrato ct JOIN FETCH ct.matricula m  JOIN FETCH m.aluno a WHERE m.id IN
    (
    SELECT m1.id FROM Cobranca c JOIN c.matriculaPlano cmp JOIN cmp.matricula m1
    WHERE c.dataDeVencimento < :dataAtual - 20 DAY  AND c.statusCobranca = 'PENDENTE' and m1.status = 'ATIVA'
    and c.id not in (SELECT avc.id FROM Aviso av JOIN av.cobranca avc)
    )
    ORDER BY a.nome ASC
""")
    List<Contrato> findContratosBloqueadosSemAviso(@Param("dataAtual") LocalDate dataAtual);

    // cancelado anteriormente -> busca de alunos que já foram cancelados e podendo repetir aluno que ta ativo agora
    @Query("""
    SELECT a FROM Contrato c JOIN c.matricula m  JOIN m.aluno a WHERE c.dataEncerramento IS NOT NULL
""")
    List<Aluno> findAlunosComCancelamentoNoHistorico();

    // cancelado AGORA = data de encerramento diferente de nulo e aluno nao tem contrato ativo AGORA
    // (por causa da rematricula)
    @Query("""
    SELECT DISTINCT a FROM Contrato c JOIN c.matricula m JOIN m.aluno a WHERE c.dataEncerramento IS NOT NULl AND
    a NOT IN
    
    (SELECT a1 from Contrato c1 JOIN c1.matricula m1 JOIN m1.aluno a1 WHERE c1.dataEncerramento IS NULL )
""")
    List<Aluno> findAlunosComContratoCancelado();


    // ativo = contrato com data de encerramento nula e aluno não esta na BLOQUEADO
    // (20 dias com cobrança pendente e matricula ativa)
    @Query("""
    SELECT a FROM Contrato c JOIN c.matricula m JOIN m.aluno a WHERE c.dataEncerramento IS NULL AND a NOT IN
    (
    SELECT a1 FROM Cobranca c1 JOIN c1.matriculaPlano mp1 JOIN mp1.matricula m1 JOIN m1.aluno a1
    WHERE c1.dataDeVencimento < :dataAtual - 20 DAY AND c1.statusCobranca = 'PENDENTE' and m1.status = 'ATIVA'
    )
""")
    List<Aluno> findAlunosComContratoAtivo(@Param("dataAtual") LocalDate dataAtual);

}
