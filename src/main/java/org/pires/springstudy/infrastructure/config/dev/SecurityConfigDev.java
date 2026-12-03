package org.pires.springstudy.infrastructure.config.dev;

import jakarta.servlet.DispatcherType;
import org.pires.springstudy.infrastructure.config.JwtRequestFilter;
import org.pires.springstudy.infrastructure.config.JwtUtil;
import org.pires.springstudy.infrastructure.config.RequestIdFilterClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@Profile({"dev"})
@EnableWebSecurity
public class SecurityConfigDev {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public SecurityConfigDev(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }


    // Configuração do filtro de segurança (que sempre é ativado antes de chegar no Controller)
    // Só usuarios com role de admin podem criar usuarios novos
    // Senha salva com hash no banco de dados
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        // cria um novo filtro de requisiçao passando o token JWT e os detalhes do User (ja validados pelo service)
        JwtRequestFilter jwtRequestFilter = new JwtRequestFilter(jwtUtil, userDetailsService);
        RequestIdFilterClass requestIdFilterClass = new RequestIdFilterClass();
        return http.csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configure(http)) // configura a validação de CORS
                .authorizeHttpRequests(authorizeRequests -> authorizeRequests
                        .dispatcherTypeMatchers(DispatcherType.FORWARD,  DispatcherType.ERROR).permitAll()
                        .anyRequest().permitAll() // Qualquer outra requisiçao na api é permitida
                )

                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // diz que a API é stateless (padrao rest)
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(requestIdFilterClass, JwtRequestFilter.class)

                // Configura o filtro que vai ser passado antes,
                // No caso o JwtRequestFilter junto com um UserNamePassWordFilter

                .build();

    }

}
