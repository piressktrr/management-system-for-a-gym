package org.pires.springstudy.service;

import org.pires.springstudy.dtos.request.PagamentoRequest;
import org.pires.springstudy.dtos.response.PagamentoResponse;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.Pagamento;
import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;
import org.pires.springstudy.infrastructure.exceptions.CobrancaHasBeenPaid;
import org.pires.springstudy.infrastructure.exceptions.ResourceNotFoundException;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.PagamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Service
public class PagamentoService {
    private final CobrancaRepository cobrancaRepository;
    private final PagamentoRepository pagamentoRepository;

    public PagamentoService(CobrancaRepository cobrancaRepository, PagamentoRepository pagamentoRepository) {
        this.cobrancaRepository = cobrancaRepository;
        this.pagamentoRepository = pagamentoRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public PagamentoResponse payCobranca(PagamentoRequest pagamentoRequest) {

        var cobranca = cobrancaRepository.findById(pagamentoRequest.id())
                .orElseThrow(() -> new ResourceNotFoundException("Cobranca não existe na base de dados!"));


        if (cobranca.getStatusCobranca() == StatusCobranca.PAGA ) {
            throw new CobrancaHasBeenPaid("The cobranca has been paid!!");
        } else if (cobranca.getStatusCobranca() == StatusCobranca.CANCELADA) {
            throw new IllegalStateException("The cobranca has been cancelada!!");
        }

        // tambem nao pensei em como fazer o pagamento ser aprovado ou nao, no caso pra testes

        // faço a menor ideia de qual erro que seja aqui


        var pagamento = pagamentoRepository.save(
                new Pagamento(cobranca, pagamentoRequest.metodoPagamento(), StatusPagamento.APROVADO,
                cobranca.getValorAPagar(), LocalDateTime.now(ZoneId.of("America/Sao_Paulo"))));

        cobranca.setStatusCobranca(StatusCobranca.PAGA);
        cobrancaRepository.save(cobranca);

        return new PagamentoResponse(pagamento.getMetodoPagamento(), pagamento.getStatus(), pagamento.getValor());
    }

}
