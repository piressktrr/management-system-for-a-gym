package org.pires.springstudy.infrastructure.exceptions;
import org.pires.springstudy.infrastructure.exceptions.PlanoNotFoundException;
import org.pires.springstudy.infrastructure.exceptions.ResourceNotFoundException;

//  404. Antes: PlanoNotFoundException
public class PlanoNotFoundException extends ResourceNotFoundException {
    public PlanoNotFoundException(String message) {
        super(message);
    }
}
