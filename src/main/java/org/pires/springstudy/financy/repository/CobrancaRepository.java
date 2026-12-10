package org.pires.springstudy.financy.repository;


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





    long countAllByStatusCobranca(StatusCobranca statusCobranca);

}

