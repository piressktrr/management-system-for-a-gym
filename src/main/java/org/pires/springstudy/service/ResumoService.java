package org.pires.springstudy.service;

import org.pires.springstudy.dtos.contrato.ContratoResponseSearch;
import org.pires.springstudy.dtos.resumo.ResumoResponse;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.repository.AlunoRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.ContratoRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class ResumoService {
    private final AlunoRepository alunoRepository;

    private final ContratoService contratoService;

    private final CobrancaRepository cobrancaRepository;

    private final ContratoRepository contratoRepository;

    private final Clock clock;

    public ResumoService(AlunoRepository alunoRepository, ContratoService contratoService, CobrancaRepository cobrancaRepository, ContratoRepository contratoRepository, Clock clock) {
        this.alunoRepository = alunoRepository;
        this.contratoService = contratoService;
        this.cobrancaRepository = cobrancaRepository;
        this.contratoRepository = contratoRepository;
        this.clock = clock;
    }

    public ResumoResponse consultarResumo() {
        var bloqueados = contratoService.searchContratosBloqueadoWithAvisoOrNot();
        var ativos = contratoRepository.findAlunosComContratoAtivo(LocalDate.now(clock).minusDays(20));
        var cobrancasPendentes = cobrancaRepository.countAllByStatusCobranca(StatusCobranca.PENDENTE);
        var alunos = alunoRepository.count();

        return new ResumoResponse(
                alunos,
                ativos.size(),
                bloqueados.size(),
                cobrancasPendentes
        );

    }
}
