package org.pires.springstudy.infrastructure.logs;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuditoriaLogger {

    // logs = eventos, esse auditoria registra tudo e joga pros appenders (loki) que vão jogar pro logback e pro loki + grafana
    // logger -> classe responsavel por disparar eventos de logs.


    private final Logger AUDITORIA = LoggerFactory.getLogger(AuditoriaLogger.class.getName());


    public <Entity, Campo, Id> void registrarAcao(Acao acao, Entity entity, Id id, Campo antes, Campo depois) {


        AUDITORIA.atInfo().setMessage("-- REGISTRANDO LOG DE AUDITORIA --")
                .addKeyValue("usuario", MDC.get("usuario"))
                .addKeyValue("acao", acao)
                .addKeyValue("entidade", entity.getClass().getSimpleName())
                .addKeyValue("id", id)
                .addKeyValue("campos_antes", antes)
                .addKeyValue("campos_alterados_depois", depois)
                .log();


    }


}
