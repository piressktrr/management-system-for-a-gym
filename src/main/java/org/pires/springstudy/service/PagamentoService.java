package org.pires.springstudy.service;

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

    public Pagamento payCobranca(UUID idCobranca, MetodoPagamento metodoPagamento) {

        Cobranca cobranca = cobrancaRepository.findById(idCobranca)
                .orElseThrow(() -> new ResourceNotFoundException("Cobranca não existe na base de dados!"));


        if (cobranca.getStatusCobranca() == StatusCobranca.PAGA || cobranca.getStatusCobranca() == StatusCobranca.PENDENTE) {
            throw new CobrancaHasBeenPaid("The cobranca has been paid!!");
        }

        // tambem nao pensei em como fazer o pagamento ser aprovado ou nao, no caso pra testes

        // faço a menor ideia de qual erro que seja aqui


        pagamentoRepository.save(cobranca, metodoPagamento, StatusPagamento.APROVADO,
                cobranca.getMatriculaPlano().getPlano().getValorPlano(), LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));

        cobranca.setStatusCobranca(StatusCobranca.PAGA);
        cobrancaRepository.save(cobranca);
    }

}
