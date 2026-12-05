package org.pires.springstudy.infrastructure.entity.events;

import lombok.Getter;
import org.pires.springstudy.infrastructure.entity.MatriculaPlano;

import java.util.UUID;

@Getter
public class MatriculaAlterarDadosEvent {
    UUID id;
    String telefone;
    String email;

    public MatriculaAlterarDadosEvent(UUID id, String telefone, String email) {
        this.id = id;
        this.telefone = telefone;
        this.email = email;
    }
}
