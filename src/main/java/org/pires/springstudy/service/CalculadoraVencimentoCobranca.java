package org.pires.springstudy.service;

import java.time.LocalDate;

public class CalculadoraVencimentoCobranca {

    // Ancora -> matricula plano data inicio
    // Vencimento anterior -> data da cobrança que ta sendo paga
    // Data do pagamento -> hoje
    // Com esses 3 eu descubro o ciclo de vencimento da proxima cobrança
    // data = ancora + (ciclo * duracao meses)

    public static LocalDate calcularVencimento(LocalDate dataInicio,
                                               int duracaoMeses,
                                               LocalDate dataPagamento,
                                               LocalDate vencimentoAnterior) {

        int ciclo = 1;
        // A primeira cobrança tem que nascer na dataInicio ja, pra pessoa pagar e depois entrar na acad

        LocalDate data = dataInicio.plusMonths((long) ciclo * duracaoMeses);


        // data == vencimento anterior -> avança, nao para, is after == data posterior
        while (!data.isAfter(vencimentoAnterior) || !data.isAfter(dataPagamento)) {
            ciclo += 1;
            data = dataInicio.plusMonths((long) ciclo * duracaoMeses);
            if (!data.isEqual(vencimentoAnterior)) {
                return data;
            } else if (!data.isEqual(dataPagamento)) {
                return data;
            }
        }

        return data;
    }
}
