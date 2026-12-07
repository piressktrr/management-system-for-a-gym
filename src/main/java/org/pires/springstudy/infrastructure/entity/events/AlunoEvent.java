package org.pires.springstudy.infrastructure.entity.events;

import lombok.Getter;

import java.util.UUID;


@Getter
public class AlunoEvent {
    private UUID alunoId;
    private UUID matriculaId;

    public AlunoEvent(UUID alunoId, UUID matriculaId) {
        this.alunoId = alunoId;
        this.matriculaId = matriculaId;
    }
}
