package org.pires.springstudy.service;

import java.time.LocalDate;
import java.time.YearMonth;

public class CalculadoraVencimento {
    private static int n_ciclo = 0;


    // ancora -> matricula plano data inicio
    // vencimento anterior -> data da cobrança que ta sendo paga
    // data do pagamento -> hoje
    // esses 3 eu descubro o ciclo
    // data = ancora + (ciclo * duracao meses)
    // while (data < vencimento anterior || data < pagamento de hoje) {
    //      ciclo += 1
    //      vencimento = vencimento anterior || pagamento de hoje
    // }
    public static LocalDate calcularVencimento(LocalDate ancora, int duracaoMeses, int ciclo) {


        // acho que agora ta certinho
        // e a primeira cobrança tem que nascer na dataInicio ja, pra pessoa pagar e depois entrar na acad

        LocalDate vencimentoAnterior = ancora.minusMonths(1);
        LocalDate dataPagamento = LocalDate.now();



        LocalDate data = ancora.plusMonths((long) ciclo * duracaoMeses);

        while (data.isBefore(vencimentoAnterior) && data.isBefore(dataPagamento)) {
            ciclo += 1;
            data = ancora.plusMonths((long) ciclo * duracaoMeses);
            if (data.isEqual(vencimentoAnterior)) {
                return data;
            } else if (data.isEqual(dataPagamento)) {
                return data;
            }
        }

        return vencimentoAnterior;
    }
}
