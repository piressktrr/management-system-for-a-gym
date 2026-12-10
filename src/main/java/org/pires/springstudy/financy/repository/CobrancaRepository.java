package org.pires.springstudy.financy.repository;


import org.pires.springstudy.student.entity.Aluno;
import org.pires.springstudy.financy.entity.Cobranca;
import org.pires.springstudy.matricula.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface CobrancaRepository extends JpaRepository<Cobranca, UUID> {

    // Busca somente pendências da matrícula solicitada, não cobranças de outros alunos.
    // O nome percorre os campos Java:
    // `Cobranca.idMatriculaPlano → MatriculaPlano.matricula → Matricula.idCobranca`,
    // e restringe a consulta às cobranças com o status informado.
    List<Cobranca> findAllByMatriculaPlano_Matricula_IdAndStatusCobranca(
            UUID matriculaId,
            StatusCobranca statusCobranca);

        
    List<Cobranca> findAllByMatriculaPlano_Matricula_Aluno_Cpf(String cpf);

    List<Cobranca> findAllByMatriculaPlano_Matricula_Aluno_Id(UUID alunoId);

    List<Cobranca> findByMatriculaPlano(MatriculaPlano matriculaPlano);

    @Query("""
    SELECT c FROM Cobranca c JOIN FETCH c.matriculaPlano mp JOIN FETCH mp.matricula m JOIN FETCH m.aluno a
    WHERE c.dataDeVencimento < :dataAtual - 20 DAY AND c.statusCobranca = 'PENDENTE' and m.status = 'ATIVA' and
    c.id NOT IN (SELECT avc.id FROM Aviso av JOIN av.cobranca avc)
    ORDER BY a.nome ASC
    """)
    List<Cobranca> findCobrancaComContratoBloqueadoSemEstaremEmAviso(@Param("dataAtual") LocalDate dataAtual);


    @Query("""
    SELECT c FROM Cobranca c JOIN FETCH c.matriculaPlano mp JOIN FETCH mp.matricula m JOIN FETCH m.aluno a
    WHERE c.dataDeVencimento < :dataAtual - 50 DAY AND c.statusCobranca = 'PENDENTE' and m.status = 'ATIVA'
    ORDER BY a.nome ASC
    """)
    List<Cobranca> findCobrancaComMatriculaAtivaParaSeremCanceladas(@Param("dataAtual") LocalDate limite);

    @Query("""
        SELECT DISTINCT a
        FROM Cobranca c
        JOIN c.matriculaPlano mp
        JOIN mp.matricula m
        JOIN m.aluno a
        WHERE c.statusCobranca = :status
        """)
        // faz um query passando parametro de status para retornar uma lista de alunos com o status da cobrança
    // fazendo varios joins e usando distinct para nao retornar alunos repetidos caso ele tenha mais de uma cobrança
    // com aql status
    List<Aluno> findAlunosByStatusCobranca(@Param("status") StatusCobranca statusCobranca);



    @Query("""
        SELECT DISTINCT a
        FROM Cobranca c
        JOIN c.matriculaPlano mp
        JOIN mp.matricula m
        JOIN m.aluno a
        WHERE c.statusCobranca = :status AND c.dataDeVencimento < :dataAtual
        """)
        // faz um query passando parametro de status para retornar uma lista de alunos com o status da cobrança pendente
        // e data anterior a atual
        // fazendo varios joins e usando distinct para nao retornar alunos repetidos caso ele tenha mais de uma cobrança
        // com aquele status
    List<Aluno> findAlunosComCobrancaVencida(
            @Param("status") StatusCobranca statusCobranca,
            @Param("dataAtual") LocalDate localDate);



    // busca alunos que tao com o contrato bloqueado, pq o status ta pendente, matricula ativa
    // e sem pagar a 20 dias a cobrança
    @Query("""
    SELECT DISTINCT a FROM Cobranca c JOIN c.matriculaPlano mp JOIN mp.matricula m JOIN m.aluno a
    WHERE c.dataDeVencimento < :dataAtual - 20 DAY AND c.statusCobranca = 'PENDENTE' and m.status = 'ATIVA'
""")
    List<Aluno> findAlunosComContratoBloqueado(@Param("dataAtual") LocalDate dataAtual);

    long countAllByStatusCobranca(StatusCobranca statusCobranca);

}

