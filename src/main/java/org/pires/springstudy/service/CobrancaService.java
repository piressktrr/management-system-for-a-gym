package org.pires.springstudy.service;

import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoPlano;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.PagamentoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.UUID;

@Service
public class CobrancaService {

    private final CobrancaRepository cobrancaRepository;

    public CobrancaService(CobrancaRepository cobrancaRepository) {
        this.cobrancaRepository = cobrancaRepository;
    }

    public Cobranca saveCobrancaPlano(MatriculaPlano matriculaPlano) {


            return cobrancaRepository.save(new Cobranca(
                    matriculaPlano.getMatricula(),
                    matriculaPlano,
                    matriculaPlano.getDataInicio(),
                    matriculaPlano.getPlano().getValorPlano(),
                    TipoCobranca.MENSALIDADE,
                    StatusCobranca.PENDENTE));

    }




}
