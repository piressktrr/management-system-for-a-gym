package org.pires.springstudy.service;

import org.pires.springstudy.dtos.request.alunoRegister.MatriculaRequest;
import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.Matricula;
import org.pires.springstudy.infrastructure.repository.CobrancaMatriculaRepository;
import org.springframework.stereotype.Service;

@Service
public class CobrancaMatriculaService {

    private final CobrancaMatriculaRepository cobrancaMatriculaRepository;

    public CobrancaMatriculaService(CobrancaMatriculaRepository cobrancaMatriculaRepository) {
        this.cobrancaMatriculaRepository = cobrancaMatriculaRepository;
    }

    public Cobranca saveCobrancaMatricula(Matricula matricula) {

    }

}
