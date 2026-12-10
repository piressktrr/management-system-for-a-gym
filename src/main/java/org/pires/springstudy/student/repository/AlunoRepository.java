package org.pires.springstudy.student.repository;

import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.student.entity.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Regra: cada repositório devolve a própria entidade. Toda consulta que devolve Aluno mora aqui,
// mesmo que o filtro passe por cobrança, contrato ou plano.
// As consultas começam em "FROM Aluno a" e filtram com EXISTS: cada aluno aparece uma vez só,
// sem precisar de DISTINCT (antes elas começavam na cobrança/contrato e o aluno podia repetir).

@Repository
public interface AlunoRepository extends JpaRepository<Aluno, UUID> {
    List<Aluno> findAllByNome(String nome);

    Optional<Aluno> findByCpf(String cpf);


    boolean existsByCpf(String cpf);
    boolean existsByEmail(String email);
    boolean existsByTelefone(String telefone);

    boolean existsByEmailAndIdNot(String email, UUID id);

    // ---------- filtros por cobrança (antes no CobrancaRepository)

    // alunos que têm pelo menos uma cobrança com o status informado
    @Query("""
    SELECT a FROM Aluno a
    WHERE EXISTS (
        SELECT c FROM Cobranca c JOIN c.matriculaPlano mp JOIN mp.matricula m
        WHERE m.aluno = a AND c.statusCobranca = :status
    )
    """)
    List<Aluno> findAlunosByStatusCobranca(@Param("status") StatusCobranca statusCobranca);

    // alunos com cobrança no status informado e vencimento anterior a hoje
    @Query("""
    SELECT a FROM Aluno a
    WHERE EXISTS (
        SELECT c FROM Cobranca c JOIN c.matriculaPlano mp JOIN mp.matricula m
        WHERE m.aluno = a AND c.statusCobranca = :status AND c.dataDeVencimento < :dataAtual
    )
    """)
    List<Aluno> findAlunosComCobrancaVencida(@Param("status") StatusCobranca statusCobranca,
                                             @Param("dataAtual") LocalDate dataAtual);

    // contrato bloqueado: cobrança pendente há mais de 20 dias com a matrícula ainda ativa
    @Query("""
    SELECT a FROM Aluno a
    WHERE EXISTS (
        SELECT c FROM Cobranca c JOIN c.matriculaPlano mp JOIN mp.matricula m
        WHERE m.aluno = a
          AND c.dataDeVencimento < :dataAtual - 20 DAY AND c.statusCobranca = 'PENDENTE' AND m.status = 'ATIVA'
    )
    """)
    List<Aluno> findAlunosComContratoBloqueado(@Param("dataAtual") LocalDate dataAtual);

    // ---------- filtros por contrato (antes no ContratoRepository)

    // já teve algum contrato encerrado, mesmo que hoje esteja ativo de novo (rematrícula)
    @Query("""
    SELECT a FROM Aluno a
    WHERE EXISTS (
        SELECT ct FROM Contrato ct JOIN ct.matricula m
        WHERE m.aluno = a AND ct.dataEncerramento IS NOT NULL
    )
    """)
    List<Aluno> findAlunosComCancelamentoNoHistorico();

    // cancelado AGORA: tem contrato encerrado e nenhum contrato em aberto
    @Query("""
    SELECT a FROM Aluno a
    WHERE EXISTS (
        SELECT ct FROM Contrato ct JOIN ct.matricula m
        WHERE m.aluno = a AND ct.dataEncerramento IS NOT NULL
    )
    AND NOT EXISTS (
        SELECT ct1 FROM Contrato ct1 JOIN ct1.matricula m1
        WHERE m1.aluno = a AND ct1.dataEncerramento IS NULL
    )
    """)
    List<Aluno> findAlunosComContratoCancelado();

    // ativo: contrato em aberto e não bloqueado (sem cobrança pendente há mais de 20 dias com matrícula ativa)
    @Query("""
    SELECT a FROM Aluno a
    WHERE EXISTS (
        SELECT ct FROM Contrato ct JOIN ct.matricula m
        WHERE m.aluno = a AND ct.dataEncerramento IS NULL
    )
    AND NOT EXISTS (
        SELECT c FROM Cobranca c JOIN c.matriculaPlano mp JOIN mp.matricula m1
        WHERE m1.aluno = a
          AND c.dataDeVencimento < :dataAtual - 20 DAY AND c.statusCobranca = 'PENDENTE' AND m1.status = 'ATIVA'
    )
    """)
    List<Aluno> findAlunosComContratoAtivo(@Param("dataAtual") LocalDate dataAtual);

    // mesma regra do método acima, mas o banco só conta (usado no resumo: não carrega a lista inteira)
    @Query("""
    SELECT COUNT(a) FROM Aluno a
    WHERE EXISTS (
        SELECT ct FROM Contrato ct JOIN ct.matricula m
        WHERE m.aluno = a AND ct.dataEncerramento IS NULL
    )
    AND NOT EXISTS (
        SELECT c FROM Cobranca c JOIN c.matriculaPlano mp JOIN mp.matricula m1
        WHERE m1.aluno = a
          AND c.dataDeVencimento < :dataAtual - 20 DAY AND c.statusCobranca = 'PENDENTE' AND m1.status = 'ATIVA'
    )
    """)
    long countAlunosComContratoAtivo(@Param("dataAtual") LocalDate dataAtual);

    // ---------- filtro por plano (antes no MatriculaPlanoRepository)

    // alunos com o plano informado vigente (vínculo sem data de fim)
    @Query("""
    SELECT a FROM Aluno a
    WHERE EXISTS (
        SELECT mp FROM MatriculaPlano mp JOIN mp.matricula m
        WHERE m.aluno = a AND mp.plano.id = :planoId AND mp.dataFim IS NULL
    )
    """)
    List<Aluno> findAlunosByPlanoId(@Param("planoId") Long planoId);

}
