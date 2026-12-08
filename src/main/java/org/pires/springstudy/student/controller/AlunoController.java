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

    @PostMapping("/register")
    public ResponseEntity<RegistroResponse> saveRegisterAluno(@Valid @RequestBody RegistroRequest registerRequest) {

        return new ResponseEntity<>(registerService.saveTransactionalRegister(registerRequest),
                HttpStatus.CREATED);


    }

    @GetMapping("/search/nome")
    public ResponseEntity<List<AlunoResponse>> searchAlunosByName(@RequestParam("nome") String nome) {

        return new ResponseEntity<>(alunoService.searchAlunoByName(nome), HttpStatus.OK);
    }

    @GetMapping("/dividas/cpf")
    public ResponseEntity<AlunoCobrancasResponse> searchAlunoByCPFForCobrancas(@RequestParam("cpf")
                                                                                             @Valid @CPF String cpf) {

        return new ResponseEntity<>(alunoService.searchAlunoByCPFForCobrancas(cpf), HttpStatus.OK);
    }


//    @GetMapping("/cobrancas/cpf")
//    public ResponseEntity<AlunoCobrancasResponse> searchAlunoByCPFForCobrancas(@RequestParam("cpf")
//                                                                               @Valid @CPF String cpf) {
//
//        return new ResponseEntity<>(alunoService.searchAlunoByCPFForCobrancas(cpf), HttpStatus.OK);
//    }


    @GetMapping("/cobrancas/status")
    // busca alunos por status da cobranca e por cobranca vencida = true ou false (se for true ignora os status da cobranca)
    public ResponseEntity<List<AlunoResponseWithoutID>> searchAlunosByStatusCobranca(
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
    public ResponseEntity<List<AlunoResponseWithoutID>> searchAlunosByContrato(@RequestParam StatusContrato statusContrato) {

        return new ResponseEntity<>(alunoService.searchAlunosByContratoStatus(statusContrato), HttpStatus.OK);
    }



    @GetMapping("/{alunoId}/matriculas")
    public ResponseEntity<List<MatriculaAlunoResponse>> searchAllMatriculasByAluno(@PathVariable UUID alunoId) {

        return new ResponseEntity<>(matriculaService.searchAllMatriculasByAluno(alunoId), HttpStatus.OK);
    }

    @GetMapping("/{alunoId}/pagamentos") // testar esse endpoint amanha
    public ResponseEntity<List<PagamentoHistoricoResponse>> consultarPagamentos(@PathVariable UUID alunoId) {

        return new ResponseEntity<>(pagamentoService.buscarHistoricoPagamentos(alunoId), HttpStatus.OK);

    }

    @GetMapping("/{alunoId}/planos") // testar esse endpoint amanha
    public ResponseEntity<List<PlanoHistoricoResponse>> consultarPlanos(@PathVariable UUID alunoId) {


        return new ResponseEntity<>(matriculaPlanoService.searchPlanosByAluno(alunoId), HttpStatus.OK);

    }


    //-> rematriculas para um aluno ja existente,
    //chama o mesmo service de matricular do register
    @PostMapping("/rematricular")
    public ResponseEntity<?> rematricularAluno(@RequestBody @Valid RematriculaRegister rematriculaRegister){

        return new ResponseEntity<>(rematriculaService.rematricularAluno(rematriculaRegister), HttpStatus.CREATED);
    }


}
