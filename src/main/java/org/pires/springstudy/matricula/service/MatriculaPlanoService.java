package org.pires.springstudy.matricula.service;


import org.pires.springstudy.student.dto.AlunoResponse;
import org.pires.springstudy.matricula.dto.plano.PlanoHistoricoResponse;
import org.pires.springstudy.matricula.entity.Matricula;
import org.pires.springstudy.matricula.entity.MatriculaPlano;
import org.pires.springstudy.matricula.entity.Plano;
import org.pires.springstudy.matricula.repository.MatriculaPlanoRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class MatriculaPlanoService {

    private final MatriculaPlanoRepository matriculaPlanoRepository;
    private final Clock clock;

    public MatriculaPlanoService(MatriculaPlanoRepository matriculaPlanoRepository, Clock clock) {
        this.matriculaPlanoRepository = matriculaPlanoRepository;
        this.clock = clock;
    }

    public MatriculaPlano saveMatriculaPlano(Plano plano, Matricula matricula, LocalDateTime clock ) {
        return matriculaPlanoRepository.save(new MatriculaPlano(
                matricula,
                plano,
                clock.toLocalDate(),
                null
        ));
    }


    public List<AlunoResponse> findAlunosByPlanoId(Long planoId) {

        return matriculaPlanoRepository.findAlunosByPlanoId(planoId).stream()
                .map(a -> new AlunoResponse(a.getId(), a.getNome(), a.getSobrenome(), a.getSexo()))
                .toList();

    }

    public List<PlanoHistoricoResponse> searchPlanosByAluno(UUID idAluno) {
        return
                matriculaPlanoRepository.findAllMatriculaPlanoByAlunoId(idAluno)
                        .stream()
                        .map(mp -> new PlanoHistoricoResponse(mp.getPlano(),
                                mp.getDataInicio(),
                                mp.getDataFim()))
                        .toList();
    }
}
