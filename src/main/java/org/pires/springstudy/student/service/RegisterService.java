package org.pires.springstudy.student.service;



import org.pires.springstudy.financy.service.CobrancaService;
import org.pires.springstudy.matricula.service.*;
import org.pires.springstudy.student.dto.AlunoResponseWithoutID;
import org.pires.springstudy.financy.dto.cobranca.CobrancaMatriculaResponse;
import org.pires.springstudy.financy.dto.cobranca.CobrancaResponse;
import org.pires.springstudy.matricula.dto.contrato.ContratoResponse;
import org.pires.springstudy.matricula.dto.plano.MatriculaPlanoResponse;
import org.pires.springstudy.matricula.dto.matricula.MatriculaResponse;
import org.pires.springstudy.matricula.dto.plano.PlanoResumoResponse;
import org.pires.springstudy.student.dto.registro.RegistroRequest;
import org.pires.springstudy.student.dto.registro.RegistroResponse;
import org.pires.springstudy.infrastructure.entity.events.AlunoEvent;
import org.pires.springstudy.infrastructure.logs.Acao;
import org.pires.springstudy.infrastructure.logs.AuditoriaLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class RegisterService {
    private final MatriculaService matriculaService;
    private final AlunoService alunoService;
    private final ContratoService contratoService;
    private final MatriculaPlanoService matriculaPlanoService;
    private final PlanoService planoService;
    private final CobrancaService cobrancaService;
    private final CobrancaMatriculaService cobrancaMatriculaService;
    private final Clock clock;

    @Autowired
    ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    AuditoriaLogger auditoriaLogger;

    public RegisterService(MatriculaService matriculaService, AlunoService alunoService,
                           ContratoService contratoService, MatriculaPlanoService matriculaPlanoService,
                           PlanoService planoService, CobrancaService cobrancaService,
                           CobrancaMatriculaService cobrancaMatriculaService,
                           Clock clock) {
        this.matriculaService = matriculaService;
        this.alunoService = alunoService;
        this.contratoService = contratoService;
        this.matriculaPlanoService = matriculaPlanoService;
        this.planoService = planoService;
        this.cobrancaService = cobrancaService;
        this.cobrancaMatriculaService = cobrancaMatriculaService;
        this.clock = clock;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void salvarLogsRegistroAluno(AlunoEvent alunoEvent) {
        auditoriaLogger.registrarAcao(
                Acao.ALUNO_REGISTRADO,
                "Aluno",
                alunoEvent.getAlunoId(),
                "",
                alunoEvent.getAlunoId() + " - " + alunoEvent.getMatriculaId()
        );
    }

    @Transactional(rollbackFor = Exception.class)
    public RegistroResponse saveTransactionalRegister(RegistroRequest registerRequest) {
        LocalDateTime getDataAtual =  LocalDateTime.now(clock);

        var aluno = alunoService.saveAluno(registerRequest.aluno()); // retorno um Aluno invés de um AlunoResumoResponse, para passar ele no saveMatricula
        var matricula = matriculaService.saveMatricula(registerRequest.matricula(), aluno, getDataAtual);
        var contrato = contratoService.saveContrato(registerRequest.contrato(), matricula, getDataAtual);
        var plano = planoService.findById(registerRequest.planoId().id()); // pego o idCobranca do plano passado no json e retorno o do catalogo

        var matricula_plano = matriculaPlanoService.saveMatriculaPlano(
                plano, matricula, getDataAtual);

        var cobrancaMatricula = cobrancaMatriculaService.saveCobrancaMatricula(matricula, matricula.getValorMatricula(),
                getDataAtual);
        var cobrancaPlano = cobrancaService.saveCobrancaPlano(matricula_plano);

        applicationEventPublisher.publishEvent(
            new AlunoEvent(
                    aluno.getId(),
                    matricula.getId()
            )
        );

        return new RegistroResponse(
                new AlunoResponseWithoutID(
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

                new PlanoResumoResponse(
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
                new CobrancaResponse(
                        cobrancaPlano.getId(),
                        cobrancaPlano.getTipoCobranca(),
                        cobrancaPlano.getStatusCobranca()
                )
        );
    }
}
