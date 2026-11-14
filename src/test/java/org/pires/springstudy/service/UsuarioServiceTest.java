package org.pires.springstudy.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.stubbing.OngoingStubbingImpl;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.OngoingStubbing;
import org.pires.springstudy.dtos.UsuarioRequestFixture;
import org.pires.springstudy.dtos.UsuarioResponseFixture;
import org.pires.springstudy.dtos.request.user.UsuarioRequest;
import org.pires.springstudy.dtos.response.user.UsuarioResponse;
import org.pires.springstudy.infrastructure.entity.Usuario;
import org.pires.springstudy.infrastructure.repository.UsuarioRepository;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

//@ExtendWith(SpringExtension.class)
// @SpringBootTest
// -> ver o que esses dois fazem


@ExtendWith(MockitoExtension.class) // não sobe o spring, só cria os mocks e faz os testes, é por isso q eh unitario
public class UsuarioServiceTest {

    @InjectMocks
    UsuarioService usuarioService;

    Usuario usuario;


    @Mock
    PasswordEncoder passwordEncoder;

    UsuarioResponse usuarioResponse;

    UsuarioRequest usuarioRequest;

    @BeforeEach
    public void setUp() {
        usuario = Usuario.builder()
                .nome("pedro").sobrenome("pires").identificadorLogin("pedropires@gmail.com").senha("1234").build();

        usuarioRequest =
                UsuarioRequestFixture.build("pedro", "pires", "pedropires@gmail.com", "1234");

        usuarioResponse =
                UsuarioResponseFixture.build("pedro", "pires", "pedropires@gmail.com");
    }

    @Test
    void needToSaveUser(){
        UsuarioResponse usuarioTeste = usuarioService.saveUser(usuarioRequest);
        // acertar esse teste pq vai dar erro pra krl
        // preciso aprender given, when, then usando o bddmockito ou mockito normal

        Assertions.assertEquals(usuarioResponse, usuarioTeste);
    }
}
