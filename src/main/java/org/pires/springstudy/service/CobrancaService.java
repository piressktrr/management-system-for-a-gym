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
        // TO TENTANDO ENTENDER COMO CALCULAR O CICLO DE CADA PESSOA SÓ, PARA SALVAR ESSA INFO
        // DE RESTO TA TRANQUILO

        // c1 -> 16/11 paguei: 18/11 -> a RN07 seria isso? o prox ciclo teria que ser depois do dia 18?

        var total = cobrancaRepository.findAll().size();
        LocalDate dataValidada =
                CalculadoraVencimento.calcularVencimento(
                        matriculaPlano.getDataInicio(),
                        matriculaPlano.getPlano().getDuracaoMeses(),
                        total);



            return cobrancaRepository.save(new Cobranca(
                    matriculaPlano.getMatricula(),
                    matriculaPlano,
                    dataValidada,
                    matriculaPlano.getPlano().getValorPlano(),
                    TipoCobranca.MENSALIDADE,
                    StatusCobranca.PENDENTE));

    }




}
