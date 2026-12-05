package org.pires.springstudy.infrastructure.logs;

import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuditoriaLogger{

    // logs = eventos, esse auditoria registra tudo e joga pros appenders (loki) que vão jogar pro logback e pro loki + grafana
    private final Logger AUDITORIA = LoggerFactory.getLogger(AuditoriaLogger.class);
    private final EntityManager entityManager;

    public AuditoriaLogger(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public <Entity, Campo, Id> void registrarAcao(Acao acao, Entity  entity, Id id, Campo  antes, Campo depois){


        AUDITORIA.atInfo().setMessage("Registrando Acao")
                .addKeyValue("requestId", UUID.randomUUID().toString())
                .addKeyValue("usuario", MDC.get("usuario"))
                .addKeyValue("acao", acao)
                .addKeyValue("entidade", entity.getClass().getSimpleName())
                .addKeyValue("id", id)
                .addKeyValue("antes", antes)
                .addKeyValue("depois", depois)
                .log();


    }


}
