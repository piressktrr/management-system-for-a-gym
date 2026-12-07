package org.pires.springstudy.controller.user;


import org.pires.springstudy.dtos.auth.LoginRequest;
import org.pires.springstudy.dtos.auth.LoginResponse;
import jakarta.validation.Valid;
import org.pires.springstudy.infrastructure.config.JwtUtil;
import org.pires.springstudy.infrastructure.entity.events.UsuarioEvent;
import org.pires.springstudy.infrastructure.logs.Acao;
import org.pires.springstudy.infrastructure.logs.AuditoriaLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.pires.springstudy.service.RefreshTokenService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;

import java.time.Duration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@RequestMapping("/v1/auth")

// Sessao, segurança, identidade -> autenticaçao de credenciais, jwt, esqueceu a senha etc.
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    private final RefreshTokenService refreshTokenService;

    private static final String COOKIE_REFRESH = "refresh_token";

    @Autowired
    AuditoriaLogger auditoriaLogger;

    @Autowired
    ApplicationEventPublisher applicationEventPublisher;


    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil, RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.refreshTokenService = refreshTokenService;
    }

    @EventListener()
    public void salvarLogsUsuarioLogin(UsuarioEvent usuarioEvent) {
        auditoriaLogger.registrarAcao(
                Acao.LOGIN_SUCESSO,
                "Usuario",
                "",
                "",
                "Usuario logado na aplicação: " + usuarioEvent.getLogin());
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest usuario) {

        // fluxo -> pegar o usuario autenticado, gerar o JWT para ele, devolver esse token no corpo da resposta (LoginResponse)
        // cria uma junção de login + senha + autenticaçao
        var identificadorLoginPassword = new UsernamePasswordAuthenticationToken(usuario.identificadorLogin(), usuario.senha());

        // se for valido ->
        // Cria um authentication que ta validando o UsernamePasswordAuthenticationToken, retornando true or false para a validação
        // se for valido -> chama uma classe que implementa UserDetailsService
        // nesse caso, o nosso amigo AuthConfig
        var authentication = authenticationManager.authenticate(identificadorLoginPassword);


        // Aqui eu pego e gero um token com o name (identificadorLogin)
        // desse authentication (autenticaçao criada e validada do login + senha)
        String  JWT = this.jwtUtil.generateToken(authentication.getName());

        // além do access token (no corpo), emite o refresh token. Ele vai no COOKIE, não no corpo:
        // HttpOnly impede que JavaScript leia, então um XSS no front não consegue roubar a sessão longa.
        String refreshToken = refreshTokenService.emitir(authentication.getName());

        applicationEventPublisher.publishEvent(new UsuarioEvent(identificadorLoginPassword.getName()));

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookieRefresh(refreshToken, RefreshTokenService.VALIDADE).toString())
                .body(new LoginResponse(JWT));

    }



    // Troca um refresh válido por um access token novo (e um refresh novo: rotação).
    // Não precisa de access token (está no permitAll): a prova de identidade aqui é o próprio cookie.
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @CookieValue(name = COOKIE_REFRESH, required = false) String refreshToken) {
        // o navegador manda o cookie sozinho, porque o Path dele é /api/v1/auth

        // valida (existe? expirou? foi revogado?), revoga o antigo e cria um novo.
        // Se for inválido, lança InvalidRefreshTokenException -> 401 no GlobalExceptionHandler
        RefreshTokenService.Rotacao rotacao = refreshTokenService.rotacionar(refreshToken);

        String novoAccess = jwtUtil.generateToken(rotacao.identificadorLogin());

        return ResponseEntity.ok()
                // sobrescreve o cookie antigo com o refresh novo (mesmo nome + mesmo Path = substitui)
                .header(HttpHeaders.SET_COOKIE, cookieRefresh(rotacao.novoRefreshToken(), RefreshTokenService.VALIDADE).toString())
                .body(new LoginResponse(novoAccess));
    }








    // Encerra a sessão. Revoga o refresh no banco e manda o navegador apagar o cookie.
    // Sempre responde 204, mesmo sem cookie ou com token já revogado: logout é idempotente.
    // O access token atual continua válido até expirar; por isso ele deve ser curto.
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = COOKIE_REFRESH, required = false) String refreshToken) {

        refreshTokenService.revogar(refreshToken);

        return ResponseEntity.noContent()
                // mesmo nome e Path, valor vazio e Max-Age=0: é assim que se apaga um cookie
                .header(HttpHeaders.SET_COOKIE, cookieRefresh("", Duration.ZERO).toString())
                .build();
    }






    private ResponseCookie cookieRefresh(String valor, Duration maxAge) {
        return ResponseCookie.from(COOKIE_REFRESH, valor)
                .httpOnly(true) // -> document.cookie não enxerga; JavaScript (e XSS) não lê
                .secure(true) // -> só trafega por HTTPS (em http://localhost o navegador ignora; o Postman não liga)
                .sameSite("Strict") // -> o navegador não manda o cookie em request vindo de outro site (proteção CSRF)
                .path("/api/v1/auth") // o cookie só vai nas rotas de auth, não em todo request da API
                .maxAge(maxAge) // quando o navegador descarta; igual à validade no banco
                .build();
    }
}
