package org.pires.springstudy.infrastructure.entity.events;

import lombok.Getter;
import org.pires.springstudy.infrastructure.entity.enums.TipoPlano;

import java.util.UUID;

@Getter
public class PlanoEvent {
    private UUID id;
    private TipoPlano tipoPlanoAntigo;
    private TipoPlano tipoPlanoNovo;

    public PlanoEvent(UUID id, TipoPlano tipoPlanoAntigo, TipoPlano tipoPlanoNovo) {
        this.id = id;
        this.tipoPlanoAntigo = tipoPlanoAntigo;
        this.tipoPlanoNovo = tipoPlanoNovo;
    }
}
