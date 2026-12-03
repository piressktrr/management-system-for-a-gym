package org.pires.springstudy.infrastructure.exceptions;
import org.pires.springstudy.infrastructure.exceptions.BusinessRuleException;
import org.pires.springstudy.infrastructure.exceptions.DuplicateAlunoException;

//  409. CPF, e-mail ou telefone já usado por outro aluno.
public class DuplicateAlunoException extends BusinessRuleException {
    public DuplicateAlunoException(String message) {
        super(message);
    }
}
