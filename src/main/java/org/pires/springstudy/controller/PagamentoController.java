package org.pires.springstudy.controller;


import org.pires.springstudy.service.PagamentoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/pagamentos")
public class PagamentoController {
    // consultar historico de pagamentos, de planos e de matriculas do aluno

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }




}
