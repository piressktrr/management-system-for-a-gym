package org.pires.springstudy.infrastructure.exceptions;

//  BASE 404. Recurso pedido não existe. As exceções de "não encontrado" herdam desta.
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
