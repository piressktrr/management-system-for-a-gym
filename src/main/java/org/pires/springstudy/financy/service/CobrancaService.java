package org.pires.springstudy.financy.service;

import org.pires.springstudy.financy.entity.Cobranca;
import org.pires.springstudy.matricula.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;
import org.pires.springstudy.financy.repository.CobrancaRepository;
import org.springframework.stereotype.Service;

@Service
public class CobrancaService {

    private final CobrancaRepository cobrancaRepository;

    public CobrancaService(CobrancaRepository cobrancaRepository) {
        this.cobrancaRepository = cobrancaRepository;
    }

    public Cobranca saveCobrancaPlano(MatriculaPlano matriculaPlano) {


            return cobrancaRepository.save(new Cobranca(
                    matriculaPlano,
                    matriculaPlano.getDataInicio(),
                    matriculaPlano.getPlano().getValorPlano(),
                    TipoCobranca.MENSALIDADE,
                    StatusCobranca.PENDENTE));

    }




}
