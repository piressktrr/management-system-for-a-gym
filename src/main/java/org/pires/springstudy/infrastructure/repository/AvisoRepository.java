package org.pires.springstudy.infrastructure.repository;

import org.pires.springstudy.infrastructure.entity.Aviso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AvisoRepository extends JpaRepository<Aviso, Long> {

}
