package org.pires.springstudy.user.service;

import org.pires.springstudy.infrastructure.config.JwtUtil;
import org.pires.springstudy.user.entity.RefreshToken;
import org.pires.springstudy.user.entity.Usuario;
import org.pires.springstudy.infrastructure.exceptions.InvalidRefreshTokenException;
import org.pires.springstudy.user.repository.RefreshTokenRepository;
import org.pires.springstudy.user.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;

// Ciclo de vida do refresh token:
//   emitir    -> login: gera token aleatório, grava só o hash, devolve o token puro (vai pro cookie)
//   rotacionar -> /refresh: valida o token, revoga ele e emite um novo (o antigo nunca mais serve)
//   revogar   -> /logout: marca como revogado; o access token atual ainda vale até expirar (por isso ele é curto)
@Service
public class RefreshTokenService {

    // validade do refresh. O controller usa o mesmo valor no Max-Age do cookie, para os dois expirarem juntos.
    public static final Duration VALIDADE = Duration.ofDays(7);

    private final RefreshTokenRepository refreshTokenRepository;
    private final UsuarioRepository usuarioRepository;
    private final JwtUtil jwtUtil;
    private final Clock clock;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               UsuarioRepository usuarioRepository,
                               JwtUtil jwtUtil,
                               Clock clock) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.usuarioRepository = usuarioRepository;
        this.jwtUtil = jwtUtil;
        this.clock = clock;
    }

    // Resultado da rotação: o login (para gerar o access token novo) e o refresh novo (para o cookie)
    public record Rotacao(String identificadorLogin, String novoRefreshToken) {}

    @Transactional
    public String emitir(String identificadorLogin) {
        Usuario usuario = usuarioRepository.findByIdentificadorLogin(identificadorLogin)
                .orElseThrow(() -> new InvalidRefreshTokenException("Usuário não encontrado"));

        return criar(usuario, LocalDateTime.now(clock));
    }








    // noRollbackFor: no caso de reuso, o revogarTodosDoUsuario PRECISA ser gravado mesmo lançando a exceção.
    // Sem isso, a exceção desfaria a revogação e o atacante continuaria com os tokens ativos.

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public Rotacao rotacionar(String refreshTokenPuro) {
        LocalDateTime agora = LocalDateTime.now(clock);
        RefreshToken atual = buscar(refreshTokenPuro);

        // Um token JÁ revogado sendo usado de novoRefreshToken significa que duas pessoas têm ele
        // (o dono e um atacante; um deles já rotacionou). Não dá pra saber qual é qual, então derruba todas
        // as sessões do usuário e obriga login de novoRefreshToken.
        if (atual.getRevogadoEm() != null) {
            refreshTokenRepository.revogarTodosDoUsuario(atual.getUsuario().getId(), agora);
            throw new InvalidRefreshTokenException("Refresh token reutilizado");
        }
        if (!atual.isAtivo(agora)) {
            throw new InvalidRefreshTokenException("Refresh token expirado");
        }

        // rotação: o token usado agora morre, e nasce outro. Assim cada refresh serve uma única vez.
        atual.revogar(agora); // a entidade está gerenciada: o UPDATE sai no commit, sem save()
        String novoRefreshToken = criar(atual.getUsuario(), agora);
        return new Rotacao(atual.getUsuario().getIdentificadorLogin(), novoRefreshToken);
    }





    // Logout é idempotente: token inexistente ou já revogado não é erro, o resultado final é o mesmo
    // (sessão encerrada). Por isso não usa buscar(), que lança exceção.
    @Transactional
    public void revogar(String refreshTokenPuro) {
        if (refreshTokenPuro == null || refreshTokenPuro.isBlank()) {
            return;
        }
        refreshTokenRepository.findByHashToken(jwtUtil.hashRefreshToken(refreshTokenPuro))
                .ifPresent(refreshToken -> { refreshToken.revogar(LocalDateTime.now(clock));});
    }





    private RefreshToken buscar(String refreshTokenPuro) {
        if (refreshTokenPuro == null || refreshTokenPuro.isBlank()) {
            throw new InvalidRefreshTokenException("Refresh token ausente");
        }
        // o cliente manda o token puro; o banco só tem o hash. Faz o hash de novo e compara.
        return refreshTokenRepository.findByHashToken(jwtUtil.hashRefreshToken(refreshTokenPuro))
                .orElseThrow(() -> new InvalidRefreshTokenException("Refresh token inexistente"));
    }

    private String criar(Usuario usuario, LocalDateTime agora) {
        String puro = jwtUtil.generateRefreshToken();
        refreshTokenRepository.save(new RefreshToken(usuario, jwtUtil.hashRefreshToken(puro), agora.plus(VALIDADE)));
        return puro; // o puro só existe aqui e no cookie do cliente; nunca no banco
    }
}
