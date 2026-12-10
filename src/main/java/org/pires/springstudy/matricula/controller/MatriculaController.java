package org.pires.springstudy.matricula.controller;


import org.pires.springstudy.matricula.dto.matricula.AtualizarMatriculaRequest;
import org.pires.springstudy.matricula.dto.matricula.CancelamentoMatriculaRequest;
import jakarta.validation.Valid;
import org.pires.springstudy.matricula.dto.matricula.MatriculaAlunoResponse;
import org.pires.springstudy.matricula.dto.plano.AlterarPlanoRequest;
import org.pires.springstudy.matricula.service.MatriculaService;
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



    // O cancelamento vira um recurso (tem motivo e data).
    @PostMapping("/{matriculaId}/cancelamento")
    public ResponseEntity<Void> cancelarMatriculaAluno(@PathVariable UUID matriculaId,
                                                    @RequestBody @Valid CancelamentoMatriculaRequest motivoCancelamento) {

        matriculaService.cancelarMatriculaPedido(matriculaId, motivoCancelamento);



        // porque o cancelamento foi concluido e não há nada a devolver
        return ResponseEntity.noContent().build();

    }

    // PATCH no próprio recurso já significa "alterar parte dele".
    @PatchMapping("/{matriculaId}")
    public ResponseEntity<Void> alterarMatricula(
            @PathVariable UUID matriculaId,
            @Valid @RequestBody AtualizarMatriculaRequest matriculaAlunoDadosRequest) {

        matriculaService.alterarDadosMatricula(matriculaId, matriculaAlunoDadosRequest);


        // atualização concluida e não há nada a devolver
        return ResponseEntity.noContent().build();
    }

    // Trocar de plano cria um novo matricula_plano no histórico da matrícula.
    @PostMapping("/{matriculaId}/planos")
    public ResponseEntity<MatriculaAlunoResponse> alterarPlanoDoAluno(@PathVariable UUID matriculaId,
                                                                      @RequestBody @Valid AlterarPlanoRequest request) {
        return new ResponseEntity<>(matriculaService.alterarPlanoAluno(matriculaId, request.idPlano()), HttpStatus.OK);
    }


}
