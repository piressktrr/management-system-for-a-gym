package org.pires.springstudy.matricula.repository;

import org.pires.springstudy.matricula.entity.Contrato;
import org.pires.springstudy.matricula.entity.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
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


}
