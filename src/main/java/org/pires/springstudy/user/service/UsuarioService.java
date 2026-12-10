package org.pires.springstudy.user.service;


import java.util.UUID;
import java.util.List;
import org.pires.springstudy.infrastructure.config.roles.UserRole;
import org.pires.springstudy.infrastructure.entity.events.UsuarioEvent;
import org.pires.springstudy.infrastructure.exceptions.DuplicateUsuarioException;
import org.pires.springstudy.infrastructure.exceptions.ResourceNotFoundException;
import org.pires.springstudy.user.dto.usuario.UsuarioRequest;
import org.pires.springstudy.user.dto.usuario.UsuarioResponse;
import org.pires.springstudy.user.entity.Usuario;
import org.pires.springstudy.infrastructure.logs.Acao;
import org.pires.springstudy.infrastructure.logs.AuditoriaLogger;
import org.pires.springstudy.user.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.bind.annotation.RequestParam;


@Service
public class UsuarioService { // regras de negocio + lógica
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    AuditoriaLogger auditoriaLogger;

    @Autowired
    ApplicationEventPublisher applicationEventPublisher;


    // ta injetando a dependencia que ja ta configurada no security config, no caso o bcrypt


    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void salvarLogsUsuarioRegistro(UsuarioEvent usuarioEvent) {
        auditoriaLogger.registrarAcao(
                Acao.USUARIO_REGISTRADO,
                "Usuario",
                "",
                "",
                "Usuário registrado: " + usuarioEvent.getLogin());
    }

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse saveUser(UsuarioRequest usuarioRequest) {
        checkLoginSaveUser(usuarioRequest.identificadorLogin());

        // ele ta retornando a senha aqui e no find user by email, eu tenho que dar um jeito de só buscar o nome, sobrenome e login
        var response = usuarioRepository.save(
                new Usuario(
                        usuarioRequest.nome(),
                        usuarioRequest.sobrenome(),
                        usuarioRequest.identificadorLogin().toLowerCase(),
                        passwordEncoder.encode(usuarioRequest.senha()),
                        UserRole.RECEPCIONISTA));

        applicationEventPublisher.publishEvent(
                new UsuarioEvent(
                        response.getIdentificadorLogin()
                )
        );

        return new UsuarioResponse(response.getId(), response.getNome(), response.getSobrenome(), response.getIdentificadorLogin()); // colocar pra retornar so as credenciais importantes
    }

    public List<UsuarioResponse> findUsersByEmail(String identificadorLogin) {

        return usuarioRepository.findByIdentificadorLogin(identificadorLogin.toLowerCase())
                .map(u -> List.of(new UsuarioResponse(u.getId(), u.getNome(), u.getSobrenome(), u.getIdentificadorLogin())))
                .orElse(List.of());
    }

    public void deleteUserById(UUID id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuário não encontrado");
        }
        usuarioRepository.deleteById(id);
    }

    private void checkLoginSaveUser(String identificadorLogin) {
        // regra de negocio para verificar se o email já existe na hora de cadastrar usuário
        if (checkLoginDataBase(identificadorLogin.toLowerCase())) {
            throw new DuplicateUsuarioException("Email ja cadastrado para usuario");
            // ja ta validando com o handler na minha pasta de exceptions
        }

    }

    private boolean checkLoginDataBase(String identificadorLogin) {
        return usuarioRepository.existsByidentificadorLogin(identificadorLogin.toLowerCase());
        // checa para ver se o email ta cadastrado no banco de dados, pode ser usado para outras funções
    }


}
