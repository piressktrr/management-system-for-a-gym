package org.pires.springstudy.infrastructure.entity.events;

import lombok.Getter;

@Getter
public class UsuarioEvent {
    private String login;

    public UsuarioEvent(String login) {
        this.login = login;
    }
}
