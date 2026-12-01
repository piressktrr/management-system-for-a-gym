package org.pires.springstudy.service;

import org.pires.springstudy.dtos.aluno.AlunoResponseWithoutID;
import org.pires.springstudy.dtos.cobranca.CobrancaMatriculaResponse;
import org.pires.springstudy.dtos.cobranca.CobrancaResponse;
import org.pires.springstudy.dtos.contrato.ContratoRequest;
import org.pires.springstudy.dtos.contrato.ContratoResponse;
import org.pires.springstudy.dtos.matricula.MatriculaRequest;
import org.pires.springstudy.dtos.matricula.MatriculaResponse;
import org.pires.springstudy.dtos.plano.MatriculaPlanoResponse;
import org.pires.springstudy.dtos.plano.PlanoResumoResponse;
import org.pires.springstudy.dtos.rematricula.RematriculaRegister;
import org.pires.springstudy.dtos.rematricula.RematriculaResponse;
import org.pires.springstudy.infrastructure.entity.*;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;
import org.pires.springstudy.infrastructure.exceptions.AlunoNotFoundException;
import org.pires.springstudy.infrastructure.exceptions.CobrancaIsPendenteForAluno;
import org.pires.springstudy.infrastructure.exceptions.PlanoNotFoundException;
import org.pires.springstudy.infrastructure.exceptions.ResourceNotFoundException;
import org.pires.springstudy.infrastructure.repository.AlunoRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.MatriculaRepository;
import org.pires.springstudy.infrastructure.repository.PlanoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RematriculaService {
    private final AlunoRepository alunoRepository;
    private final MatriculaRepository matriculaRepository;
    private final CobrancaRepository cobrancaRepository;
    private final PlanoRepository planoRepository;

    private final MatriculaService matriculaService;
    private final ContratoService contratoService;
    private final MatriculaPlanoService matriculaPlanoService;
    private final CobrancaService cobrancaService;
    private final CobrancaMatriculaService cobrancaMatriculaService;

    private final static BigDecimal precoRematricula = BigDecimal.valueOf(30.0);
    public RematriculaService(AlunoRepository alunoRepository,
                              MatriculaRepository matriculaRepository,
                              CobrancaRepository cobrancaRepository,
                              MatriculaService matriculaService,
                              ContratoService contratoService,
                              MatriculaPlanoService matriculaPlanoService,
                              CobrancaService cobrancaService,
                              CobrancaMatriculaService cobrancaMatriculaService,
                              PlanoRepository planoRepository) {
        this.alunoRepository = alunoRepository;
        this.matriculaRepository = matriculaRepository;
        this.cobrancaRepository = cobrancaRepository;
        this.matriculaService = matriculaService;
        this.contratoService = contratoService;
        this.matriculaPlanoService = matriculaPlanoService;
        this.cobrancaService = cobrancaService;
        this.cobrancaMatriculaService = cobrancaMatriculaService;
        this.planoRepository = planoRepository;
    }

    @Transactional(rollbackFor = Exception.class)
    public RematriculaResponse rematricularAluno(RematriculaRegister rematriculaRegister) {
        Optional<Aluno> aluno = Optional.of(alunoRepository.findById(rematriculaRegister.alunoId())
                .orElseThrow(() -> new AlunoNotFoundException("Aluno não foi encontrado na base de dados!!")));

        Optional<Plano> plano = Optional.of(planoRepository.findById(rematriculaRegister.planoId())
                .orElseThrow(() -> new PlanoNotFoundException("plano não encontrado na base de dados!!")));

        List<Matricula> matriculaAntigaAluno = matriculaRepository.findAllMatriculasByAluno(aluno.get().getId());


        List<Cobranca> cobrancas =
                cobrancaRepository.findAllByMatriculaPlano_Matricula_Aluno_Cpf(aluno.get().getCpf())
                        .stream()
                        .filter(c -> c.getStatusCobranca().equals(StatusCobranca.PENDENTE))
                        .toList();


        if (matriculaAntigaAluno.isEmpty()) {
            throw new ResourceNotFoundException("Lista de matriculas para o aluno está vazia!!");
        }

        matriculaAntigaAluno.forEach(matricula -> {
            if (matricula.getStatus().equals(StatusMatricula.ATIVA)) {
                throw new IllegalArgumentException("Uma matricula está ativa para o aluno, então ele não pode se rematricular!!");
            } else if (matricula.getDataDesligamento() == null) {
                throw new IllegalArgumentException("A data de desligamento está nulo" +
                        " para o aluno, então ele não pode se rematricular!!");
            }
        });

        if (!cobrancas.isEmpty()) {
            throw new CobrancaIsPendenteForAluno("de algum modo, há cobranças pendentes para o aluno que está " +
                    "com a matricula cancelada/inativa!");
        }

        BigDecimal novaTaxaMatricula = BigDecimal.valueOf(30.0);

        Matricula novaMatricula = matriculaService.saveMatricula(
                new MatriculaRequest(rematriculaRegister.descricaoSaude(), precoRematricula),
                aluno.get());

        Contrato novoContrato = contratoService.saveContrato(new ContratoRequest(rematriculaRegister.assinaturaAluno()),
                novaMatricula);

        MatriculaPlano novaMatriculaPlano = matriculaPlanoService.saveMatriculaPlano(plano.get(), novaMatricula);
        var cobrancaMensalidade = cobrancaService.saveCobrancaPlano(novaMatriculaPlano);
        var cobracaMatricula = cobrancaMatriculaService.saveCobrancaMatricula(novaMatricula, novaTaxaMatricula);



        return new RematriculaResponse(
                new AlunoResponseWithoutID(
                        aluno.get().getNome(),
                        aluno.get().getSobrenome(),
                        aluno.get().getSexo()),

                new MatriculaResponse(novaMatricula.getId(),
                        novaMatricula.getDataMatricula(),
                        novaMatricula.getValorMatricula(),
                        novaMatricula.getStatus()),

                new ContratoResponse(novoContrato.getDataAssinatura()),

                new PlanoResumoResponse(
                        plano.get().getTipoPlano(),
                        plano.get().getValorPlano()),

                new MatriculaPlanoResponse(
                        novaMatriculaPlano.getDataInicio(),
                        novaMatriculaPlano.getDataFim()),

                new CobrancaMatriculaResponse(
                        cobracaMatricula.getId(),
                        cobracaMatricula.getTipoCobranca(),
                        cobracaMatricula.getStatusCobranca()),
                new CobrancaResponse(
                        cobrancaMensalidade.getId(),
                        cobrancaMensalidade.getTipoCobranca(),
                        cobrancaMensalidade.getStatusCobranca())
                );


    }
}
