package org.pires.springstudy.infrastructure.entity.events;

import lombok.Getter;
import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;

import java.util.UUID;

@Getter
public class MatriculaCancelamentoEvent {
    private StatusMatricula statusMatricula;
    private String descricaoCancelamento;
    private UUID id;

    public MatriculaCancelamentoEvent(StatusMatricula statusMatricula, String descricaoCancelamento, UUID id) {
        this.statusMatricula = statusMatricula;
        this.descricaoCancelamento = descricaoCancelamento;
        this.id = id;
    }
}
