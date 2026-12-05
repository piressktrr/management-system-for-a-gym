package org.pires.springstudy.infrastructure.config.roles;

import lombok.Getter;

@Getter
public enum UserRole {
    ADMIN("Admin");

    private String role;
    UserRole(String role) {
        this.role = role;
    }

}
