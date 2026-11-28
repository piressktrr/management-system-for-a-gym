package org.pires.springstudy.controller;

import jakarta.validation.Valid;
import org.hibernate.validator.constraints.br.CPF;
import org.pires.springstudy.dtos.ContratoRequestSearch;
import org.pires.springstudy.dtos.MatriculaPlanoResponseSearch;
import org.pires.springstudy.dtos.PagamentoResponseSearch;
import org.pires.springstudy.dtos.request.alunoRegister.RegisterRequest;
import org.pires.springstudy.dtos.response.alunoSearch.AlunoResponseSearchWithCobrancas;
import org.pires.springstudy.dtos.response.alunoSearch.MatriculaResponseSearch;
import org.pires.springstudy.dtos.response.alunoRegister.AlunoResponse;
import org.pires.springstudy.dtos.response.alunoRegister.RegisterResponse;
import org.pires.springstudy.dtos.response.alunoSearch.AlunoResponseSearch;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusContrato;
import org.pires.springstudy.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/alunos")
public class AlunoController {

    private final RegisterService registerService; // injeçao por atributo só para teste

    private final AlunoService alunoService;

    private final MatriculaService matriculaService;

    private final PagamentoService pagamentoService;

    private final MatriculaPlanoService matriculaPlanoService;

    public AlunoController(RegisterService registerService,
                           AlunoService alunoService,
                           MatriculaService matriculaService,
                           PagamentoService pagamentoService,
                           MatriculaPlanoService matriculaPlano) {
        this.registerService = registerService;
        this.alunoService = alunoService;
        this.matriculaService = matriculaService;
        this.pagamentoService = pagamentoService;
        this.matriculaPlanoService = matriculaPlano;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> saveRegisterAluno(@Valid @RequestBody RegisterRequest registerRequest) {

        return new ResponseEntity<>(registerService.saveTransactionalRegister(registerRequest),
                HttpStatus.CREATED);


    }

    @GetMapping("/search/nome")
    public ResponseEntity<List<AlunoResponseSearch>> searchAlunosByName(@RequestParam("nome") String nome) {

        return new ResponseEntity<>(alunoService.searchAlunoByName(nome), HttpStatus.OK);
    }

    @GetMapping("/cobrancas/cpf")
    public ResponseEntity<AlunoResponseSearchWithCobrancas> searchAlunoByCPFForCobrancas(@RequestParam("cpf")
                                                                                             @Valid @CPF String cpf) {

        return new ResponseEntity<>(alunoService.searchAlunoByCPFForCobrancas(cpf), HttpStatus.OK);
    }


    @GetMapping("/cobrancas/status")
    // busca alunos por status da cobranca e por cobranca vencida = true ou false (se for true ignora os status da cobranca)
    public ResponseEntity<List<AlunoResponse>> searchAlunosByStatusCobranca(
            // name define o nome do parametro a ser bindado
            @RequestParam(name = "statusCobranca", required = false) StatusCobranca statusCobranca,
            @RequestParam(name = "cobrancaVencida", defaultValue = "false", required = false) boolean cobrancaVencida) {

        if (!cobrancaVencida) {
            return new ResponseEntity<>(alunoService.searchAlunoByStatusCobranca(statusCobranca), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(alunoService.searchAlunoByCobrancaVencida(), HttpStatus.OK);
        }

    }


    @GetMapping("/search/contratos")
    public ResponseEntity<?> searchAlunosByContrato(@RequestParam StatusContrato statusContrato) {

        return new ResponseEntity<>(alunoService.searchAlunosByContratoStatus(statusContrato), HttpStatus.OK);
    }


    @GetMapping("/{alunoId}/matriculas")
    public ResponseEntity<List<MatriculaResponseSearch>> searchAllMatriculasByAluno(@PathVariable UUID alunoId) {

        return new ResponseEntity<>(matriculaService.searchAllMatriculasByAluno(alunoId), HttpStatus.OK);
    }

    @GetMapping("/{alunoId}/pagamentos") // testar esse endpoint amanha
    public ResponseEntity<List<PagamentoResponseSearch>> consultarPagamentos(@PathVariable UUID alunoId) {

        return new ResponseEntity<>(pagamentoService.buscarHistoricoPagamentos(alunoId), HttpStatus.OK);

    }

    @GetMapping("/{alunoId}/planos") // testar esse endpoint amanha
    public ResponseEntity<List<MatriculaPlanoResponseSearch>> consultarPlanos(@PathVariable UUID alunoId) {


        return new ResponseEntity<>(matriculaPlanoService.searchPlanosByAluno(alunoId), HttpStatus.OK);

    }


//    //-> rematriculas para um aluno ja existente,
//    //chama o mesmo service de matricular do register
//    @PostMapping("/{idCobranca}/rematricular")
//    public ResponseEntity<?> rematricularAluno(@PathVariable UUID idCobranca){
//
//        return new ResponseEntity<>(matriculaService.rematricularAluno(idCobranca), HttpStatus.OK);
//    }


}
