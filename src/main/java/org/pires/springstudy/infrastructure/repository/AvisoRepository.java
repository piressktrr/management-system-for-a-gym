package org.pires.springstudy.infrastructure.repository;

import org.pires.springstudy.infrastructure.entity.Aviso;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AvisoRepository extends JpaRepository<Aviso, Long> {

    // tirei o optional pq vai dar falhas com muitas cobrancas
    @Query("""
    SELECT av FROM Aviso av JOIN av.cobranca avc WHERE avc.id NOT IN (SELECT c FROM Cobranca c WHERE c.id = :cobranca)
""")
    List<Aviso> findAvisoByCobranca(@Param("cobranca") UUID cobranca);
}
