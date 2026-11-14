package org.pires.springstudy.dtos;

import org.pires.springstudy.dtos.response.user.UsuarioResponse;

public class UsuarioResponseFixture {

    public static UsuarioResponse build(String nome, String sobrenome, String identificadorLogin) {

        return new UsuarioResponse(nome, sobrenome, identificadorLogin);
    }
}
