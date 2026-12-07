package org.pires.springstudy.infrastructure.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "refresh_token")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // o JPA exige construtor vazio; protected impede uso fora dele
public class RefreshToken
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario", nullable = false, updatable = false)
    private Usuario usuario;

    // SHA-256 em Base64 sempre tem 44 caracteres; unique porque a busca no refresh é por ele
    @Column(name = "hash_token", nullable = false, updatable = false, unique = true, length = 44)
    private String hashToken;

    @Column(name = "data_expiracao", nullable = false, updatable = false)
    private LocalDateTime dataExpiracao;

    // null = ativo; preenchido = revogado (logout ou rotação) e quando
    @Column(name = "revogado_em")
    private LocalDateTime revogadoEm;


    public RefreshToken(Usuario usuario, String hashToken, LocalDateTime dataExpiracao) {
        this.usuario = usuario;
        this.hashToken = hashToken;
        this.dataExpiracao = dataExpiracao;
    }

    public void revogar() {
        LocalDateTime now = LocalDateTime.now(Clock.system(ZoneId.of("America/Sao_Paulo")));
        if (this.revogadoEm == null) {
            this.revogadoEm = now;
        }
    }

    public boolean isAtivo() {
        LocalDateTime now = LocalDateTime.now(Clock.system(ZoneId.of("America/Sao_Paulo")));


        return revogadoEm == null && now.isBefore(dataExpiracao);
    }
}
