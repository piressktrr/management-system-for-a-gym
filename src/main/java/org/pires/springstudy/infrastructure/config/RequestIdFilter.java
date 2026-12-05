package org.pires.springstudy.infrastructure.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

public class RequestIdFilter extends OncePerRequestFilter {


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        UUID uuid = UUID.randomUUID();
        try {
            MDC.put("requestId", UUID.randomUUID().toString());
            response.setHeader("X-Request-ID", uuid.toString());
            filterChain.doFilter(request, response);
        } finally {
            MDC.clear(); // limpa o MDC antes da thread voltar para o tomcat p proxima requisiçao
        }

    }
}
