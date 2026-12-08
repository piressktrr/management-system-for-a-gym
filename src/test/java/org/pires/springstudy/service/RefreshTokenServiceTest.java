package org.pires.springstudy.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.pires.springstudy.infrastructure.config.JwtUtil;
import org.pires.springstudy.user.entity.RefreshToken;
import org.pires.springstudy.user.entity.Usuario;
import org.pires.springstudy.infrastructure.exceptions.InvalidRefreshTokenException;
import org.pires.springstudy.user.repository.RefreshTokenRepository;
import org.pires.springstudy.user.repository.UsuarioRepository;
import org.pires.springstudy.user.service.RefreshTokenService;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

// Teste unitário com Mockito: o repositório é falso (mock), então testa só a REGRA do service, sem banco.
// Padrão de cada teste: arrange (monta o cenário) -> act (chama o método) -> assert (confere o resultado).
@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    // JwtUtil real: gerar e fazer hash de token não tem efeito colateral, não precisa ser mock
    private final JwtUtil jwtUtil = new JwtUtil(Base64.getEncoder().encodeToString(new byte[32]));
    private final Clock clock = Clock.system(ZoneId.of("America/Sao_Paulo"));

    private RefreshTokenService service;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        service = new RefreshTokenService(refreshTokenRepository, usuarioRepository, jwtUtil, clock);
        usuario = Usuario.builder().id(UUID.randomUUID()).identificadorLogin("recepcao@academia.com").build();
    }

    // cria um token "salvo no banco" e faz o mock devolvê-lo quando buscarem pelo hash dele
    private RefreshToken tokenNoBanco(String puro, LocalDateTime expiracao) {
        RefreshToken token = new RefreshToken(usuario, jwtUtil.hashRefreshToken(puro), expiracao);
        when(refreshTokenRepository.findByHashToken(jwtUtil.hashRefreshToken(puro))).thenReturn(Optional.of(token));
        return token;
    }

    @Test
    void rotacaoRevogaOTokenUsadoEEmiteUmNovo() {
        RefreshToken antigo = tokenNoBanco("token-antigo", LocalDateTime.now(clock).plusDays(1));

        RefreshTokenService.Rotacao rotacao = service.rotacionar("token-antigo");

        assertThat(antigo.getRevogadoEm()).isNotNull(); // o antigo nunca mais serve
        assertThat(rotacao.novoRefreshToken()).isNotEqualTo("token-antigo");
        assertThat(rotacao.identificadorLogin()).isEqualTo("recepcao@academia.com");

        // o que foi salvo é o HASH do token novo, nunca o token puro
        ArgumentCaptor<RefreshToken> salvo = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(salvo.capture());
        assertThat(salvo.getValue().getHashToken()).isEqualTo(jwtUtil.hashRefreshToken(rotacao.novoRefreshToken()));
    }

    @Test
    void reusoDeTokenRevogadoDerrubaTodasAsSessoesDoUsuario() {
        RefreshToken revogado = tokenNoBanco("token-roubado", LocalDateTime.now(clock).plusDays(1));
        revogado.revogar();

        assertThatThrownBy(() -> service.rotacionar("token-roubado"))
                .isInstanceOf(InvalidRefreshTokenException.class);

        verify(refreshTokenRepository).revogarTodosDoUsuario(eq(usuario.getId()), any());
        verify(refreshTokenRepository, never()).save(any()); // nenhum token novo para o atacante
    }

    @Test
    void tokenExpiradoNaoGeraNovoToken() {
        tokenNoBanco("token-velho", LocalDateTime.now(clock).minusMinutes(1));

        assertThatThrownBy(() -> service.rotacionar("token-velho"))
                .isInstanceOf(InvalidRefreshTokenException.class);

        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void logoutSemCookieNaoFalhaENaoConsultaOBanco() {
        // logout é idempotente: sem token não é erro, só não há nada a revogar
        service.revogar(null);

        verifyNoInteractions(refreshTokenRepository);
    }
}
