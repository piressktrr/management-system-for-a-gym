package org.pires.springstudy.controller;

import org.pires.springstudy.service.CobrancaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/cobrancas")
public class CobrancaController {
    private final CobrancaService cobrancaService;

    public CobrancaController(CobrancaService cobrancaService) {
        this.cobrancaService = cobrancaService;
    }

    @PostMapping("{id}/pagamentos")
    public ResponseEntity<?> pagamentoDeCobranca(@PathVariable UUID id) { // to pensando em passar o cpf ou nome e ja ver as cobranças q o aluno tem pra pagar

        return new ResponseEntity<>(cobrancaService.payCobrancaPlano(), HttpStatus.OK);
    }
}
