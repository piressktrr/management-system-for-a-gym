package org.pires.springstudy.service;

import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class CobrancaService {

    private final CobrancaRepository cobrancaRepository;

    public CobrancaService(CobrancaRepository cobrancaRepository) {
        this.cobrancaRepository = cobrancaRepository;
    }

    public Cobranca saveCobrancaPlano(MatriculaPlano matriculaPlano) {

        var cobrancaPlano = new Cobranca(
                matriculaPlano.getMatricula(),
                matriculaPlano,
                LocalDate.now(ZoneId.of("America/Sao_Paulo")).plusMonths(1),
                matriculaPlano.getPlano().getValorPlano(),
                TipoCobranca.MENSALIDADE,
                StatusCobranca.PENDENTE);

        return cobrancaRepository.save(cobrancaPlano);


    }
}
