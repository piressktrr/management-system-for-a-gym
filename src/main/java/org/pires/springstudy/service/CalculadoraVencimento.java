package org.pires.springstudy.service;

import java.time.LocalDate;
import java.time.YearMonth;

public class CalculadoraVencimento {
    private static int n_ciclo = 0;

    public static LocalDate calcularVencimento(LocalDate dataCobranca, int duracaoMeses, int ciclo) {
        final LocalDate ancora = LocalDate.of(dataCobranca.getYear(), dataCobranca.getMonth(), dataCobranca.getDayOfMonth());
        n_ciclo += ciclo;
        return ancora.plusMonths(duracaoMeses);
    }
}
