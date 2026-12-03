package org.pires.springstudy.service.scheduled;


import lombok.extern.slf4j.Slf4j;
import org.pires.springstudy.infrastructure.entity.Aviso;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.repository.AvisoRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.service.MatriculaService;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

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

    @Scheduled(cron = "0 1 7 * * MON-SUN", zone = "America/Sao_Paulo")
    @Transactional(rollbackFor = Exception.class)
    public void rotinaDiariaParaVerificacaoDeCancelamentoDeMatriculas() {
        try {
            MDC.put("sistema", UUID.randomUUID().toString());
            LocalDate hoje = LocalDate.from(getDataAtual());

            // eu preferi fazer 2 querys parecidas no repository e utilizar a aritmetica nativa do hibernate
            // pq fica menos confuso assim, na minha visão.

            var cobrancasComContratoBloqueadoA20Dias
                    = cobrancaRepository.findCobrancaComContratoBloqueadoSemEstaremEmAviso(hoje);

            var cobrancasParaCancelarVencidasA50Dias
                    = cobrancaRepository.findCobrancaComMatriculaAtivaParaSeremCanceladas(hoje);

            for (Cobranca cobranca : cobrancasComContratoBloqueadoA20Dias) {

                avisoRepository.save(Aviso.builder()
                        .cobranca(cobranca)
                        .cpfAluno(cobranca.getMatriculaPlano().getMatricula().getAluno().getCpf())
                        .diaDoAviso(getDataAtual())
                        .build());

            }


            for (Cobranca cobranca : cobrancasParaCancelarVencidasA50Dias) {

                try {
                    matriculaService.cancelarMatriculaInadimplencia(cobranca.getMatriculaPlano().getMatricula().getId());
                    log.info("Houve o cancelamento da matricula com ID: {}", cobranca.getMatriculaPlano().getMatricula().getId());
                } catch (Exception e) {
                    log.error("Erro em 3 parametros: {} <->  {}",
                            e.getMessage(),
                            cobranca.getMatriculaPlano().getMatricula().getId(),
                            e);
                }

            }
        } finally {
            MDC.clear();
        }


    }

    private LocalDateTime getDataAtual() {
        return LocalDateTime.now(clock);
    }
}
