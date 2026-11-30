package org.pires.springstudy.infrastructure.repository;

import org.pires.springstudy.infrastructure.entity.Aviso;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AvisoRepository extends JpaRepository<Aviso, Long> {

    @Query("""
    SELECT av FROM Aviso av WHERE av.cobranca <> :cobranca
""")
    Optional<Aviso> findAvisoByCobranca(@Param("cobranca") Cobranca cobranca);
}
