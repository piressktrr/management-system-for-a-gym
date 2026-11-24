package org.pires.springstudy.service;

import org.pires.springstudy.dtos.ComprovantePagamentoResponse;
import org.pires.springstudy.dtos.request.PagamentoRequest;
import org.pires.springstudy.dtos.response.PagamentoResponse;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.CobrancaMatricula;
import org.pires.springstudy.infrastructure.entity.ComprovantePagamento;
import org.pires.springstudy.infrastructure.entity.Pagamento;
import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;
import org.pires.springstudy.infrastructure.exceptions.CobrancaHasBeenPaid;
import org.pires.springstudy.infrastructure.exceptions.ResourceNotFoundException;
import org.pires.springstudy.infrastructure.repository.CobrancaMatriculaRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.PagamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Service
public class PagamentoService {

    // injeto a depedencia do clock para epgar a config do timeconfig
    private final Clock clock;
    private final CobrancaRepository cobrancaRepository;
    private final PagamentoRepository pagamentoRepository;
    private final CobrancaMatriculaRepository cobrancaMatriculaRepository;

    public PagamentoService(Clock clock,
                            CobrancaRepository cobrancaRepository,
                            PagamentoRepository pagamentoRepository,
                            CobrancaMatriculaRepository cobrancaMatriculaRepository) {
        this.clock = clock;
        this.cobrancaRepository = cobrancaRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.cobrancaMatriculaRepository = cobrancaMatriculaRepository;
    }

    // chamo um metodo retornando um localdatetime do clock que ta injetado a dependencia do timeconfig
    public LocalDateTime getDataAtual() {
        return LocalDateTime.now(clock);
    }



    // Ambos métodos abaixo são transactional para darem rollback caso der algum erro e não persistir nada

    @Transactional(rollbackFor = Exception.class)
    public ComprovantePagamentoResponse payCobranca(UUID idCobranca, PagamentoRequest pagamentoRequest) {

        // checa a cobranca inteira, se ela ja esta paga ou cancelada, ou se nao existe
        var cobranca = cobrancaRepository.findById(idCobranca)
                .orElseThrow(() -> new ResourceNotFoundException("Cobranca não existe na base de dados!"));


        if (cobranca.getStatusCobranca() == StatusCobranca.PAGA) {
            throw new CobrancaHasBeenPaid("The cobranca has been paid!!");
        } else if (cobranca.getStatusCobranca() == StatusCobranca.CANCELADA) {
            throw new IllegalStateException("The cobranca has been cancelada!!");
        }

        // se for dinheiro ou aprovada, salva a proxima cobranca e o pagamento aprovado
        if (pagamentoRequest.metodoPagamento() == MetodoPagamento.DINHEIRO || pagamentoRequest.aprovado()) {

            var pagamento = salvarPagamentoPlanoAprovado(cobranca, pagamentoRequest);

            var c = salvarProximaCobrancaMensal(cobranca);


            return new ComprovantePagamentoResponse(
                    new PagamentoResponse(pagamento.getMetodoPagamento(), pagamento.getStatus()),
                    c,
                    pagamento.getDataPagamento(),
                    pagamento.getValor());

        } else {
            // se nao for dinheiro/aprovada, salva o pagamento como recusado
            var pagamento = pagamentoRepository.save(new Pagamento(
                    cobranca,
                    pagamentoRequest.metodoPagamento(),
                    StatusPagamento.RECUSADO,
                    cobranca.getValorAPagar(),
                    getDataAtual()));


            return new ComprovantePagamentoResponse(
                    new PagamentoResponse(pagamento.getMetodoPagamento(), pagamento.getStatus()));

        }


    }


    @Transactional(rollbackFor = Exception.class)
    public ComprovantePagamentoResponse payCobrancaMatricula(UUID idCobranca, PagamentoRequest pagamentoRequest) {
        // transactional.rollback()
        var cobrancaMatricula = cobrancaMatriculaRepository.findById(idCobranca)
                .orElseThrow(() -> new IllegalArgumentException("Cobranca não encontrada na base de dados"));

        if (cobrancaMatricula.getStatusCobranca() == StatusCobranca.PAGA) {
            throw new CobrancaHasBeenPaid("The cobrancaMatricula has been paid!!");
        } else if (cobrancaMatricula.getStatusCobranca() == StatusCobranca.CANCELADA) {
            throw new IllegalStateException("The cobrancaMatricula has been cancelada!!");
        }

        Pagamento pagamento = salvarPagamentoMatriculaAprovado(cobrancaMatricula, pagamentoRequest);

        return new ComprovantePagamentoResponse(
                new PagamentoResponse(pagamento.getMetodoPagamento(), pagamento.getStatus()),
                null,
                pagamento.getDataPagamento(),
                pagamento.getValor()
        );

        // transactional.commit()

    }

    // Métodos privados abaixos são para pagamento aprovado e proxima cobrança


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
                cobranca.getMatriculaPlano().getMatricula(),
                cobranca.getMatriculaPlano(),
                proxCobranca,
                cobranca.getMatriculaPlano().getPlano().getValorPlano(),
                TipoCobranca.MENSALIDADE,
                StatusCobranca.PENDENTE)); // salva uma nova cobranca com a proxima data

        return proxCobranca;
    }

}
