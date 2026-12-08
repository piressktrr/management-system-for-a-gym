package org.pires.springstudy.financy.controller;


import org.pires.springstudy.financy.service.PagamentoService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/pagamentos")
public class PagamentoController {
    // consultar historico de pagamentos, de planos e de matriculas do aluno

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }




}
