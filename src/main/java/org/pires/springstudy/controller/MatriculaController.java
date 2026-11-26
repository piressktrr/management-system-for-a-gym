package org.pires.springstudy.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.pires.springstudy.dtos.request.MotivoCancelamentoRequest;
import org.pires.springstudy.dtos.request.alunoSearch.MatriculaAlunoDadosRequest;
import org.pires.springstudy.service.MatriculaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/matriculas")
public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }



    @PostMapping("/{matriculaId}/cancelar")
    public ResponseEntity<Void> cancelarMatriculaAluno(@PathVariable UUID matriculaId,
                                                    @RequestBody @Valid MotivoCancelamentoRequest motivoCancelamento) {

        matriculaService.cancelarMatricula(matriculaId, motivoCancelamento);



        // porque o cancelamento foi concluido e não há nada a devolver
        return ResponseEntity.noContent().build();

    }

    @PatchMapping("/{matriculaId}/atualizar")
    public ResponseEntity<Void> alterarMatricula(
            @PathVariable UUID matriculaId,
            @Valid @RequestBody MatriculaAlunoDadosRequest matriculaAlunoDadosRequest) {

        matriculaService.alterarDadosMatricula(matriculaId, matriculaAlunoDadosRequest);


        // atualização concluida e não há nada a devolver
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{matriculaId}/plano/alterar")
    public ResponseEntity<?> alterarPlanoDoAluno(@PathVariable UUID matriculaId, @RequestBody long idNovoPlano) {
        return new ResponseEntity<>(matriculaService.alterarPlanoAluno(matriculaId, idNovoPlano), HttpStatus.OK);
    }


}
