package org.pires.springstudy.controller;

import org.pires.springstudy.dtos.contrato.ContratoResponseSearch;
import org.pires.springstudy.infrastructure.entity.enums.StatusContrato;
import org.pires.springstudy.service.ContratoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/v1/contratos")
public class ContratoController {

    private final ContratoService contratoService;

    public ContratoController(ContratoService contratoService) {
        this.contratoService = contratoService;
    }

    @GetMapping("/search/bloqueados")
    public ResponseEntity<List<ContratoResponseSearch>> searchContratosBloqueado() {

        return new ResponseEntity<>(contratoService.searchContratosBloqueadoWithAvisoOrNot(), HttpStatus.OK);
    }
}
