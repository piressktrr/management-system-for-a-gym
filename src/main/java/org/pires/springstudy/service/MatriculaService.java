package org.pires.springstudy.service;



import lombok.extern.slf4j.Slf4j;
import org.pires.springstudy.infrastructure.exceptions.*;
import org.pires.springstudy.dtos.aluno.AlunoResponse;
import org.pires.springstudy.dtos.matricula.AtualizarMatriculaRequest;
import org.pires.springstudy.dtos.matricula.CancelamentoMatriculaRequest;
import org.pires.springstudy.dtos.matricula.MatriculaAlunoResponse;
import org.pires.springstudy.dtos.matricula.MatriculaRequest;
import org.pires.springstudy.dtos.matricula.MatriculaResponse;
import org.pires.springstudy.infrastructure.entity.Aluno;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.Matricula;
import org.pires.springstudy.infrastructure.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;
import org.pires.springstudy.infrastructure.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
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

    public Matricula saveMatricula(MatriculaRequest matriculaRequest, Aluno aluno) {

        return matriculaRepository.save(
                new Matricula(aluno,
                        matriculaRequest.descricaoSaude(),
                        LocalDateTime.now(),
                        BigDecimal.valueOf(60.00),
                        StatusMatricula.ATIVA,
                        "",
                        null)
        );
    }


    @Transactional(rollbackFor = Exception.class)
    public void alterarDadosMatricula(UUID matriculaId, AtualizarMatriculaRequest matriculaAlunoDadosRequest) {
        var telefone = matriculaAlunoDadosRequest.telefone().replaceAll("\\D", "");
        var email = matriculaAlunoDadosRequest.email().toLowerCase();


        Matricula matricula = matriculaRepository.findById(matriculaId).orElseThrow(() ->
                new ResourceNotFoundException("Matricula não encontrada"));

        Aluno aluno = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new ResourceNotFoundException("Aluno não encontrado na matricula")).getAluno();

        if (matricula.getStatus() != StatusMatricula.ATIVA) {
            // [refactor] antes: IllegalArgumentException
            throw new InvalidMatriculaUpdateException("Uma matricula cancelada ou inativa não pode ser alterada");
        }

        if (!email.equals(aluno.getEmail()) && alunoRepository.existsByEmailAndIdNot(email, aluno.getId())) {
            // [refactor] antes: IllegalCredentialsException
            throw new DuplicateAlunoException("Já existe um aluno com essas credenciais!!");
        }

        if (!telefone.equals(aluno.getTelefone())) {
            // [refactor] antes: IllegalCredentialsException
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

        // A regra é baseada em dia de calendário no fuso de Brasília:
        // Vencimento hoje não é dívida vencida; só uma data anterior bloqueia.

        var cobrancasPendentes =
                cobrancaRepository.findAllByMatriculaPlano_Matricula_IdAndStatusCobranca(
                        matriculaId, StatusCobranca.PENDENTE);

        boolean existeCobrancaVencida =
                cobrancasPendentes.stream()
                        .map(Cobranca::getDataDeVencimento)
                        .anyMatch(dataVencimento -> dataVencimento.isBefore(LocalDate.now(ZoneId.of("America/Sao_Paulo"))));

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
    // mas o mandatory faz um papel parecido, entao provavelmente é uma das duas
    // requires new faz esse transactional todo e pausa o chamador dele para não ocasionar erros, até concluir essa
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void cancelarMatriculaInadimplencia(UUID matriculaId) {
        try {
            cancelarMatricula(matriculaId,
                    new CancelamentoMatriculaRequest("Por inadimplência, cobrança sem pagar há mais de 50 dias!!"));
        } catch (Exception e) {
            log.info(e.getLocalizedMessage());
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        }
    }


    // Metodo que coordena varias etapas para cancelar uma matricula
    private void cancelarMatricula(UUID matriculaId, CancelamentoMatriculaRequest cancelamentoMatriculaRequest){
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
        matriculaPlano.setDataFim(getDataAtual().toLocalDate());
        matriculaPlanoRepository.save(matriculaPlano);

        // Encerra o contrato associado à matrícula.
        contrato.setDataEncerramento(getDataAtual());
        contratoRepository.save(contrato);

        // Registra o cancelamento na matrícula e preserva seu histórico.
        matricula.setStatus(StatusMatricula.CANCELADA);
        matricula.setMotivoDesligamento(cancelamentoMatriculaRequest.motivoCancelamento());
        matricula.setDataDesligamento(getDataAtual());
        matriculaRepository.save(matricula);
    }


    @Transactional(rollbackFor =  Exception.class)
    public MatriculaAlunoResponse alterarPlanoAluno(UUID matriculaId, long idNovoPlano){

        var plano = planoRepository.findById(idNovoPlano)
                .orElseThrow(() -> new PlanoNotFoundException("Recurso do plano não encontrado na base de dados!!"));

        var matricula = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new ResourceNotFoundException("Recurso de matricula não encontrado!"));

        var matriculaPlano =
                matriculaPlanoRepository.findAllByMatriculaAndDataFimIsNull(matricula);


        var cobranca = cobrancaRepository.findByMatriculaPlano(matriculaPlano.getLast());

        if (matriculaPlano.isEmpty()) {
            // [refactor] antes: IllegalCredentialsException
            throw new InvalidPlanoChangeException("Nenhum plano encontrado ja salvo para essa matricula");
        } else if(cobranca.isEmpty()) {
            throw new ResourceNotFoundException("Recursos de várias cobranças nao encontrados para o plano!");
        }

        // provavelmente tem como tirar esse monte de if e deixar mais clean
        if (matricula.getStatus().equals(StatusMatricula.CANCELADA) ) {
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
        if (cobranca.getFirst().getStatusCobranca().equals(StatusCobranca.CANCELADA))  {
            throw new InvalidPlanoChangeException("A cobrança está cancelada ou pendente, " +
                    "um plano só pode ser trocado com a cobrança em dia!!");

        }

        matriculaPlano.getLast().setDataFim(LocalDate.now(clock));
        // aqui entram varias validações, uma dela é checar no service se uma matricula plano tem data fim diferente de nulo
        // ja que varias matriculas planos vao conter o mesmo id de aluno
        // tambem tenho que validar isso, pra buscar sempre a certa

        var newMatriculaPlano = new MatriculaPlano(matriculaPlano.getLast().getMatricula(),
                plano, LocalDate.now(clock), null);
        matriculaPlanoRepository.save(newMatriculaPlano);

        cobranca.getFirst().setMatriculaPlano(newMatriculaPlano);
        cobranca.getFirst().setValorAPagar(plano.getValorPlano());



        return new MatriculaAlunoResponse(matriculaId,
                new AlunoResponse(newMatriculaPlano.getMatricula().getAluno().getId(),
                        newMatriculaPlano.getMatricula().getAluno().getNome(),
                        newMatriculaPlano.getMatricula().getAluno().getSobrenome(),
                        newMatriculaPlano.getMatricula().getAluno().getSexo()
                        ),
                newMatriculaPlano.getMatricula().getDataMatricula(),
                newMatriculaPlano.getMatricula().getStatus());

    }

    private LocalDateTime getDataAtual() {
        return LocalDateTime.now(clock);
    }

}
