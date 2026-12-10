package org.pires.springstudy.matricula.repository;

import org.pires.springstudy.matricula.entity.Matricula;
import org.pires.springstudy.matricula.entity.MatriculaPlano;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MatriculaPlanoRepository extends JpaRepository<MatriculaPlano, UUID> {

    // DataFim nula identifica o vínculo de plano que continua ATUAL .
    List<MatriculaPlano> findAllByMatriculaAndDataFimIsNull(Matricula matricula);

    @Query("""
    SELECT mp FROM MatriculaPlano mp
    JOIN mp.matricula m JOIN m.aluno  a WHERE a.id = :id

""")
    List<MatriculaPlano> findAllMatriculaPlanoByAlunoId(@Param("id") UUID id);




}
