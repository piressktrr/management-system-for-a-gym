package org.pires.springstudy.service;


import org.pires.springstudy.dtos.request.alunoRegister.RegisterRequest;
import org.pires.springstudy.dtos.response.CobrancaPlanoResponse;
import org.pires.springstudy.dtos.response.alunoRegister.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class RegisterService {
    private final MatriculaService matriculaService;
    private final AlunoService alunoService;
    private final ContratoService contratoService;
    private final MatriculaPlanoService matriculaPlanoService;
    private final PlanoService planoService;
    private final CobrancaService cobrancaService;
    private final CobrancaMatriculaService cobrancaMatriculaService;

    public RegisterService(MatriculaService matriculaService, AlunoService alunoService,
                           ContratoService contratoService, MatriculaPlanoService matriculaPlanoService,
                           PlanoService planoService, CobrancaService cobrancaService,
                           CobrancaMatriculaService cobrancaMatriculaService) {
        this.matriculaService = matriculaService;
        this.alunoService = alunoService;
        this.contratoService = contratoService;
        this.matriculaPlanoService = matriculaPlanoService;
        this.planoService = planoService;
        this.cobrancaService = cobrancaService;
        this.cobrancaMatriculaService = cobrancaMatriculaService;
    }

    @Transactional(rollbackFor = Exception.class)
    public RegisterResponse saveTransactionalRegister(RegisterRequest registerRequest) {

        var aluno = alunoService.saveAluno(registerRequest.aluno()); // retorno um Aluno invés de um AlunoResponse, para passar ele no saveMatricula
        var matricula = matriculaService.saveMatricula(registerRequest.matricula(), aluno);
        var contrato = contratoService.saveContrato(registerRequest.contrato(), matricula);
        var plano = planoService.findById(registerRequest.planoId().id()); // pego o idCobranca do plano passado no json e retorno o do catalogo

        var matricula_plano = matriculaPlanoService.saveMatriculaPlano(registerRequest.matriculaPlano(),
                plano, matricula);

        var cobrancaPlano = cobrancaService.saveCobrancaPlano(matricula_plano);
        var cobrancaMatricula = cobrancaMatriculaService.saveCobrancaMatricula(matricula, BigDecimal.valueOf(60.00));

        return new RegisterResponse(
                new AlunoResponse(
                        aluno.getNome(),
                        aluno.getSobrenome(),
                        aluno.getSexo()),

                new MatriculaResponse(
                        matricula.getId(),
                        matricula.getDataMatricula(),
                        matricula.getValorMatricula(),
                        matricula.getStatus()),

                new ContratoResponse(
                        contrato.getDataAssinatura()
                ),

                new PlanoResponse(
                        plano.getTipoPlano(), plano.getValorPlano()
                ),

                new MatriculaPlanoResponse(
                        matricula_plano.getDataInicio(), matricula_plano.getDataFim()
                ),
                new CobrancaMatriculaResponse(
                        cobrancaMatricula.getId(),
                        cobrancaMatricula.getTipoCobranca(),
                        cobrancaMatricula.getStatusCobranca()
                ),
                new CobrancaPlanoResponse(
                        cobrancaPlano.getId(),
                        cobrancaPlano.getTipoCobranca(),
                        cobrancaPlano.getStatusCobranca()
                )
        );
    }
}
