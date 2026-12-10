package org.pires.springstudy.student.controller;


import org.pires.springstudy.financy.service.PagamentoService;
import org.pires.springstudy.matricula.service.MatriculaPlanoService;
import org.pires.springstudy.matricula.service.MatriculaService;
import org.pires.springstudy.matricula.service.RematriculaService;
import org.pires.springstudy.student.dto.AlunoCobrancasResponse;
import org.pires.springstudy.student.dto.AlunoResponse;
import org.pires.springstudy.student.dto.AlunoResponseWithoutID;
import org.pires.springstudy.matricula.dto.matricula.MatriculaAlunoResponse;
import org.pires.springstudy.financy.dto.pagamento.PagamentoHistoricoResponse;
import org.pires.springstudy.matricula.dto.plano.PlanoHistoricoResponse;
import org.pires.springstudy.student.dto.registro.RegistroRequest;
import org.pires.springstudy.student.dto.registro.RegistroResponse;
import jakarta.validation.Valid;
import org.hibernate.validator.constraints.br.CPF;
import org.pires.springstudy.matricula.dto.rematricula.RematriculaRegister;
import org.pires.springstudy.matricula.dto.rematricula.RematriculaRequest;
import org.pires.springstudy.matricula.dto.rematricula.RematriculaResponse;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusContrato;
import org.pires.springstudy.student.service.AlunoService;
import org.pires.springstudy.student.service.RegisterService;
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

    private final RematriculaService rematriculaService;


    public AlunoController(RegisterService registerService,
                           AlunoService alunoService,
                           MatriculaService matriculaService,
                           PagamentoService pagamentoService,
                           MatriculaPlanoService matriculaPlanoService,
                           RematriculaService rematriculaService) {
        this.registerService = registerService;
        this.alunoService = alunoService;
        this.matriculaService = matriculaService;
        this.pagamentoService = pagamentoService;
        this.matriculaPlanoService = matriculaPlanoService;
        this.rematriculaService = rematriculaService;
    }

    @PostMapping
    public ResponseEntity<RegistroResponse> saveRegisterAluno(@Valid @RequestBody RegistroRequest registerRequest) {

        return new ResponseEntity<>(registerService.saveTransactionalRegister(registerRequest),
                HttpStatus.CREATED);
    }


    @GetMapping(params = "nome")
    public ResponseEntity<List<AlunoResponse>> searchAlunosByName(@RequestParam("nome") String nome) {

        return new ResponseEntity<>(alunoService.searchAlunoByName(nome), HttpStatus.OK);
    }


    @GetMapping(params = "cpf")
    public ResponseEntity<List<AlunoResponse>> searchAlunoByCpf(@RequestParam("cpf") @Valid @CPF String cpf) {

        return new ResponseEntity<>(alunoService.searchAlunoByCpf(cpf), HttpStatus.OK);
    }


    @GetMapping(params = "statusCobranca")
    public ResponseEntity<List<AlunoResponseWithoutID>> searchAlunosByStatusCobranca(
            @RequestParam(name = "statusCobranca") StatusCobranca statusCobranca) {

        return new ResponseEntity<>(alunoService.searchAlunoByStatusCobranca(statusCobranca), HttpStatus.OK);
    }

    @GetMapping(params = "cobrancaVencida=true")
    public ResponseEntity<List<AlunoResponseWithoutID>> searchAlunosComCobrancaVencida() {

        return new ResponseEntity<>(alunoService.searchAlunoByCobrancaVencida(), HttpStatus.OK);
    }

    @GetMapping(params = "statusContrato")
    public ResponseEntity<List<AlunoResponseWithoutID>> searchAlunosByContrato(@RequestParam StatusContrato statusContrato) {

        return new ResponseEntity<>(alunoService.searchAlunosByContratoStatus(statusContrato), HttpStatus.OK);
    }

    @GetMapping("/{alunoId}/dividas")
    public ResponseEntity<AlunoCobrancasResponse> searchDividasByAluno(@PathVariable UUID alunoId) {

        return new ResponseEntity<>(alunoService.searchDividasByAlunoId(alunoId), HttpStatus.OK);
    }

    @GetMapping("/{alunoId}/matriculas")
    public ResponseEntity<List<MatriculaAlunoResponse>> searchAllMatriculasByAluno(@PathVariable UUID alunoId) {

        return new ResponseEntity<>(matriculaService.searchAllMatriculasByAluno(alunoId), HttpStatus.OK);
    }

    @GetMapping("/{alunoId}/pagamentos")
    public ResponseEntity<List<PagamentoHistoricoResponse>> consultarPagamentos(@PathVariable UUID alunoId) {

        return new ResponseEntity<>(pagamentoService.buscarHistoricoPagamentos(alunoId), HttpStatus.OK);
    }

    @GetMapping("/{alunoId}/planos")
    public ResponseEntity<List<PlanoHistoricoResponse>> consultarPlanos(@PathVariable UUID alunoId) {

        return new ResponseEntity<>(matriculaPlanoService.searchPlanosByAluno(alunoId), HttpStatus.OK);
    }

    // Rematricular = criar uma matrícula nova para um aluno que já existe.
    @PostMapping("/{alunoId}/matriculas")
    public ResponseEntity<RematriculaResponse> rematricularAluno(@PathVariable UUID alunoId,
                                                                @RequestBody @Valid RematriculaRequest request) {

        var rematriculaRegister = new RematriculaRegister(alunoId, request.planoId(),
                request.assinaturaAluno(), request.descricaoSaude());

        return new ResponseEntity<>(rematriculaService.rematricularAluno(rematriculaRegister), HttpStatus.CREATED);
    }


}
