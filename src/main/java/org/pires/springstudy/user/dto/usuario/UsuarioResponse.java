package org.pires.springstudy.user.dto.usuario;

import java.util.UUID;



public record UsuarioResponse(UUID id, String nome, String sobrenome, String identificadorLogin) {

}
