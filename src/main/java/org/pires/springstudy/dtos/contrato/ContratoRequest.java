package org.pires.springstudy.dtos.contrato;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;


public record ContratoRequest(String assinatura) {
}
