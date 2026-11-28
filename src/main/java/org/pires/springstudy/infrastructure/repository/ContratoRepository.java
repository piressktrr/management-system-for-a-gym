package org.pires.springstudy.infrastructure.repository;

import org.pires.springstudy.infrastructure.entity.Aluno;
import org.pires.springstudy.infrastructure.entity.Contrato;
import org.pires.springstudy.infrastructure.entity.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ContratoRepository extends JpaRepository<Contrato, UUID> {
    // Recupera o contrato que será encerrado junto com a matrícula.
    Optional<Contrato> findByMatricula(Matricula matricula);

    @Query("""
    SELECT a FROM Contrato c JOIN c.matricula m JOIN m.aluno a WHERE c.dataEncerramento IS NOT null
""")
    List<Aluno> findAlunosByContratoDataEncerramentoBecauseStatusIsCancel();

    @Query("""
    SELECT c FROM Contrato c JOIN c.matricula m  WHERE m.id IN (:idMatriculas)
""")
    List<Contrato> findAlunosByContrato_Matricula_Id(@Param("idMatriculas") List<UUID> idMatriculas);
}
