package org.pires.springstudy.matricula.repository;

import org.pires.springstudy.matricula.entity.CobrancaMatricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CobrancaMatriculaRepository extends JpaRepository<CobrancaMatricula, UUID> {
}
