package org.pires.springstudy.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class TimeConfiguration {


    // classe de configuraçao que vai configurar as instancias do clock com a zona default de cada sistema

    // serve para a aplicação toda
    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("America/Sao_Paulo"));
    }

}
