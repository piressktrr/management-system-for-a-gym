package org.pires.springstudy.service;

import org.pires.springstudy.dtos.resumo.ResumoResponse;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.repository.AlunoRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.springframework.stereotype.Service;

@Service
public class ResumoService {
    private final AlunoRepository alunoRepository;

    private final ContratoService contratoService;

    private final CobrancaRepository cobrancaRepository;

    public ResumoService(AlunoRepository alunoRepository, ContratoService contratoService, CobrancaRepository cobrancaRepository) {
        this.alunoRepository = alunoRepository;
        this.contratoService = contratoService;
        this.cobrancaRepository = cobrancaRepository;
    }


    public ResumoResponse consultarResumo() {
        var listaContratos = contratoService.searchContratosBloqueadoWithAvisoOrNot();
        var cobrancasPendentes = cobrancaRepository.findAllByStatusCobranca(StatusCobranca.PENDENTE);
        var alunos = alunoRepository.findAll();

        return new ResumoResponse(listaContratos.size(),
                cobrancasPendentes.size(),
                alunos.size());

    }
}
