package org.pires.springstudy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@ActiveProfiles("dev")
@SpringBootTest
class SpringStudyApplicationTests {
    // ta rodando sempre e precisa do banco em pé, por isso q quando eu rodo sem o docker ele da erro
    // soluçao pra isso é usar test containers que vao criar containers temporarios para fazerem testes de integraçao
    // e testes e2e para que minha aplicaçao possa rodar tranquilamente sem afetar a produçao
    // tambem é preciso usar profiles de teste.

    // pelo que eu entendi, tenho que fazer uma classe que estende o generic container para tirar esse erro
    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine");
    // o container existe antes do teste subir com static


    @Test
    void contextLoads() {

    }

}
