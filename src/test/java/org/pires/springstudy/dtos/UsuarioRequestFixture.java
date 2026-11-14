package org.pires.springstudy.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.pires.springstudy.dtos.request.user.UsuarioRequest;

public class UsuarioRequestFixture {

    public static UsuarioRequest build(String nome, String sobrenome,  String identificadorLogin, String senha) {
        return new UsuarioRequest(nome, sobrenome, identificadorLogin, senha);
    }
}
