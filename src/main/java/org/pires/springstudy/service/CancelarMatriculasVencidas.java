package org.pires.springstudy.service;


import lombok.extern.slf4j.Slf4j;
import org.pires.springstudy.dtos.matricula.CancelamentoMatriculaRequest;
import org.pires.springstudy.infrastructure.entity.Aviso;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.repository.AvisoRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

// RF18. Rotina diária: cancelar as matrículas com mais de 50 dias de vencimento e registrar os avisos dos contratos que bloquearam.
@Component
@Slf4j
public class CancelarMatriculasVencidas {
    private final CobrancaRepository cobrancaRepository;
    private final Clock clock;
    private final AvisoRepository avisoRepository;
    private final MatriculaService matriculaService;

    public CancelarMatriculasVencidas(CobrancaRepository cobrancaRepository, Clock clock,
                                      AvisoRepository avisoRepository, MatriculaService matriculaService) {
        this.cobrancaRepository = cobrancaRepository;
        this.clock = clock;
        this.avisoRepository = avisoRepository;
        this.matriculaService = matriculaService;
    }

    @Scheduled(cron = "0 1 7 * * MON-SUN")
    @Transactional(rollbackFor = Exception.class)
    public void tempoAtual(){
        LocalDate limiteAviso = LocalDate.from(getDataAtual().minusDays(20));
        LocalDate limiteCancelamentoMatricula = LocalDate.from(getDataAtual().minusDays(50));

        var cobrancasComContratoBloqueado
                = cobrancaRepository.findCobrancaComContratoBloqueado(limiteAviso);

        var cobrancasParaCancelarVencidasA50Dias
                = cobrancaRepository.findCobrancaComContratoBloqueado(limiteCancelamentoMatricula);

        for (int i = 0; i < cobrancasComContratoBloqueado.toArray().length; i++) {

            if (avisoRepository.findAvisoByCobranca(cobrancasComContratoBloqueado.get(i)).isEmpty()) {
                avisoRepository.save(Aviso.builder()
                        .cobranca(cobrancasComContratoBloqueado.get(i))
                        .cpfAluno(cobrancasComContratoBloqueado.get(i).getMatriculaPlano().getMatricula().getAluno().getCpf())
                        .diaDoAviso(getDataAtual())
                        .build());
            }

        }

        for (Cobranca cobranca : cobrancasParaCancelarVencidasA50Dias) {

            matriculaService.cancelarMatriculaPedido(cobranca.getMatriculaPlano().getMatricula().getId(),
                    new CancelamentoMatriculaRequest("A cobrança do aluno está vencida a 50 dias!!"));
            log.info("Houve o cancelamento da cobrança com ID: {}", cobranca.getId());
        }


    }

    private LocalDateTime getDataAtual(){
        return LocalDateTime.now(clock);
    }
}
