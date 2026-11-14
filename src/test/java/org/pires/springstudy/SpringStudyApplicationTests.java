package org.pires.springstudy;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SpringStudyApplicationTests {
    // ta rodando sempre e precisa do banco em pé, por isso q quando eu rodo sem o docker ele da erro
    // soluçao pra isso é usar test containers que vao criar containers temporarios para fazerem testes de integraçao
    // e testes e2e para que minha aplicaçao possa rodar tranquilamente sem afetar a produçao
    // tambem é preciso usar profiles de teste.

    @Test
    void contextLoads() {
    }

}
