package org.pires.springstudy.controller;

import jakarta.validation.Valid;
import org.pires.springstudy.dtos.ComprovantePagamentoResponse;
import org.pires.springstudy.dtos.request.PagamentoRequest;
import org.pires.springstudy.dtos.response.PagamentoResponse;
import org.pires.springstudy.service.CobrancaService;
import org.pires.springstudy.service.PagamentoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/cobrancas")
public class CobrancaController {
    private final CobrancaService cobrancaService;
    private final PagamentoService pagamentoService;

    public CobrancaController(CobrancaService cobrancaService, PagamentoService pagamentoService) {
        this.cobrancaService = cobrancaService;
        this.pagamentoService = pagamentoService;
    }


    @PostMapping("{id}/pagamentos")
    public ResponseEntity<ComprovantePagamentoResponse> payCobranca(@PathVariable UUID id,
                                                                    @RequestBody @Valid PagamentoRequest pagamentoRequest) {
        // to pensando em passar o cpf ou nome e ja ver as cobranças q o aluno tem pra pagar

        return new ResponseEntity<>(pagamentoService.payCobranca(id, pagamentoRequest), HttpStatus.CREATED);
    }

    @PostMapping("{id}/pagamentos/matriculas")
    public ResponseEntity<ComprovantePagamentoResponse> payCobrancaMatricula(@PathVariable UUID id,
                                                                  @RequestBody @Valid PagamentoRequest pagamentoRequest)
    {
        return new ResponseEntity<>(pagamentoService.payCobrancaMatricula(id, pagamentoRequest), HttpStatus.CREATED);
    }
}
