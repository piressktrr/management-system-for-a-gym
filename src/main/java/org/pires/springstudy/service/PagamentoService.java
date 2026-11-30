package org.pires.springstudy.service;


import org.pires.springstudy.infrastructure.entity.enums.*;
import org.pires.springstudy.infrastructure.exceptions.CobrancaAlreadyPaidException;
import org.pires.springstudy.infrastructure.exceptions.CobrancaCanceladaException;
import org.pires.springstudy.infrastructure.exceptions.InvalidPaymentException;
import org.pires.springstudy.infrastructure.exceptions.PaymentRefusedException;
import org.pires.springstudy.infrastructure.exceptions.ResourceNotFoundException;
import org.pires.springstudy.dtos.pagamento.ComprovantePagamentoResponse;
import org.pires.springstudy.dtos.pagamento.PagamentoHistoricoResponse;
import org.pires.springstudy.dtos.pagamento.PagamentoRequest;
import org.pires.springstudy.dtos.pagamento.PagamentoResponse;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.CobrancaMatricula;
import org.pires.springstudy.infrastructure.entity.ComprovantePagamento;
import org.pires.springstudy.infrastructure.entity.Pagamento;
import org.pires.springstudy.infrastructure.repository.CobrancaMatriculaRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.ComprovantePagamentoRepository;
import org.pires.springstudy.infrastructure.repository.PagamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Service
public class PagamentoService {

    // injeto a depedencia do clock para epgar a config do timeconfig
    private final Clock clock;
    private final CobrancaRepository cobrancaRepository;
    private final PagamentoRepository pagamentoRepository;
    private final CobrancaMatriculaRepository cobrancaMatriculaRepository;
    private final ComprovantePagamentoRepository comprovantePagamentoRepository;

    public PagamentoService(Clock clock,
                            CobrancaRepository cobrancaRepository,
                            PagamentoRepository pagamentoRepository,
                            CobrancaMatriculaRepository cobrancaMatriculaRepository,
                            ComprovantePagamentoRepository comprovantePagamentoRepository) {
        this.clock = clock;
        this.cobrancaRepository = cobrancaRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.cobrancaMatriculaRepository = cobrancaMatriculaRepository;
        this.comprovantePagamentoRepository = comprovantePagamentoRepository;
    }




    // Ambos métodos abaixo são transactional para darem rollback caso der algum erro e não persistir nada

    @Transactional(rollbackFor = Exception.class, noRollbackFor = PaymentRefusedException.class)
    public ComprovantePagamentoResponse payCobranca(UUID idCobranca, PagamentoRequest pagamentoRequest) {

        // checa a cobranca inteira, se ela ja esta paga ou cancelada, ou se nao existe
        var cobranca = cobrancaRepository.findById(idCobranca)
                .orElseThrow(() -> new ResourceNotFoundException("Cobranca não existe na base de dados!"));



        if (cobranca.getStatusCobranca() == StatusCobranca.PAGA) {
            throw new CobrancaAlreadyPaidException("The cobranca has been paid!!");
        } else if (cobranca.getStatusCobranca() == StatusCobranca.CANCELADA) {
            // [refactor] antes: IllegalStateException
            throw new CobrancaCanceladaException("The cobranca has been cancelada!!");
        }

        if (cobranca.getMatriculaPlano().getDataFim() != null) {
            // [refactor] antes: IllegalCredentialsException
            throw new InvalidPaymentException("A data fim da assinatura do plano é diferente de nula, " +
                    "   logo ele está invalido!");
        }

        // se for dinheiro ou aprovada, salva a proxima cobranca e o pagamento aprovado
        if (pagamentoRequest.metodoPagamento() == MetodoPagamento.DINHEIRO || pagamentoRequest.aprovado()) {
            LocalDate proximaCobrancaMensal;
            Pagamento pagamento = salvarPagamentoPlanoAprovado(cobranca, pagamentoRequest);


            // se a matricula nao estiver cancelada mas com cobrança pendente ele gera a proxima cobrança
            if (!cobranca.getMatriculaPlano().getMatricula().getStatus().equals(StatusMatricula.CANCELADA)) {
                proximaCobrancaMensal = salvarProximaCobrancaMensal(cobranca);

                var comprovantePagamento = comprovantePagamentoRepository.save(new ComprovantePagamento(pagamento,
                        proximaCobrancaMensal,
                        pagamento.getDataPagamento(), pagamento.getValor()));


                return new ComprovantePagamentoResponse(
                        new PagamentoResponse(pagamento.getMetodoPagamento(), pagamento.getStatus()),
                        proximaCobrancaMensal,
                        comprovantePagamento.getDataHoraPagamento(),
                        comprovantePagamento.getValorPagamento());
            } else {
                // se nao ele so aceita o pagamento
                var comprovantePagamento = comprovantePagamentoRepository.save(new ComprovantePagamento(pagamento,
                        null,
                        pagamento.getDataPagamento(), pagamento.getValor()));

                return new ComprovantePagamentoResponse(
                        new PagamentoResponse(pagamento.getMetodoPagamento(), pagamento.getStatus()),
                        null,
                        comprovantePagamento.getDataHoraPagamento(),
                        comprovantePagamento.getValorPagamento());
            }
        } else {
            // se nao for dinheiro/aprovada, salva o pagamento como recusado
            pagamentoRepository.save(new Pagamento(
                    cobranca,
                    pagamentoRequest.metodoPagamento(),
                    StatusPagamento.RECUSADO,
                    cobranca.getValorAPagar(),
                    getDataAtual()));


            throw new PaymentRefusedException("Pagamento de cobrança de plano recusado!!");

        }
    }


