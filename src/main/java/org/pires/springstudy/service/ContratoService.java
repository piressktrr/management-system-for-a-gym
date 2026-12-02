package org.pires.springstudy.service;


import org.pires.springstudy.dtos.contrato.ContratoRequest;
import org.pires.springstudy.dtos.contrato.ContratoResponse;
import org.pires.springstudy.dtos.contrato.ContratoResponseSearch;
import org.pires.springstudy.dtos.matricula.MatriculaContratoResponse;
import org.pires.springstudy.infrastructure.entity.Contrato;
import org.pires.springstudy.infrastructure.entity.Matricula;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.ContratoRepository;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ContratoService {

    private final ContratoRepository contratoRepository;

    private final Clock clock;

    private final static String descricaoContratual = "O presente Termo de Matrícula regula a prestação de serviços de " +
            "atividades físicas pela ACADEMIA GENÉRICA, doravante denominada ACADEMIA, e o ALUNO, " +
            "devidamente qualificado no " +
            "ato da matrícula, nos termos da legislação aplicável, especialmente o Código de Defesa do Consumidor " +
            "(Lei nº 8.078/90), a Lei Geral de Proteção de Dados (Lei nº 13.709/2018) e demais normas pertinentes.";

    public ContratoService(ContratoRepository contratoRepository, Clock clock) {
        this.contratoRepository = contratoRepository;
        this.clock = clock;
    }

    public Contrato saveContrato(ContratoRequest contrato, Matricula matricula, LocalDateTime clock) {
        return contratoRepository.save(
                new Contrato(
                        matricula,
                        descricaoContratual,
                        clock,
                        contrato.assinatura()
                ));
    }

    public List<ContratoResponseSearch> searchContratosBloqueadoWithAvisoOrNot() {
        List<ContratoResponseSearch> response = new ArrayList<>();

        List<Contrato> contratosBloqueadosComAviso = contratoRepository.findContratosBloqueadosComAviso
                (getDataAtual().toLocalDate());
        List<Contrato> contratosBloqueadosSemAviso = contratoRepository.findContratosBloqueadosSemAviso
                (getDataAtual().toLocalDate());

        contratosBloqueadosSemAviso.forEach(contratoBloqueadoSemAviso -> {
            response.add(new ContratoResponseSearch(
                    new MatriculaContratoResponse(
                            contratoBloqueadoSemAviso.getMatricula().getId(),
                            contratoBloqueadoSemAviso.getMatricula().getStatus()
                    ),
                    contratoBloqueadoSemAviso.getDataAssinatura(),
                    contratoBloqueadoSemAviso.getAssinatura(),
                    contratoBloqueadoSemAviso.getMatricula().getAluno().getNome(),
                    contratoBloqueadoSemAviso.getMatricula().getAluno().getSobrenome(),
                    false
            ));
        });

        contratosBloqueadosComAviso.forEach(contratoBloqueadoComAviso -> {
            response.add(new ContratoResponseSearch(
                    new MatriculaContratoResponse(
                            contratoBloqueadoComAviso.getMatricula().getId(),
                            contratoBloqueadoComAviso.getMatricula().getStatus()
                    ),
                    contratoBloqueadoComAviso.getDataAssinatura(),
                    contratoBloqueadoComAviso.getAssinatura(),
                    contratoBloqueadoComAviso.getMatricula().getAluno().getNome(),
                    contratoBloqueadoComAviso.getMatricula().getAluno().getSobrenome(),
                    true
            ));
        });

        return response;
    }


    private LocalDateTime getDataAtual() {
        return LocalDateTime.now(clock);
    }

}
