package org.pires.springstudy.infrastructure.exceptions;

//  BASE 400. O pedido em si está errado (parâmetro inválido), antes de olhar qualquer regra.
public class InvalidRequestException extends RuntimeException {
    public InvalidRequestException(String message) {
        super(message);
    }
}
