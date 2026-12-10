package org.pires.springstudy.financy.controller;

import jakarta.validation.Valid;
import org.pires.springstudy.financy.dto.pagamento.ComprovantePagamentoResponse;
import org.pires.springstudy.financy.dto.pagamento.PagamentoRequest;
import org.pires.springstudy.financy.service.PagamentoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

// Cobrança da taxa de matrícula (tabela cobranca_matricula) é um recurso diferente de /cobrancas.
@RestController
@RequestMapping("/v1/cobrancas-matricula")
public class CobrancaMatriculaController {

    private final PagamentoService pagamentoService;

    public CobrancaMatriculaController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    // Pagar = criar um pagamento para a cobrança
    @PostMapping("/{id}/pagamentos")
    public ResponseEntity<ComprovantePagamentoResponse> payCobrancaMatricula(@PathVariable UUID id,
                                                                             @RequestBody @Valid PagamentoRequest pagamentoRequest) {
        return new ResponseEntity<>(pagamentoService.payCobrancaMatricula(id, pagamentoRequest), HttpStatus.CREATED);
    }
}
