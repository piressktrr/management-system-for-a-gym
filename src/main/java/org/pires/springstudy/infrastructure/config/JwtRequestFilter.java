package org.pires.springstudy.infrastructure.config;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.method.annotation.ExceptionHandlerMethodResolver;

import java.io.IOException;

// estende a classe que é responsavel por gerenciar o servlet de request e response
public class JwtRequestFilter extends OncePerRequestFilter {

    // propriedades para armazenar o jwt e o user details
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    public JwtRequestFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }


    // metodo que é chamado uma vez por requisição para fazer a validação usando esse filtro aqui
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        // pega o valor do Authorization header da requisiçao
        final String authorizationHeader = request.getHeader("Authorization");

        // se nao for nulo e começar com Bearer (padrao q o JWT tem que seguir)
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {

            // pega o token JWT que vem depois do bearer (6 letras + espaço)
            final String token = authorizationHeader.substring("Bearer ".length());


            try { // esse try é pra catar a exceçao de token expirado e tratar ali em baixo e no securityconfig
                // pega o payload do token JWT (que ta codificado em Base64 depois do primeiro ponto -> header.payload.signature)
                // ele ja valida esse token que nem o validaToken, ate pq um token invalido nao tem como ler,
                // q eh oq eu pensava q acontecia
                final String payload = jwtUtil.extractUsername(token);


                // se o payload não for nulo e o usuário nao estiver autenticado ainda
                if (payload != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                    // extrai os detalhes de usuario dele pelo nome (payload)
                    UserDetails userDetails = userDetailsService.loadUserByUsername(payload);

                    // se o método que ta utilizando o token e o payload for verdadeiro (validando o token jwt)
                    if (jwtUtil.validateToken(token, payload)) {

                        // cria um token JWT (objeto) de autenticaçao para o usuario,
                        // passando seu userdetails, sem credenciais e suas autorizaçoes
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

                        // salva o token de autenticaçao do usuario no contexto de segurança do spring
                        // que vai utilizar para passar nas barreiras de filtro
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                        // é o contexto do Spring Security responsavel por ver se há algum usuario logado

                    }
                }
            } catch (JwtException _) {
                // só captura a exceçao e coloca o token como vazio, o que vai dar um erro 401 pq vai bater no
                // security filter chain e tokens vazios dao esse erro por padrao la
            }

        }

        // continua a cadeia dos proximos filtros, permitindo que a requisição prossiga
        filterChain.doFilter(request, response);
    }

//    private static final class InvalidTokenException extends AuthenticationException {
//        public InvalidTokenException(String msg) {
//            super(msg);
//        }
//    }
}
