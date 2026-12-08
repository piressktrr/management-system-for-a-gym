package org.pires.springstudy.resume.service;

import org.pires.springstudy.resume.dto.ResumoResponse;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.matricula.service.ContratoService;
import org.pires.springstudy.student.repository.AlunoRepository;
import org.pires.springstudy.financy.repository.CobrancaRepository;
import org.pires.springstudy.matricula.repository.ContratoRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;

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
        var ativos = contratoRepository.findAlunosComContratoAtivo(LocalDate.now(clock));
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
