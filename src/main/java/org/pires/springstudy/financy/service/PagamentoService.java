package org.pires.springstudy.financy.service;


import jakarta.persistence.EntityManager;
import org.pires.springstudy.financy.entity.Cobranca;
import org.pires.springstudy.financy.entity.ComprovantePagamento;
import org.pires.springstudy.financy.entity.Pagamento;
import org.pires.springstudy.financy.repository.CobrancaRepository;
import org.pires.springstudy.financy.repository.ComprovantePagamentoRepository;
import org.pires.springstudy.financy.repository.PagamentoRepository;
import org.pires.springstudy.infrastructure.entity.enums.*;
import org.pires.springstudy.infrastructure.exceptions.*;
import org.pires.springstudy.financy.dto.pagamento.ComprovantePagamentoResponse;
import org.pires.springstudy.financy.dto.pagamento.PagamentoHistoricoResponse;
import org.pires.springstudy.financy.dto.pagamento.PagamentoRequest;
import org.pires.springstudy.financy.dto.pagamento.PagamentoResponse;
import org.pires.springstudy.infrastructure.logs.Acao;
import org.pires.springstudy.infrastructure.logs.AuditoriaLogger;
import org.pires.springstudy.infrastructure.entity.events.PagamentoEvent;
import org.pires.springstudy.matricula.entity.CobrancaMatricula;
import org.pires.springstudy.matricula.repository.CobrancaMatriculaRepository;
import org.pires.springstudy.infrastructure.onlylogic.CalculadoraVencimentoCobranca;
import org.pires.springstudy.user.entity.Usuario;
import org.pires.springstudy.user.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class PagamentoService {

    // injeto a depedencia do clock para epgar a config do timeconfig
    private final Clock clock;
    private final CobrancaRepository cobrancaRepository;
    private final PagamentoRepository pagamentoRepository;
    private final CobrancaMatriculaRepository cobrancaMatriculaRepository;
    private final ComprovantePagamentoRepository comprovantePagamentoRepository;
    private final UsuarioRepository usuarioRepository;
    private final EntityManager entityManager;
    private final AuditoriaLogger auditoriaLogger;

    @Autowired
    ApplicationEventPublisher applicationEventPublisher;

    public PagamentoService(Clock clock, CobrancaRepository cobrancaRepository, PagamentoRepository pagamentoRepository, CobrancaMatriculaRepository cobrancaMatriculaRepository, ComprovantePagamentoRepository comprovantePagamentoRepository, UsuarioRepository usuarioRepository, EntityManager entityManager, AuditoriaLogger auditoriaLogger) {
        this.clock = clock;
        this.cobrancaRepository = cobrancaRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.cobrancaMatriculaRepository = cobrancaMatriculaRepository;
        this.comprovantePagamentoRepository = comprovantePagamentoRepository;
        this.usuarioRepository = usuarioRepository;
        this.entityManager = entityManager;
        this.auditoriaLogger = auditoriaLogger;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void salvarLogs(PagamentoEvent pagamentoEvent) {
        if (pagamentoEvent.getMetodoPagamento().equals(MetodoPagamento.DINHEIRO)) {
            auditoriaLogger.registrarAcao(
                    Acao.PAGAMENTO_APROVADO,
                    "Pagamento",
                    pagamentoEvent.getId(),
                    "",
                    pagamentoEvent.getCobranca() +
                            " - " +
                            pagamentoEvent.getMetodoPagamento() +
                            " - " +
                            pagamentoEvent.getStatusPagamento());

        } else if (pagamentoEvent.getStatusPagamento().equals(StatusPagamento.RECUSADO)) {
            auditoriaLogger.registrarAcao(
                    Acao.PAGAMENTO_RECUSADO,
                    "Pagamento",
                    pagamentoEvent.getId(),
                    "",
                    pagamentoEvent.getCobranca() +
                            " - " +
                            pagamentoEvent.getMetodoPagamento() +
                            " - "
                            + pagamentoEvent.getStatusPagamento());

        } else if (pagamentoEvent.getStatusPagamento().equals(StatusPagamento.APROVADO)) {
            auditoriaLogger.registrarAcao(
                    Acao.PAGAMENTO_APROVADO,
                    "Pagamento",
                    pagamentoEvent.getId(),
                    "",
                    pagamentoEvent.getCobranca() +
                            " - " +
                            pagamentoEvent.getMetodoPagamento() +
                            " - " +
                            pagamentoEvent.getStatusPagamento());

        }


    }


    // Ambos métodos abaixo são transactional para darem rollback caso der algum erro e não persistir nada
    @Transactional(rollbackFor = Exception.class, noRollbackFor = PaymentRefusedException.class)
    public ComprovantePagamentoResponse payCobranca(UUID idCobranca, PagamentoRequest pagamentoRequest) {
        Usuario usuario = null;
        LocalDateTime dataAtual = LocalDateTime.now(clock);

        // checa a cobranca inteira, se ela ja esta paga ou cancelada, ou se nao existe
        var cobranca = cobrancaRepository.findById(idCobranca)
                .orElseThrow(() -> new ResourceNotFoundException("Cobranca não existe na base de dados!"));

        if (cobranca.getStatusCobranca() == StatusCobranca.PAGA) {
            throw new CobrancaAlreadyPaidException("The cobranca has been paid!!");
        } else if (cobranca.getStatusCobranca() == StatusCobranca.CANCELADA) {
            // [refactor] antes: IllegalStateException
            throw new CobrancaCanceladaException("The cobranca has been cancelada!!");
        }

        if (pagamentoRequest.metodoPagamento() == MetodoPagamento.DINHEIRO) {
            usuario = getUser();
        }

        // se for dinheiro ou aprovada, salva a proxima cobranca e o pagamento aprovado
        if (pagamentoRequest.metodoPagamento() == MetodoPagamento.DINHEIRO || pagamentoRequest.aprovado()) {
            LocalDate proximaCobrancaMensal = null;

            Pagamento pagamento = salvarPagamentoPlanoAprovado(cobranca, pagamentoRequest, usuario);
            // realizo o flush com o hibernate para sincronizar a persistencia de pagamento e nao ocasionar 2
            // pendente para o mesmo plano antes do commit da transação
            entityManager.flush();


            // se a matricula nao estiver cancelada mas com cobrança pendente ele gera a proxima cobrança
            if (!cobranca.getMatriculaPlano().getMatricula().getStatus().equals(StatusMatricula.CANCELADA)) {
                proximaCobrancaMensal = salvarProximaCobrancaMensal(cobranca);
            }


            ComprovantePagamento comprovantePagamento = comprovantePagamentoRepository.save(new ComprovantePagamento(
                    pagamento,
                    proximaCobrancaMensal,
                    pagamento.getDataPagamento(), pagamento.getValor()));

            applicationEventPublisher.publishEvent(
                    new PagamentoEvent(pagamento.getId(),
                            pagamento.getCobranca().getTipoCobranca(),
                            pagamento.getValor(),
                            pagamento.getMetodoPagamento(),
                            pagamento.getStatus())

            );

            return new ComprovantePagamentoResponse(
                    new PagamentoResponse(pagamento.getMetodoPagamento(), pagamento.getStatus()),
                    proximaCobrancaMensal,
                    comprovantePagamento.getDataHoraPagamento(),
                    comprovantePagamento.getValorPagamento());

        } else {
            // se nao for dinheiro/aprovada, salva o pagamento como recusado
            var pagamentoRecusado = pagamentoRepository.save(new Pagamento(
                    cobranca,
                    pagamentoRequest.metodoPagamento(),
                    StatusPagamento.RECUSADO,
                    cobranca.getValorAPagar(),
                    dataAtual));

            applicationEventPublisher.publishEvent(
                    new PagamentoEvent(
                            pagamentoRecusado.getId(),
                            pagamentoRecusado.getCobranca().getTipoCobranca(),
                            pagamentoRecusado.getValor(),
                            pagamentoRecusado.getMetodoPagamento(),
                            pagamentoRecusado.getStatus())

            );

            throw new PaymentRefusedException("Pagamento de cobrança de plano recusado!!");

        }
    }

    public List<PagamentoHistoricoResponse> buscarHistoricoPagamentos(UUID idAluno) {

        List<PagamentoHistoricoResponse> pagamentosLimpos = new ArrayList<>();

        pagamentoRepository.findAllPagamentoByAlunoId(idAluno)
                .forEach(p -> {
                    if (p.getCobrancaMatricula() != null) {
                        pagamentosLimpos.add(new PagamentoHistoricoResponse(
                                p.getCobrancaMatricula().getTipoCobranca(),
                                p.getMetodoPagamento(),
                                p.getStatus(),
                                p.getValor(),
                                p.getDataPagamento()));

                    } else if (p.getCobranca() != null) {
                        pagamentosLimpos.add(new PagamentoHistoricoResponse(
                                p.getCobranca().getTipoCobranca(),
                                p.getMetodoPagamento(),
                                p.getStatus(),
                                p.getValor(),
                                p.getDataPagamento()));
                    }
                });

        return pagamentosLimpos;

    }

    @Transactional(rollbackFor = Exception.class, noRollbackFor = PaymentRefusedException.class)
    public ComprovantePagamentoResponse payCobrancaMatricula(UUID idCobranca, PagamentoRequest pagamentoRequest) {
        LocalDateTime dataAtual = LocalDateTime.now(clock);

        // transactional.rollback()
        var cobrancaMatricula = cobrancaMatriculaRepository.findById(idCobranca) // 404 -> pedido certo porem sem recurso
                .orElseThrow(() -> new ResourceNotFoundException("Cobranca não encontrada na base de dados"));

        if (cobrancaMatricula.getStatusCobranca() == StatusCobranca.PAGA) {
            throw new CobrancaAlreadyPaidException("The cobrancaMatricula has been paid!!");
        } else if (cobrancaMatricula.getStatusCobranca() == StatusCobranca.CANCELADA) {
            // [refactor] antes: IllegalStateException
            throw new CobrancaCanceladaException("The cobrancaMatricula has been cancelada!!");
        }


        if (pagamentoRequest.metodoPagamento() == MetodoPagamento.DINHEIRO || pagamentoRequest.aprovado()) {

            Usuario usuario = null;
            if (pagamentoRequest.metodoPagamento() == MetodoPagamento.DINHEIRO) {
                usuario = getUser();

            }

            Pagamento pagamentoMatricula = salvarPagamentoMatriculaAprovado(cobrancaMatricula, pagamentoRequest, usuario);


            var comprovantePagamento = comprovantePagamentoRepository.save(new ComprovantePagamento(pagamentoMatricula,
                    null,
                    pagamentoMatricula.getDataPagamento(), pagamentoMatricula.getValor()));

            applicationEventPublisher.publishEvent(
                    new PagamentoEvent(
                            pagamentoMatricula.getId(),
                            pagamentoMatricula.getCobrancaMatricula().getTipoCobranca(),
                            pagamentoMatricula.getValor(),
                            pagamentoMatricula.getMetodoPagamento(),
                            pagamentoMatricula.getStatus())

            );

            return new ComprovantePagamentoResponse(
                    new PagamentoResponse(pagamentoMatricula.getMetodoPagamento(), pagamentoMatricula.getStatus()),
                    null,
                    comprovantePagamento.getDataHoraPagamento(),
                    comprovantePagamento.getValorPagamento()
            );


        } else {

            var pagamentoMatriculaRecusado = pagamentoRepository.save(new Pagamento(
                    cobrancaMatricula,
                    pagamentoRequest.metodoPagamento(),
                    StatusPagamento.RECUSADO,
                    cobrancaMatricula.getValorAPagar(),
                    dataAtual));


            applicationEventPublisher.publishEvent(
                    new PagamentoEvent(
                            pagamentoMatriculaRecusado.getId(),
                            pagamentoMatriculaRecusado.getCobrancaMatricula().getTipoCobranca(),
                            pagamentoMatriculaRecusado.getValor(),
                            pagamentoMatriculaRecusado.getMetodoPagamento(),
                            pagamentoMatriculaRecusado.getStatus())

            );

            throw new PaymentRefusedException("Pagamento de taxa de matricula recusado!!");
        }


        // transactional.commit()

    }


    // Métodos privados abaixos são para pagamento aprovado e proxima cobrança
    private Pagamento salvarPagamentoPlanoAprovado(Cobranca cobranca,
                                                   PagamentoRequest
                                                           pagamentoRequest, Usuario user) {
        LocalDateTime dataAtual = LocalDateTime.now(clock);

        cobranca.setStatusCobranca(StatusCobranca.PAGA);

        return pagamentoRepository.save(new Pagamento(
                cobranca,
                user,
                pagamentoRequest.metodoPagamento(),
                StatusPagamento.APROVADO,
                cobranca.getValorAPagar(),
                dataAtual));


    }

    private Pagamento salvarPagamentoMatriculaAprovado(CobrancaMatricula cobrancaMatricula,
                                                       PagamentoRequest pagamentoRequest,
                                                       Usuario usuario) {
        LocalDateTime dataAtual = LocalDateTime.now(clock);

        cobrancaMatricula.setStatusCobranca(StatusCobranca.PAGA);

        return pagamentoRepository.save(new Pagamento(
                cobrancaMatricula,
                usuario,
                pagamentoRequest.metodoPagamento(),
                StatusPagamento.APROVADO,
                cobrancaMatricula.getValorAPagar(),
                dataAtual));
    }

    private LocalDate salvarProximaCobrancaMensal(Cobranca cobranca) {

        LocalDate proxCobranca =
                CalculadoraVencimentoCobranca.calcularVencimento(
                        cobranca.getMatriculaPlano().getDataInicio(),
                        cobranca.getMatriculaPlano().getPlano().getDuracaoMeses(),
                        LocalDate.now(clock),
                        cobranca.getDataDeVencimento());

        cobrancaRepository.save(new Cobranca(
                cobranca.getMatriculaPlano(),
                proxCobranca,
                cobranca.getMatriculaPlano().getPlano().getValorPlano(),
                TipoCobranca.MENSALIDADE,
                StatusCobranca.PENDENTE)); // salva uma nova cobranca com a proxima data

        return proxCobranca;
    }


    private Usuario getUser() {

        User user;

        if (Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication())
                .getPrincipal() instanceof User) {
            user = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

            return usuarioRepository.findByIdentificadorLogin(user.getUsername())
                    .orElseThrow(() -> new UsernameNotFoundException("Identificador de usuario não encontrado"));
        } else {
            throw new UserNotAuthenticated("Pagamento por dinheiro aprovado exige usuário autenticado!");
        }


    }
}
