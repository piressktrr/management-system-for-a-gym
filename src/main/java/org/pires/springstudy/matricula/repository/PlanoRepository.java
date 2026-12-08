package org.pires.springstudy.matricula.repository;

import org.pires.springstudy.matricula.entity.Plano;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PlanoRepository extends JpaRepository<Plano, Long>
{
}
