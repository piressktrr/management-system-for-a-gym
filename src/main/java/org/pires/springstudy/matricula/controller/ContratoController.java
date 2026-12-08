package org.pires.springstudy.matricula.controller;

import org.pires.springstudy.matricula.dto.contrato.ContratoResponseSearch;
import org.pires.springstudy.matricula.service.ContratoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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
