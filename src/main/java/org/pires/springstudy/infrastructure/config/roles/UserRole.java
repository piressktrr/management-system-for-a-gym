package org.pires.springstudy.infrastructure.config.roles;

import lombok.Getter;

@Getter
public enum UserRole {
    ADMIN("Admin"),
    RECEPCIONISTA("Recepcionista");


    private String role;
    UserRole(String role) {
        this.role = role;
    }

}
