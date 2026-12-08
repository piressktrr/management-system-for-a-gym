package org.pires.springstudy.service;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.pires.springstudy.infrastructure.onlylogic.CalculadoraVencimentoCobranca;

import static org.assertj.core.api.Assertions.*;
import java.time.LocalDate;

class CalculadoraVencimentoCobrancaTest {

    @ParameterizedTest(name = "[{index}] {5}: ancora={0}, {1} mes(es), pago={2}, venc. anterior={3} -> {4}")
    @CsvSource(textBlock = """
            # ancora,   meses, pagamento,  venc. anterior, esperado,   cenario
            2026-11-16, 1,     2026-12-26, 2026-12-16,     2027-01-16, mensal pago com atraso no mesmo ciclo
            2026-11-16, 1,     2027-02-03, 2026-12-16,     2027-02-16, mensal pago com atraso de mais de um ciclo
            2026-11-16, 3,     2027-02-16, 2027-02-16,     2027-05-16, trimestral pago em dia
            2026-11-16, 6,     2027-05-16, 2027-05-16,     2027-11-16, semestral pago em dia
            2026-12-31, 1,     2027-01-31, 2027-01-31,     2027-02-28, dia 31 cai no ultimo dia de fevereiro
            2027-12-31, 1,     2028-01-31, 2028-01-31,     2028-02-29, dia 31 cai em 29 de fevereiro no ano bissexto
            2027-01-31, 1,     2027-02-28, 2027-02-28,     2027-03-31, dia 31 volta depois de fevereiro
            2026-12-31, 3,     2027-03-31, 2027-03-31,     2027-06-30, trimestral com dia 31 cai em 30 de junho
            """)
    void deveCalcularProximoVencimentoPelaAncora(LocalDate dataInicialCobranca, int duracaoMeses,
                                                 LocalDate dataPagamento, LocalDate dataVencimentoAnterior,
                                                 LocalDate dataEsperada, String cenario) {
        // act
        LocalDate dataRetornada = CalculadoraVencimentoCobranca.calcularVencimento(dataInicialCobranca, duracaoMeses,
                dataPagamento, dataVencimentoAnterior);

        // assert
        assertThat(dataRetornada).isEqualTo(dataEsperada);
    }
}
