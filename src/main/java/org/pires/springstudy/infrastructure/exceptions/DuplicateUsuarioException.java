package org.pires.springstudy.infrastructure.exceptions;
import org.pires.springstudy.infrastructure.exceptions.BusinessRuleException;
import org.pires.springstudy.infrastructure.exceptions.DuplicateUsuarioException;

// 409. Login já cadastrado.
public class DuplicateUsuarioException extends BusinessRuleException {
    public DuplicateUsuarioException(String message) {
        super(message);
    }
}