    @Transactional(rollbackFor = Exception.class, noRollbackFor = PaymentRefusedException.class)
    public ComprovantePagamentoResponse payCobrancaMatricula(UUID idCobranca, PagamentoRequest pagamentoRequest) {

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

            Pagamento pagamento = salvarPagamentoMatriculaAprovado(cobrancaMatricula, pagamentoRequest);

            var comprovantePagamento = comprovantePagamentoRepository.save(new ComprovantePagamento(pagamento,
                    null,
                    pagamento.getDataPagamento(), pagamento.getValor()));


            return new ComprovantePagamentoResponse(
                    new PagamentoResponse(pagamento.getMetodoPagamento(), pagamento.getStatus()),
                    null,
                    comprovantePagamento.getDataHoraPagamento(),
                    comprovantePagamento.getValorPagamento()
            );


        } else {

            pagamentoRepository.save(new Pagamento(
                    cobrancaMatricula,
                    pagamentoRequest.metodoPagamento(),
                    StatusPagamento.RECUSADO,
                    cobrancaMatricula.getValorAPagar(),
                    getDataAtual()));


            throw new PaymentRefusedException("Pagamento de taxa de matricula recusado!!");
        }



        // transactional.commit()

    }

    // Métodos privados abaixos são para pagamento aprovado e proxima cobrança


    public List<PagamentoHistoricoResponse> buscarHistoricoPagamentos(UUID idAluno){


        return pagamentoRepository.findAllPagamentoByAlunoId(idAluno)
                .stream()
                .map(p -> new PagamentoHistoricoResponse(p.getMetodoPagamento(),
                        p.getStatus(),
                        p.getValor(),
                        p.getDataPagamento()))
                .toList();

    }


    private Pagamento salvarPagamentoPlanoAprovado(Cobranca cobranca, PagamentoRequest pagamentoRequest) {
        cobranca.setStatusCobranca(StatusCobranca.PAGA);

        return pagamentoRepository.save(new Pagamento(
                cobranca,
                pagamentoRequest.metodoPagamento(),
                StatusPagamento.APROVADO,
                cobranca.getValorAPagar(),
                getDataAtual()));
    }

    private Pagamento salvarPagamentoMatriculaAprovado(CobrancaMatricula cobrancaMatricula,
                                                       PagamentoRequest pagamentoRequest) {
        cobrancaMatricula.setStatusCobranca(StatusCobranca.PAGA);

        return pagamentoRepository.save(new Pagamento(
                cobrancaMatricula,
                pagamentoRequest.metodoPagamento(),
                StatusPagamento.APROVADO,
                cobrancaMatricula.getValorAPagar(),
                getDataAtual()));
    }

    private LocalDate salvarProximaCobrancaMensal(Cobranca cobranca) {
        LocalDate proxCobranca =
                CalculadoraVencimentoCobranca.calcularVencimento(
                        cobranca.getMatriculaPlano().getDataInicio(),
                        cobranca.getMatriculaPlano().getPlano().getDuracaoMeses(),
                        LocalDate.from(getDataAtual()),
                        cobranca.getDataDeVencimento());

        cobrancaRepository.save(new Cobranca(
                cobranca.getMatriculaPlano(),
                proxCobranca,
                cobranca.getMatriculaPlano().getPlano().getValorPlano(),
                TipoCobranca.MENSALIDADE,
                StatusCobranca.PENDENTE)); // salva uma nova cobranca com a proxima data

        return proxCobranca;
    }

    // chamo um metodo retornando um localdatetime do clock que ta injetado a dependencia do timeconfig
    private LocalDateTime getDataAtual() {
        return LocalDateTime.now(clock);
    }


}
