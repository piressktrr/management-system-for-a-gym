package org.pires.springstudy.infrastructure.exceptions;

// 401: refresh token ausente, inexistente, expirado ou revogado. O cliente precisa fazer login de novo.
// Não herda de BusinessRuleException de propósito: aquela vira 409, e aqui é falta de autenticação.
public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException(String message) {
        super(message);
    }
}
