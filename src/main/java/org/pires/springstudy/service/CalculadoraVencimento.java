package org.pires.springstudy.service;

import java.time.LocalDate;
import java.time.YearMonth;

public class CalculadoraVencimento {

    // ancora -> matricula plano data inicio
    // vencimento anterior -> data da cobrança que ta sendo paga
    // data do pagamento -> hoje
    // esses 3 eu descubro o ciclo
    // data = ancora + (ciclo * duracao meses)
    // while (data < vencimento anterior || data < pagamento de hoje) {
    //      ciclo += 1
    //      vencimento = vencimento anterior || pagamento de hoje
    // }
    public static LocalDate calcularVencimento(LocalDate ancora,
                                               int duracaoMeses,
                                               LocalDate dataPagamento,
                                               LocalDate vencimentoAnterior) {

        int ciclo = 1;
        // acho que agora ta certinho
        // e a primeira cobrança tem que nascer na dataInicio ja, pra pessoa pagar e depois entrar na acad

        LocalDate data = ancora.plusMonths((long) ciclo * duracaoMeses);


        // data == vencimento anterior -> avança, nao para, is after == data posterior
        while (!data.isAfter(vencimentoAnterior) || !data.isAfter(dataPagamento)) {
            ciclo += 1;
            data = ancora.plusMonths((long) ciclo * duracaoMeses);
            if (!data.isEqual(vencimentoAnterior)) {
                return data;
            } else if (!data.isEqual(dataPagamento)) {
                return data;
            }
        }

        return data;
    }
}
