package org.pires.springstudy.service;

import org.pires.springstudy.dtos.aluno.AlunoResponseWithoutID;
import org.pires.springstudy.dtos.cobranca.CobrancaMatriculaResponse;
import org.pires.springstudy.dtos.cobranca.CobrancaResponse;
import org.pires.springstudy.dtos.contrato.ContratoRequest;
import org.pires.springstudy.dtos.contrato.ContratoResponse;
import org.pires.springstudy.dtos.matricula.MatriculaRequest;
import org.pires.springstudy.dtos.matricula.MatriculaResponse;
import org.pires.springstudy.dtos.plano.MatriculaPlanoResponse;
import org.pires.springstudy.dtos.plano.PlanoResumoResponse;
import org.pires.springstudy.dtos.rematricula.RematriculaRegister;
import org.pires.springstudy.dtos.rematricula.RematriculaResponse;
import org.pires.springstudy.infrastructure.entity.*;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;
import org.pires.springstudy.infrastructure.entity.events.RematriculaEvent;
import org.pires.springstudy.infrastructure.exceptions.*;
import org.pires.springstudy.infrastructure.logs.Acao;
import org.pires.springstudy.infrastructure.logs.AuditoriaLogger;
import org.pires.springstudy.infrastructure.repository.AlunoRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.MatriculaRepository;
import org.pires.springstudy.infrastructure.repository.PlanoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class RematriculaService {
    private final AlunoRepository alunoRepository;
    private final MatriculaRepository matriculaRepository;
    private final CobrancaRepository cobrancaRepository;
    private final PlanoRepository planoRepository;

    private final MatriculaService matriculaService;
    private final ContratoService contratoService;
    private final MatriculaPlanoService matriculaPlanoService;
    private final CobrancaService cobrancaService;
    private final CobrancaMatriculaService cobrancaMatriculaService;
    private final Clock clock;

    @Autowired
    AuditoriaLogger auditoriaLogger;
    @Autowired
    ApplicationEventPublisher applicationEventPublisher;

    public RematriculaService(AlunoRepository alunoRepository,
                              MatriculaRepository matriculaRepository,
                              CobrancaRepository cobrancaRepository,
                              MatriculaService matriculaService,
                              ContratoService contratoService,
                              MatriculaPlanoService matriculaPlanoService,
                              CobrancaService cobrancaService,
                              CobrancaMatriculaService cobrancaMatriculaService,
                              PlanoRepository planoRepository,
                              Clock clock) {
        this.alunoRepository = alunoRepository;
        this.matriculaRepository = matriculaRepository;
        this.cobrancaRepository = cobrancaRepository;
        this.matriculaService = matriculaService;
        this.contratoService = contratoService;
        this.matriculaPlanoService = matriculaPlanoService;
        this.cobrancaService = cobrancaService;
        this.cobrancaMatriculaService = cobrancaMatriculaService;
        this.planoRepository = planoRepository;
        this.clock = clock;
    }

    private LocalDateTime getDataAtual() {
        return LocalDateTime.now(clock);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void salvarLogsRematricula(RematriculaEvent rematriculaEvent) {
        auditoriaLogger.registrarAcao(Acao.REMATRICULA,
                rematriculaEvent,
                rematriculaEvent.getId(),
                "",
                rematriculaEvent.getMatricula() + " - " +
                        rematriculaEvent.getPlano() + " - " +
                        rematriculaEvent.getValorTaxa());
    }

    @Transactional(rollbackFor = Exception.class)
    public RematriculaResponse rematricularAluno(RematriculaRegister rematriculaRegister) {
        LocalDateTime dataAtual = LocalDateTime.now(clock);

        Optional<Aluno> aluno = Optional.of(alunoRepository.findById(rematriculaRegister.alunoId())
                .orElseThrow(() -> new AlunoNotFoundException("Aluno não foi encontrado na base de dados!!")));

        Optional<Plano> plano = Optional.of(planoRepository.findById(rematriculaRegister.planoId())
                .orElseThrow(() -> new PlanoNotFoundException("plano não encontrado na base de dados!!")));

        List<Matricula> matriculaAntigaAluno = matriculaRepository.findAllMatriculasByAluno(aluno.get().getId());


        List<Cobranca> cobrancas =
                cobrancaRepository.findAllByMatriculaPlano_Matricula_Aluno_Cpf(aluno.get().getCpf())
                        .stream()
                        .filter(c -> c.getStatusCobranca().equals(StatusCobranca.PENDENTE))
                        .toList();


        if (matriculaAntigaAluno.isEmpty()) {
            throw new ResourceNotFoundException("Lista de matriculas para o aluno está vazia!!");
        }

        matriculaAntigaAluno.forEach(matricula -> {
            if (matricula.getStatus().equals(StatusMatricula.ATIVA)) {
                throw new IllegalMatriculaException("Uma matricula está ativa para o aluno, então ele não pode se rematricular!!");
            } else if (matricula.getDataDesligamento() == null) {
                throw new IllegalMatriculaException("A data de desligamento está nulo" +
                        " para o aluno, então ele não pode se rematricular!!");
            }
        });

        if (!cobrancas.isEmpty()) {
            throw new CobrancaIsPendenteForAluno("de algum modo, há cobranças pendentes para o aluno que está " +
                    "com a matricula cancelada/inativa!");
        }



        Matricula novaMatricula = matriculaService.saveRematricula(
                new MatriculaRequest(rematriculaRegister.descricaoSaude()),
                aluno.get(), dataAtual);

        Contrato novoContrato = contratoService.saveContrato(new ContratoRequest(rematriculaRegister.assinaturaAluno()),
                novaMatricula, dataAtual);

        MatriculaPlano novaMatriculaPlano = matriculaPlanoService.saveMatriculaPlano(plano.get(), novaMatricula, dataAtual);

        var cobrancaMensalidade = cobrancaService.saveCobrancaPlano(novaMatriculaPlano);
        var cobrancaMatricula = cobrancaMatriculaService.saveCobrancaMatricula(novaMatricula, novaMatricula.getValorMatricula(), dataAtual);


        applicationEventPublisher.publishEvent(new RematriculaEvent(
                novaMatricula.getId(),
                novaMatricula.getStatus(),
                novaMatriculaPlano.getPlano().getTipoPlano(),
                novaMatricula.getValorMatricula()
        ));

        return new RematriculaResponse(
                new AlunoResponseWithoutID(
                        aluno.get().getNome(),
                        aluno.get().getSobrenome(),
                        aluno.get().getSexo()),

                new MatriculaResponse(novaMatricula.getId(),
                        novaMatricula.getDataMatricula(),
                        novaMatricula.getValorMatricula(),
                        novaMatricula.getStatus()),

                new ContratoResponse(novoContrato.getDataAssinatura()),

                new PlanoResumoResponse(
                        plano.get().getTipoPlano(),
                        plano.get().getValorPlano()),

                new MatriculaPlanoResponse(
                        novaMatriculaPlano.getDataInicio(),
                        novaMatriculaPlano.getDataFim()),

                new CobrancaMatriculaResponse(
                        cobrancaMatricula.getId(),
                        cobrancaMatricula.getTipoCobranca(),
                        cobrancaMatricula.getStatusCobranca()),
                new CobrancaResponse(
                        cobrancaMensalidade.getId(),
                        cobrancaMensalidade.getTipoCobranca(),
                        cobrancaMensalidade.getStatusCobranca())
                );


    }
}
