package org.pires.springstudy.infrastructure.config.prod;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.pires.springstudy.infrastructure.config.JwtRequestFilter;
import org.pires.springstudy.infrastructure.config.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.ExceptionTranslationFilter;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.security.SignatureException;

@Configuration
@Profile({"prod"})
@EnableWebSecurity
public class SecurityConfigProd {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public SecurityConfigProd(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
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

        return http.csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configure(http))// configura a validação de CORS

                .authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(DispatcherType.FORWARD,  DispatcherType.ERROR).permitAll()
                        // permito que o ERROR e FORWARD não precisam estar autenticados pra fazer tratamento de exceçao
                        // entao o spring vai montar o json e retornar sem ele mesmo barrar
                        .requestMatchers(HttpMethod.POST, "/v1/auth/login").permitAll()
                        // Permite que todos possam fazer login, o de register por enquanto é so pra teste,
                        // mas o certo é deixar so usuarios acessarem p cadastrarem outros usuarios
                        .requestMatchers(HttpMethod.POST, "/v1/usuario/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/v1/alunos/cobrancas/cpf").hasRole("SUPER")
                        // Permite que todos possam se cadastrar
                        .anyRequest().authenticated()
                        // Qualquer outra requisiçao na api tera que estar com um usuario autenticado
                )
                .exceptionHandling(ex ->
                        ex.authenticationEntryPoint((_, response,
                                                     authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "sem token"))
                )




                // fazer cadastro de usuario numa migration como adm e depois deixar só para quem for autenticado,
                // de preferencia com role de admin

                // diz que a API é stateless (padrao rest)
                .sessionManagement(s -> s
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Configura o filtro que vai ser passado antes,
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class)

                // No caso o JwtRequestFilter junto com um UserNamePassWordFilter

                .build();

    }

}
