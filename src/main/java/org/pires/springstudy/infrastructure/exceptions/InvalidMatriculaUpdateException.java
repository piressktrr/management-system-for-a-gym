package org.pires.springstudy.infrastructure.exceptions;

//  409. Matrícula cancelada não pode ser alterada (RF04).
public class InvalidMatriculaUpdateException extends BusinessRuleException {
    public InvalidMatriculaUpdateException(String message) {
        super(message);
    }
}
