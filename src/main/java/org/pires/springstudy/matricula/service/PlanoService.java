package org.pires.springstudy.matricula.service;


import lombok.extern.slf4j.Slf4j;
import org.pires.springstudy.matricula.dto.plano.PlanoResponse;
import org.pires.springstudy.matricula.entity.Plano;
import org.pires.springstudy.infrastructure.exceptions.PlanoNotFoundException;
import org.pires.springstudy.infrastructure.logs.AuditoriaLogger;
import org.pires.springstudy.matricula.repository.PlanoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class PlanoService {
    private final PlanoRepository planoRepository;

    public PlanoService(PlanoRepository planoRepository, AuditoriaLogger auditoriaLogger) {
        this.planoRepository = planoRepository;
    }

    public List<PlanoResponse> getPlanos() {

        var w = planoRepository.findAll().stream().map(p -> new PlanoResponse(
                p.getId(), p.getTipoPlano(), p.getValorPlano(), p.getDuracaoMeses(), p.isPermitePessoaExtra()))
                .toList();

        var p = planoRepository.findAll();

        return w;

    }

    public Plano findById(Long id) {
        var p = planoRepository.findById(id).orElseThrow(() -> new PlanoNotFoundException("Plano não encontrado na base da dados!"));


        return p;
    }


}
