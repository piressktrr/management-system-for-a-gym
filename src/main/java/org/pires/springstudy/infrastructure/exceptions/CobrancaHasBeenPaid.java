package org.pires.springstudy.infrastructure.exceptions;

public class CobrancaHasBeenPaid extends RuntimeException {
    public CobrancaHasBeenPaid(String message) {
        super(message);
    }
}
