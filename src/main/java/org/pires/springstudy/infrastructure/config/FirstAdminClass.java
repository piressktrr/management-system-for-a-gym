package org.pires.springstudy.infrastructure.config;

import org.pires.springstudy.infrastructure.config.roles.UserRole;
import org.pires.springstudy.infrastructure.exceptions.InvalidFirstAdminEnvironment;
import org.pires.springstudy.user.entity.Usuario;
import org.pires.springstudy.user.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class FirstAdminClass implements ApplicationRunner {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final static Logger log = LoggerFactory.getLogger(FirstAdminClass.class);
    private String login;
    private String password;

    public FirstAdminClass(UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder,

                           @Value("${admin.login}") String login,
                           @Value("${admin.password}") String password) {

        this.login = login;
        this.password = password;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (usuarioRepository.existsByRole(UserRole.ADMIN)) {
            return;
        } else if (login.isBlank() || password.isBlank()) {
            throw new InvalidFirstAdminEnvironment("The .env variables are missing!!");
        }

        else {
            Usuario usuario = new Usuario("super", "admin", login, passwordEncoder.encode(password),
                    UserRole.ADMIN );

            usuarioRepository.save(usuario);
            log.info("admin inicial criado: {}", login);
        }


    }
}
