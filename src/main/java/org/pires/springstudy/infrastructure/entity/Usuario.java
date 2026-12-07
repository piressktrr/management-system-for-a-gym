package org.pires.springstudy.infrastructure.entity;

import jakarta.persistence.*;
import lombok.*;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;
import org.pires.springstudy.infrastructure.config.roles.UserRole;
import org.pires.springstudy.infrastructure.exceptions.UserNotAuthenticated;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.UUID;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@Table(name = "usuario")
public class Usuario implements UserDetails {
    public Usuario(String nome, String sobrenome, String identificadorLogin, String senha, UserRole role) {
        this.nome = nome;
        this.sobrenome = sobrenome;
        this.identificadorLogin = identificadorLogin;
        this.senha = senha;
        this.role = role;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,  length = 100)
    private String nome;

    @Column(nullable = false, length = 100)
    private String sobrenome;

    @Column(nullable = false, name = "email_login", length = 254, unique = true) // mesmo checando no service, o unique == true mantem a unicidade no banco
    private String identificadorLogin; // email que vai ser usado como login do usuario

    @Column(nullable = false)
    private String senha; // senha guardada como hash

    @Column(length = 30)
    @Enumerated(EnumType.STRING)
    private UserRole role;

    @Override
    public @NonNull Collection<? extends GrantedAuthority> getAuthorities() {
        // colocar a coluna role na entidade usuario
        if (this.role == UserRole.ADMIN) {
            return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
        } else if (this.role == UserRole.RECEPCIONISTA) {
            return List.of(new SimpleGrantedAuthority("ROLE_RECEPCIONISTA"));
        } else {
            throw new UserNotAuthenticated("Usuário sem ROLE correta."); // exceção só de teste.
        }

    }

    @Override
    public  @NullMarked String getPassword() {
        return senha;
    }
    // ver porque a resposta ta retornando o password (senha) e o username (identificador)
    // junto com a senha e o identificador, deixar so um dos dois

    @Override
    public  @NullMarked String getUsername() {
        return identificadorLogin;
    }
}
