package org.pires.springstudy.infrastructure.exceptions;

public class UserNotAuthenticated extends BusinessRuleException {
    public UserNotAuthenticated(String message) {
        super(message);
    }
}
