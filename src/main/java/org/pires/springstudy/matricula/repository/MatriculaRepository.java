package org.pires.springstudy.matricula.repository;

import org.pires.springstudy.matricula.entity.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MatriculaRepository extends JpaRepository<Matricula, UUID> {



    @Query("""
    SELECT matriculas FROM Matricula matriculas WHERE matriculas.aluno.id = :alunoId
    """)
    List<Matricula> findAllMatriculasByAluno(@Param("alunoId")  UUID alunoId);



}
