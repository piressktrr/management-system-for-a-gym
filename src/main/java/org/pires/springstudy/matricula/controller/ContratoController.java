package org.pires.springstudy.matricula.controller;

import org.pires.springstudy.infrastructure.entity.enums.StatusContrato;
import org.pires.springstudy.infrastructure.exceptions.InvalidRequestException;

import org.pires.springstudy.matricula.dto.contrato.ContratoResponseSearch;
import org.pires.springstudy.matricula.service.ContratoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    // Filtro da coleção.
    // Hoje só a lista de bloqueados existe (RN19); outro status devolve 400.
    @GetMapping(params = "status")
    public ResponseEntity<List<ContratoResponseSearch>> searchContratosBloqueado(@RequestParam StatusContrato status) {
        if (status != StatusContrato.BLOQUEADO) {
            throw new InvalidRequestException("Filtro suportado: status=BLOQUEADO");
        }

        return new ResponseEntity<>(contratoService.searchContratosBloqueadoWithAvisoOrNot(), HttpStatus.OK);
    }
}
