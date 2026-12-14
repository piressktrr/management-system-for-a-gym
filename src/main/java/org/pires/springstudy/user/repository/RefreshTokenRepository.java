package org.pires.springstudy.user.repository;

import jakarta.persistence.LockModeType;
import org.pires.springstudy.user.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    // a busca é sempre pelo hash: o token puro nunca é gravado
    // JOIN FETCH traz o usuário junto, porque o controller precisa do login dele para gerar o access token
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RefreshToken r JOIN FETCH r.usuario WHERE r.hashToken = :hash")
    Optional<RefreshToken> findByHashToken(@Param("hash") String hash);

    // revoga todos os tokens ainda ativos de um usuário (usado quando detecta reuso de token revogado)
    @Modifying
    @Query("UPDATE RefreshToken r SET r.revogadoEm = :agora WHERE r.usuario.id = :idUsuario AND r.revogadoEm IS NULL")
    void revogarTodosDoUsuario(@Param("idUsuario") UUID idUsuario, @Param("agora") LocalDateTime agora);
}
