package org.pires.springstudy.service;

import org.pires.springstudy.infrastructure.entity.Cobranca;
import org.pires.springstudy.infrastructure.entity.MatriculaPlano;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;
import org.pires.springstudy.infrastructure.entity.enums.TipoPlano;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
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
        // TO TENTANDO ENTENDER COMO CALCULAR O CICLO DE CADA PESSOA SÓ, PARA SALVAR ESSA INFO
        // DE RESTO TA TRANQUILO

        LocalDate dataValidada =
                CalculadoraVencimento.calcularVencimento(matriculaPlano.getDataInicio(),
                        matriculaPlano.getPlano().getDuracaoMeses(), 0);



            return cobrancaRepository.save(new Cobranca(
                    matriculaPlano.getMatricula(),
                    matriculaPlano,
                    dataValidada,
                    matriculaPlano.getPlano().getValorPlano(),
                    TipoCobranca.MENSALIDADE,
                    StatusCobranca.PENDENTE));

    }




}
