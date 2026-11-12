package org.pires.springstudy.controller;

import org.pires.springstudy.service.CobrancaService;
import org.pires.springstudy.service.PagamentoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/cobrancas")
public class CobrancaController {
    private final CobrancaService cobrancaService;
    private final PagamentoService pagamentoService;

    public CobrancaController(CobrancaService cobrancaService, PagamentoService pagamentoService) {
        this.cobrancaService = cobrancaService;
        this.pagamentoService = pagamentoService;
    }

    @PostMapping("{id}/pagamentos")
    public ResponseEntity<?> pagamentoDeCobranca(@PathVariable UUID id) { // to pensando em passar o cpf ou nome e ja ver as cobranças q o aluno tem pra pagar

        return new ResponseEntity<>(pagamentoService.payCobrancaPlano(), HttpStatus.OK);
    }
}
