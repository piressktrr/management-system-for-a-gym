package org.pires.springstudy.matricula.service;

import org.pires.springstudy.matricula.entity.CobrancaMatricula;
import org.pires.springstudy.matricula.entity.Matricula;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;
import org.pires.springstudy.matricula.repository.CobrancaMatriculaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class CobrancaMatriculaService {

    private final CobrancaMatriculaRepository cobrancaMatriculaRepository;
    private final Clock clock;


    public CobrancaMatriculaService(CobrancaMatriculaRepository cobrancaMatriculaRepository, Clock clock) {
        this.cobrancaMatriculaRepository = cobrancaMatriculaRepository;
        this.clock = clock;
    }

    public CobrancaMatricula saveCobrancaMatricula(Matricula matricula, BigDecimal valor, LocalDateTime clock) {
        return cobrancaMatriculaRepository.save(
                new CobrancaMatricula(matricula, clock.toLocalDate(),
                        valor,
                        TipoCobranca.TAXA,
                        StatusCobranca.PENDENTE));
    }

}
