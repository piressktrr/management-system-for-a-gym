package org.pires.springstudy.service;


import lombok.extern.slf4j.Slf4j;
import org.pires.springstudy.infrastructure.entity.Aluno;
import org.pires.springstudy.infrastructure.entity.Aviso;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.exceptions.CobrancaAlreadyRegisteredException;
import org.pires.springstudy.infrastructure.repository.AvisoRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.ContratoRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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

    public CancelarMatriculasVencidas(CobrancaRepository cobrancaRepository, Clock clock, AvisoRepository avisoRepository) {
        this.cobrancaRepository = cobrancaRepository;
        this.clock = clock;
        this.avisoRepository = avisoRepository;
    }

    @Scheduled(cron = "* * 7 1 * MON-FRI")
    public void tempoAtual(){
        LocalDate limite = LocalDate.from(getDataAtual().minusDays(20));


        var cobrancasComContratoBloqueado = cobrancaRepository.findCobrancaComContratoBloqueado(limite);

        var alunosComContratoBloqueado = cobrancaRepository.findAlunosComContratoBloqueado(limite);

        for (int i = 0; i < cobrancasComContratoBloqueado.toArray().length; i++) {

            if (avisoRepository.findAvisoByCobranca(cobrancasComContratoBloqueado.get(i)).isPresent()) {
                throw new CobrancaAlreadyRegisteredException("Ja existe um aviso para esse bloqueio!!");
            }

            if (cobrancasComContratoBloqueado.get(i).getMatriculaPlano().getMatricula().getAluno().getId().equals(alunosComContratoBloqueado.get(i).getId())) {
                avisoRepository.save(Aviso.builder()
                        .cobranca(cobrancasComContratoBloqueado.get(i))
                        .cpfAluno(alunosComContratoBloqueado.get(i).getCpf())
                        .diaDoAviso(getDataAtual())
                        .build());
            }
        }



    }

    private LocalDateTime getDataAtual(){
        return LocalDateTime.now(clock);
    }
}
