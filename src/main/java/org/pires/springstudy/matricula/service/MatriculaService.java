package org.pires.springstudy.matricula.service;


import lombok.extern.slf4j.Slf4j;
import org.pires.springstudy.financy.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.entity.events.MatriculaAlterarDadosEvent;
import org.pires.springstudy.infrastructure.entity.events.MatriculaCancelamentoEvent;
import org.pires.springstudy.infrastructure.entity.events.PlanoEvent;
import org.pires.springstudy.infrastructure.exceptions.*;
import org.pires.springstudy.matricula.repository.ContratoRepository;
import org.pires.springstudy.matricula.repository.MatriculaPlanoRepository;
import org.pires.springstudy.matricula.repository.MatriculaRepository;
import org.pires.springstudy.matricula.repository.PlanoRepository;
import org.pires.springstudy.student.dto.AlunoResponse;
import org.pires.springstudy.matricula.dto.matricula.AtualizarMatriculaRequest;
import org.pires.springstudy.matricula.dto.matricula.CancelamentoMatriculaRequest;
import org.pires.springstudy.matricula.dto.matricula.MatriculaAlunoResponse;
import org.pires.springstudy.matricula.dto.matricula.MatriculaRequest;
import org.pires.springstudy.student.entity.Aluno;
import org.pires.springstudy.financy.entity.Cobranca;
import org.pires.springstudy.matricula.entity.Matricula;
import org.pires.springstudy.matricula.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;
import org.pires.springstudy.infrastructure.logs.Acao;
import org.pires.springstudy.infrastructure.logs.AuditoriaLogger;
import org.pires.springstudy.student.repository.AlunoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;

    private final CobrancaRepository cobrancaRepository;

    private final MatriculaPlanoRepository matriculaPlanoRepository;

    private final ContratoRepository contratoRepository;

    private final PlanoRepository planoRepository;

    private final AlunoRepository alunoRepository;

    private final Clock clock;

    @Autowired
    ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    AuditoriaLogger auditoriaLogger;

    public MatriculaService(MatriculaRepository matriculaRepository,
                            CobrancaRepository cobrancaRepository,
                            MatriculaPlanoRepository matriculaPlanoRepository,
                            ContratoRepository contratoRepository,
                            PlanoRepository planoRepository,
                            AlunoRepository alunoRepository,
                            Clock clock) {
        this.matriculaRepository = matriculaRepository;
        this.cobrancaRepository = cobrancaRepository;
        this.matriculaPlanoRepository = matriculaPlanoRepository;
        this.contratoRepository = contratoRepository;
        this.planoRepository = planoRepository;
        this.alunoRepository = alunoRepository;
        this.clock = clock;
    }


    private final static BigDecimal valorMatricula = BigDecimal.valueOf(60.0);
    private final static BigDecimal valorRematricula = BigDecimal.valueOf(30.0);

    public Matricula saveMatricula(MatriculaRequest matriculaRequest, Aluno aluno, LocalDateTime dataRecebida) {

        return matriculaRepository.save(
                new Matricula(aluno,
                        matriculaRequest.descricaoSaude(),
                        dataRecebida,
                        valorMatricula,
                        StatusMatricula.ATIVA,
                        "",
                        null)
        );
    }

    public Matricula saveRematricula(MatriculaRequest matriculaRequest, Aluno aluno, LocalDateTime dataRecebida) {

        return matriculaRepository.save(
                new Matricula(aluno,
                        matriculaRequest.descricaoSaude(),
                        dataRecebida,
                        valorRematricula,
                        StatusMatricula.ATIVA,
                        "",
                        null)
        );
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void salvarLogsCancelamentoMatricula(MatriculaCancelamentoEvent matriculaCancelamentoEvent) {
        auditoriaLogger.registrarAcao(Acao.MATRICULA_CANCELADA,
                "Matricula",
                matriculaCancelamentoEvent.getId(),
                StatusMatricula.ATIVA,
                matriculaCancelamentoEvent.getStatusMatricula() + " - " +
                        matriculaCancelamentoEvent.getDescricaoCancelamento());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void salvarLogsAlterarDadosMatricula(MatriculaAlterarDadosEvent matriculaAlterarDadosEvent) {
        auditoriaLogger.registrarAcao(Acao.MATRICULA_ALTERADA,
                "Matricula",
                matriculaAlterarDadosEvent.getId(),
                "",
                matriculaAlterarDadosEvent.getEmail() + " - " +
                        matriculaAlterarDadosEvent.getTelefone());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void salvarLogsAlterarPlanoAluno(PlanoEvent planoEvent) {
        auditoriaLogger.registrarAcao(Acao.PLANO_ALTERADO,
                "Plano",
                planoEvent.getId(),
                planoEvent.getTipoPlanoAntigo(),
                planoEvent.getTipoPlanoNovo());
    }

    @Transactional(rollbackFor = Exception.class)
    public void alterarDadosMatricula(UUID matriculaId, AtualizarMatriculaRequest matriculaAlunoDadosRequest) {
        var telefone = matriculaAlunoDadosRequest.telefone().replaceAll("\\D", "");
        var email = matriculaAlunoDadosRequest.email().toLowerCase();

        applicationEventPublisher.publishEvent(new MatriculaAlterarDadosEvent(
                matriculaId,
                telefone,
                email
        ));

        Matricula matricula = matriculaRepository.findById(matriculaId).orElseThrow(() ->
                new ResourceNotFoundException("Matricula não encontrada"));

        Aluno aluno = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado na matricula")).getAluno();

        if (matricula.getStatus() != StatusMatricula.ATIVA) {

            throw new InvalidMatriculaUpdateException("Uma matricula cancelada ou inativa não pode ser alterada");
        }

        if (!email.equals(aluno.getEmail()) && alunoRepository.existsByEmailAndIdNot(email, aluno.getId())) {

            throw new DuplicateAlunoException("Já existe um aluno com essas credenciais!!");
        }

        if (!telefone.equals(aluno.getTelefone()) && alunoRepository.existsByTelefone(telefone)) {

            throw new DuplicateAlunoException("Já existe um aluno com essas credenciais!!");
        }

        matricula.setDescricaoSaude(matriculaAlunoDadosRequest.descricaoSaude());
        matricula.getAluno().setEmail(email);
        matricula.getAluno().setTelefone(telefone);

        matriculaRepository.save(matricula);
    }

    // A transação garante que todas sejam persistidas juntas ou nenhuma delas.
    @Transactional(rollbackFor = Exception.class)
    public void cancelarMatriculaPedido(UUID matriculaId, CancelamentoMatriculaRequest motivoCancelamentoRequest) {
        LocalDateTime dataAtual = LocalDateTime.now(clock);
        // A regra é baseada em dia de calendário no fuso de Brasília:
        // Vencimento hoje não é dívida vencida; só uma data anterior bloqueia.

        applicationEventPublisher.publishEvent(new MatriculaCancelamentoEvent(
                StatusMatricula.CANCELADA,
                motivoCancelamentoRequest.motivoCancelamento(),
                matriculaId
        ));

        var cobrancasPendentes =
                cobrancaRepository.findAllByMatriculaPlano_Matricula_IdAndStatusCobranca(
                        matriculaId, StatusCobranca.PENDENTE);

        boolean existeCobrancaVencida =
                cobrancasPendentes.stream()
                        .map(Cobranca::getDataDeVencimento)
                        .anyMatch(dataVencimento -> dataVencimento.isBefore(dataAtual.toLocalDate()));

        if (existeCobrancaVencida) {
            throw new InvalidMatriculaCancellationException(
                    "Há cobrança vencida; a matrícula não pode ser cancelada.");
        }

        // Pendências ainda não vencidas são encerradas, mas continuam no histórico.
        cobrancasPendentes.forEach(
                cobranca -> cobranca.setStatusCobranca(StatusCobranca.CANCELADA));
        cobrancaRepository.saveAll(cobrancasPendentes);



        cancelarMatricula(matriculaId, motivoCancelamentoRequest);
    }


    // Coloquei requires new pq com a transaçao do cancelarMatriculas ela vai ser interrompida até acabar essa
    // requires new faz esse transactional todo e pausa o chamador dele para não ocasionar erros, até concluir essa
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void cancelarMatriculaInadimplencia(UUID matriculaId) {

        applicationEventPublisher.publishEvent(new MatriculaCancelamentoEvent(
                StatusMatricula.CANCELADA,
                "Inadimplência",
                matriculaId
        ));

        cancelarMatricula(matriculaId,
                new CancelamentoMatriculaRequest("Por inadimplência, cobrança sem pagar há mais de 50 dias!!"));

    }

    @Transactional(rollbackFor = Exception.class)
    public MatriculaAlunoResponse alterarPlanoAluno(UUID matriculaId, long idNovoPlano) {
        LocalDateTime dataAtual = LocalDateTime.now(clock);


        var plano = planoRepository.findById(idNovoPlano)
                .orElseThrow(() -> new PlanoNotFoundException("Recurso do plano não encontrado na base de dados!!"));

        var matricula = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new InvalidPlanoChangeException("Recurso de matricula não encontrado!"));

        var matriculaPlano =
                matriculaPlanoRepository.findAllByMatriculaAndDataFimIsNull(matricula);

        if (matriculaPlano.isEmpty()) {
            throw new ResourceNotFoundException("A lista de matricula-plano do aluno está vazia!!");
        }

        var cobranca = cobrancaRepository.findByMatriculaPlano(matriculaPlano.getLast());

        if (matriculaPlano.isEmpty()) {
            // [refactor] antes: IllegalCredentialsException
            throw new InvalidPlanoChangeException("Nenhum plano encontrado ja salvo para essa matricula");
        } else if (cobranca.isEmpty()) {
            throw new ResourceNotFoundException("Recursos de várias cobranças nao encontrados para o plano!");
        }

        // provavelmente tem como tirar esse monte de if e deixar mais clean
        if (matricula.getStatus().equals(StatusMatricula.CANCELADA)) {
            // [refactor] antes: IllegalCredentialsException
            throw new InvalidPlanoChangeException("A matricula está cancelada, impossivel alterar plano!!");
        }

        if (!matricula.getMotivoDesligamento().isEmpty()) {
            // [refactor] antes: IllegalCredentialsException
            throw new InvalidPlanoChangeException("A Matricula contém um motivo de desligamento, logo está cancelada, " +
                    "impossivel alterar plano!");
        }

        if (matriculaPlano.getFirst().getDataFim() != null) {
            // [refactor] antes: IllegalCredentialsException
            throw new InvalidPlanoChangeException("Algo está errado, o ultimp plano já é invalida/cancelada");
        }

        if (matriculaPlano.getFirst().getPlano().getId().equals(plano.getId())) {
            // [refactor] antes: IllegalArgumentException
            throw new InvalidPlanoChangeException("Plano já cadastrado para aluno atual!!");
        }

        // usando o getLast para pegar a ultima matriculaPlano que provavelmente está ativa
        if (cobranca.getFirst().getStatusCobranca().equals(StatusCobranca.CANCELADA)) {
            throw new InvalidPlanoChangeException("A cobrança está cancelada ou pendente, " +
                    "um plano só pode ser trocado com a cobrança em dia!!");

        }

        if (cobranca.getFirst().getStatusCobranca().equals(StatusCobranca.PENDENTE)
                && cobranca.getFirst().getDataDeVencimento().isBefore(LocalDate.now(clock))) {
            throw new InvalidPlanoChangeException("A cobrança do aluno está vencida na base de dados!!");
        }


        matriculaPlano.getLast().setDataFim(dataAtual.toLocalDate());


        var newMatriculaPlano = new MatriculaPlano(matriculaPlano.getLast().getMatricula(),
                plano, dataAtual.toLocalDate(), null);
        matriculaPlanoRepository.save(newMatriculaPlano);

        cobranca.getFirst().setMatriculaPlano(newMatriculaPlano);
        cobranca.getFirst().setValorAPagar(plano.getValorPlano());

        applicationEventPublisher.publishEvent(new PlanoEvent(
                newMatriculaPlano.getId(),
                matriculaPlano.getLast().getPlano().getTipoPlano(),
                newMatriculaPlano.getPlano().getTipoPlano()
        ));

        return new MatriculaAlunoResponse(matriculaId,
                new AlunoResponse(newMatriculaPlano.getMatricula().getAluno().getId(),
                        newMatriculaPlano.getMatricula().getAluno().getNome(),
                        newMatriculaPlano.getMatricula().getAluno().getSobrenome(),
                        newMatriculaPlano.getMatricula().getAluno().getSexo()
                ),
                newMatriculaPlano.getMatricula().getDataMatricula(),
                newMatriculaPlano.getMatricula().getStatus());

    }

    public List<MatriculaAlunoResponse> searchAllMatriculasByAluno(UUID alunoId) {


        var aluno = alunoRepository.findById(alunoId).orElseThrow(() -> new AlunoNotFoundException("Aluno não encontrado!! "));
        var lista = matriculaRepository.findAllMatriculasByAluno(aluno.getId());

        return lista.stream().map(m ->
                        new MatriculaAlunoResponse(
                                m.getId(),
                                new AlunoResponse(
                                        m.getAluno().getId(),
                                        m.getAluno().getNome(),
                                        m.getAluno().getSobrenome(),
                                        m.getAluno().getSexo()),
                                m.getDataMatricula(),
                                m.getStatus()))
                .toList();
    }

    // Metodo que coordena varias etapas para cancelar uma matricula
    private void cancelarMatricula(UUID matriculaId, CancelamentoMatriculaRequest cancelamentoMatriculaRequest) {
        LocalDateTime dataAgora = LocalDateTime.now(clock);

        // O service busca  matrícula e usa suas relações para chegar ao aluno (`matricula.getAluno()`),
        // Ao contrato e ao vínculo atual em `MatriculaPlano`.

        // TIVE MUITA AJUDA DA I.A NESSE METODO

        var matricula = matriculaRepository.findById(matriculaId).orElseThrow(() ->
                new ResourceNotFoundException("Matricula não encontrada!"));

        if (matricula.getStatus() != StatusMatricula.ATIVA) {
            throw new InvalidMatriculaCancellationException(
                    "Somente uma matrícula ativa pode ser cancelada.");
        }


        // Uma matrícula pode ter vínculos históricos, mas deve ter um único
        // vínculo atual (dataFim nula). Não escolhemos um vínculo ao acaso.
        var todasAsMatriculasPlanosAtuais =
                matriculaPlanoRepository.findAllByMatriculaAndDataFimIsNull(matricula);

        if (todasAsMatriculasPlanosAtuais.size() != 1) {
            throw new InvalidMatriculaCancellationException(
                    "A matrícula deve ter exatamente um vínculo de plano atual.");
        }

        var matriculaPlano = todasAsMatriculasPlanosAtuais.getFirst();

        var contrato = contratoRepository.findByMatricula(matricula)
                .orElseThrow(() ->
                        new InvalidMatriculaCancellationException(
                                "A matrícula não possui contrato para encerrar."));


        // Atualiza o vínculo individual do aluno com o plano, sem alterar
        // o registro do plano compartilhado no catálogo.
        matriculaPlano.setDataFim(dataAgora.toLocalDate());
        matriculaPlanoRepository.save(matriculaPlano);

        // Encerra o contrato associado à matrícula.
        contrato.setDataEncerramento(dataAgora);
        contratoRepository.save(contrato);

        // Registra o cancelamento na matrícula e preserva seu histórico.
        matricula.setStatus(StatusMatricula.CANCELADA);
        matricula.setMotivoDesligamento(cancelamentoMatriculaRequest.motivoCancelamento());
        matricula.setDataDesligamento(dataAgora);
        matriculaRepository.save(matricula);
    }

    private LocalDateTime getDataAtual() {
        return LocalDateTime.now(clock);
    }

}
