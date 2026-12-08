package org.pires.springstudy.resume.controller;

import org.pires.springstudy.resume.dto.ResumoResponse;
import org.pires.springstudy.resume.service.ResumoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/resumo")
public class ResumoController {
    private final ResumoService resumoService;

    public ResumoController(ResumoService resumoService) {
        this.resumoService = resumoService;
    }

    @GetMapping("/consulta")
    public ResponseEntity<ResumoResponse> consultarQntAlunosContratosAtivosBloqueadosCobrancasPendente(){

        return new ResponseEntity<>(resumoService.consultarResumo(), HttpStatus.OK);

    }
}
