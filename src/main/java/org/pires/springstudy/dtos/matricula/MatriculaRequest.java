package org.pires.springstudy.dtos.matricula;


import java.math.BigDecimal;

public record MatriculaRequest (String descricaoSaude, BigDecimal valorMatricula) {
}
