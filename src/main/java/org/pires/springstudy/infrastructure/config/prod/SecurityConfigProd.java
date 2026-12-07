package org.pires.springstudy.infrastructure.config.prod;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.pires.springstudy.infrastructure.config.JwtRequestFilter;
import org.pires.springstudy.infrastructure.config.JwtUtil;
import org.pires.springstudy.infrastructure.config.RequestIdFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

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
        RequestIdFilter requestIdFilter = new RequestIdFilter();
        return http.csrf(AbstractHttpConfigurer::disable)
                // configura a validação de CORS
                .cors(cors -> cors.configure(http))

                // diz que a API é stateless (padrao rest)
                .sessionManagement(s -> s
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // permito que o ERROR e FORWARD não precisam estar autenticados pra fazer tratamento de exceçao
                // entao o spring vai montar o json e retornar sem ele mesmo barrar
                .authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(DispatcherType.FORWARD,  DispatcherType.ERROR).permitAll()
                        // ATENÇÃO: o matcher NÃO inclui o context-path (/api). O Spring compara o caminho
                        // depois do context-path, então "/api/v1/auth/login" nunca casava e o login dava 401.
                        // login, refresh e logout não exigem access token: no refresh/logout a identidade é o cookie
                        .requestMatchers(HttpMethod.POST, "/v1/auth/login", "/v1/auth/refresh", "/v1/auth/logout").permitAll()
                        .requestMatchers(HttpMethod.POST, "/v1/usuario/register").hasRole("ADMIN")
                        // Swagger é GET (página e JSON), não POST; sem método = qualquer um
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                        // Qualquer outra requisiçao na api tera que estar com um usuario autenticado
                        .anyRequest().authenticated()

                )

                .exceptionHandling(ex ->
                        ex.authenticationEntryPoint((_, response,
                                                     authException) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "sem token"))
                )

                // Configura o filtro que vai ser passado antes,
                // No caso o JwtRequestFilter junto com um UserNamePassWordFilter
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class)

                // Configura o requestIdFilter que vai ser utilizado para pegar IDs de request e colocar no MDC para logs
                .addFilterBefore(requestIdFilter, JwtRequestFilter.class)


                // fazer cadastro de usuario numa migration como adm e depois deixar só para quem for autenticado,
                // de preferencia com role de admin
                .build();

    }

}
