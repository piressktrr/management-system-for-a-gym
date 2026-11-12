package org.pires.springstudy.service;

import org.pires.springstudy.dtos.request.alunoRegister.MatriculaRequest;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.CobrancaMatricula;
import org.pires.springstudy.infrastructure.entity.Matricula;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;
import org.pires.springstudy.infrastructure.repository.CobrancaMatriculaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class CobrancaMatriculaService {

    private final CobrancaMatriculaRepository cobrancaMatriculaRepository;

    public CobrancaMatriculaService(CobrancaMatriculaRepository cobrancaMatriculaRepository) {
        this.cobrancaMatriculaRepository = cobrancaMatriculaRepository;
    }

    public CobrancaMatricula saveCobrancaMatricula(Matricula matricula, BigDecimal valor) {
        return cobrancaMatriculaRepository.save(
                new CobrancaMatricula(matricula, LocalDate.now(),
                        valor,
                        TipoCobranca.TAXA,
                        StatusCobranca.PENDENTE));
    }

}
