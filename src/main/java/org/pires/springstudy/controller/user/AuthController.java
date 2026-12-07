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
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/auth")

// Sessao, segurança, identidade -> autenticaçao de credenciais, jwt, esqueceu a senha etc.
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Autowired
    AuditoriaLogger auditoriaLogger;

    @Autowired
    ApplicationEventPublisher applicationEventPublisher;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void salvarLogsUsuarioRegistro(UsuarioEvent usuarioEvent) {
        auditoriaLogger.registrarAcao(
                Acao.USUARIO_REGISTRADO,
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
        var authentication = authenticationManager.authenticate(identificadorLoginPassword); // se for valido -> chama uma classe que implementa UserDetailsService
        // nesse caso, o nosso amigo AuthConfig

        // Aqui eu pego e gero um token com o name (identificadorLogin) desse authentication (autenticaçao criada e validada do login + senha)
        String  JWT = this.jwtUtil.generateToken(authentication.getName());

        applicationEventPublisher.publishEvent(new UsuarioEvent(identificadorLoginPassword.getName()));

        return ResponseEntity.ok(new LoginResponse(JWT));

    }
}
