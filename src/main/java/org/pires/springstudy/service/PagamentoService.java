package org.pires.springstudy.service;

import org.pires.springstudy.dtos.request.PagamentoRequest;
import org.pires.springstudy.dtos.response.PagamentoResponse;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.Pagamento;
import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;
import org.pires.springstudy.infrastructure.exceptions.CobrancaHasBeenPaid;
import org.pires.springstudy.infrastructure.exceptions.ResourceNotFoundException;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.PagamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class PagamentoService {
    private final CobrancaRepository cobrancaRepository;
    private final PagamentoRepository pagamentoRepository;
    private final CobrancaService cobrancaService;

    public PagamentoService(CobrancaRepository cobrancaRepository, PagamentoRepository pagamentoRepository, CobrancaService cobrancaService) {
        this.cobrancaRepository = cobrancaRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.cobrancaService = cobrancaService;
    }

    @Transactional(rollbackFor = Exception.class)
    public PagamentoResponse payCobranca(PagamentoRequest pagamentoRequest) {
        // checa a cobranca inteira, se ela ja esta paga ou cancelada, ou se nao existe
        var cobranca = cobrancaRepository.findById(pagamentoRequest.idCobranca())
                .orElseThrow(() -> new ResourceNotFoundException("Cobranca não existe na base de dados!"));


        if (cobranca.getStatusCobranca() == StatusCobranca.PAGA) {
            throw new CobrancaHasBeenPaid("The cobranca has been paid!!");
        } else if (cobranca.getStatusCobranca() == StatusCobranca.CANCELADA) {
            throw new IllegalStateException("The cobranca has been cancelada!!");
        }

        // se for dinheiro ou aprovada, salva a proxima cobranca e o pagamento aprovado
        if (pagamentoRequest.metodoPagamento() == MetodoPagamento.DINHEIRO || pagamentoRequest.aprovado()) {

            var pagamento = salvarPagamentoAprovado(cobranca, pagamentoRequest);

            salvarProximaCobrancaMensal(cobranca);

            return new PagamentoResponse(pagamento.getMetodoPagamento(), pagamento.getStatus(), pagamento.getValor());


        } else  {
            // se nao for dinheiro/aprovada, salva o pagamento como recusado
            var pagamento = pagamentoRepository.save(new Pagamento(
                    cobranca,
                    pagamentoRequest.metodoPagamento(),
                    StatusPagamento.RECUSADO,
                    cobranca.getValorAPagar(),
                    LocalDateTime.now(ZoneId.of("America/Sao_Paulo"))));

            return new PagamentoResponse(pagamento.getMetodoPagamento(), pagamento.getStatus(), pagamento.getValor());

        }


    }

    private Pagamento salvarPagamentoAprovado(Cobranca cobranca, PagamentoRequest pagamentoRequest) {
        cobranca.setStatusCobranca(StatusCobranca.PAGA);
        cobrancaRepository.save(cobranca);

        return pagamentoRepository.save(new Pagamento(
                cobranca,
                pagamentoRequest.metodoPagamento(),
                StatusPagamento.APROVADO,
                cobranca.getValorAPagar(),
                LocalDateTime.now(ZoneId.of("America/Sao_Paulo"))));
    }


    private void salvarProximaCobrancaMensal(Cobranca cobranca) {
        LocalDate proxCobranca =
                CalculadoraVencimento.calcularVencimento(
                        cobranca.getMatriculaPlano().getDataInicio(),
                        cobranca.getMatriculaPlano().getPlano().getDuracaoMeses(),
                        LocalDate.now(ZoneId.of("America/Sao_Paulo")),
                        cobranca.getDataDeVencimento());

        cobrancaRepository.save(new Cobranca(
                cobranca.getMatriculaPlano().getMatricula(),
                cobranca.getMatriculaPlano(),
                proxCobranca,
                cobranca.getMatriculaPlano().getPlano().getValorPlano(),
                TipoCobranca.MENSALIDADE,
                StatusCobranca.PENDENTE)); // salva uma nova cobranca com a proxima data
    }

}
