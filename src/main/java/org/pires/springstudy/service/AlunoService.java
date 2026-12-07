package org.pires.springstudy.service;


import org.pires.springstudy.dtos.cobranca.CobrancaResponseSearch;
import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;
import org.pires.springstudy.infrastructure.exceptions.DuplicateAlunoException;
import org.pires.springstudy.infrastructure.exceptions.InvalidRequestException;
import org.pires.springstudy.infrastructure.exceptions.ResourceNotFoundException;
import org.pires.springstudy.dtos.aluno.AlunoCobrancasResponse;
import org.pires.springstudy.dtos.aluno.AlunoRequest;
import org.pires.springstudy.dtos.aluno.AlunoResponse;
import org.pires.springstudy.dtos.aluno.AlunoResponseWithoutID;
import lombok.extern.slf4j.Slf4j;
import org.pires.springstudy.infrastructure.entity.*;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusContrato;
import org.pires.springstudy.infrastructure.logs.AuditoriaLogger;
import org.pires.springstudy.infrastructure.repository.AlunoRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.ContratoRepository;
import org.pires.springstudy.infrastructure.repository.EnderecoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final EnderecoRepository enderecoRepository;
    private final CobrancaRepository cobrancaRepository;
    private final ContratoRepository contratoRepository;
    private final Clock clock;



    public AlunoService(AlunoRepository alunoRepository,
                        EnderecoRepository enderecoRepository,
                        CobrancaRepository cobrancaRepository,
                        ContratoRepository contratoRepository,
                        Clock clock) {
        this.alunoRepository = alunoRepository;
        this.enderecoRepository = enderecoRepository;
        this.cobrancaRepository = cobrancaRepository;
        this.contratoRepository = contratoRepository;
        this.clock = clock;
    }



    public Aluno saveAluno(AlunoRequest alunoRequest) {

        var cpfSemCaracteres = alunoRequest.CPF().replaceAll("\\D", "");
        var telefoneSemCaracteres = alunoRequest.telefone().replaceAll("\\D", "");
        var cepSemCaracteres = alunoRequest.endereco().cep().replaceAll("\\D", "");
        var complementoNormalizado = alunoRequest.endereco().complemento().replace(" ", "");


        checkCpf(cpfSemCaracteres); // checa se ja tem cpf cadastrado
        checkTelefone(telefoneSemCaracteres); // checa se ja tem telefone cadastrado
        checkEmail(alunoRequest.email());  // checa se ja tem email cadastrado
        var endereco = searchByNumComplCep(alunoRequest, cepSemCaracteres, complementoNormalizado);
        // se houver endereço, retorna o mesmo endereço
        // se nao cria um novo pro aluno

        return alunoRepository.save(Aluno.builder()
                .endereco(endereco)
                .cpf(cpfSemCaracteres)
                .nome(alunoRequest.nome())
                .sobrenome(alunoRequest.sobrenome())
                .sexo(alunoRequest.sexo())
                .dataNascimento(alunoRequest.dataNascimento())
                .telefone(telefoneSemCaracteres)
                .email(alunoRequest.email().toLowerCase())
                .build());


    }

    public AlunoCobrancasResponse searchAlunoByCPFForCobrancas(@RequestParam String cpf) {
        String cpfLimpo = cpf.replaceAll("\\D", "");

        var aluno = alunoRepository.findByCpf(cpfLimpo)
                .orElseThrow(() -> new ResourceNotFoundException("Cpf Não cadastrado"));

        // cobrancas pendentes e sem pagar a 20 dias
        var cobrancas = cobrancaRepository.findAllByMatriculaPlano_Matricula_Aluno_Cpf(cpfLimpo)
                .stream()
                .filter(
                        c -> c.getStatusCobranca().equals(StatusCobranca.PENDENTE))
                .filter(c -> c.getDataDeVencimento().isBefore(LocalDate.now(clock)))
                .map(c -> new CobrancaResponseSearch(
                        c.getId(),
                        c.getDataDeVencimento(),
                        c.getValorAPagar(),
                        c.getStatusCobranca()
                ))
                .toList();


        return new AlunoCobrancasResponse(
                aluno.getId(),
                aluno.getNome(),
                aluno.getSobrenome(),
                aluno.getSexo(), cobrancas
        );

    }

    public List<AlunoResponse> searchAlunoByName(@RequestParam String nome) {

        return alunoRepository.findAllByNome(nome)
                .stream()
                .map(aluno -> new AlunoResponse(
                        aluno.getId(),
                        aluno.getNome(),
                        aluno.getSobrenome(),
                        aluno.getSexo()
                ))
                .toList();

    }


    public List<AlunoResponseWithoutID> searchAlunoByStatusCobranca(StatusCobranca statusCobranca) {

        return cobrancaRepository.findAlunosByStatusCobranca(statusCobranca)
                .stream()
                .map(a -> new AlunoResponseWithoutID(a.getNome(), a.getSobrenome(), a.getSexo()))
                .toList();
    }

    public List<AlunoResponseWithoutID> searchAlunoByCobrancaVencida() {


        return cobrancaRepository.findAlunosComCobrancaVencida(
                        StatusCobranca.PENDENTE, getDataAtual().toLocalDate()) // aplica o fuso do horario de brasilia
                .stream()
                .map(a -> new AlunoResponseWithoutID(a.getNome(), a.getSobrenome(), a.getSexo()))
                .toList();
    }

    public List<AlunoResponseWithoutID> searchAlunosByContratoStatus(StatusContrato statusContrato) {
        LocalDateTime dataAtual = LocalDateTime.now(clock);
        switch (statusContrato) {
            case CANCELADO -> {
                return contratoRepository.findAlunosComContratoCancelado()
                        .stream()
                        .map(c ->
                                new AlunoResponseWithoutID(c.getNome(),
                                        c.getSobrenome(),
                                        c.getSexo()))
                        .toList();
            }
            case BLOQUEADO ->  {
                // contrato bloqueado = cobranca pendente ha mais de 20 dias + matricula ativa

                List<Aluno> alunosComContratoBloqueado =
                        cobrancaRepository.findAlunosComContratoBloqueado(dataAtual.toLocalDate());


                return alunosComContratoBloqueado.stream()
                        .map(a ->
                                new AlunoResponseWithoutID(a.getNome(),
                                        a.getSobrenome(),
                                        a.getSexo()))
                        .toList();
            }
            case ATIVO -> {
                return contratoRepository.findAlunosComContratoAtivo(dataAtual.toLocalDate())
                        .stream()
                        .map(a -> new AlunoResponseWithoutID(a.getNome(), a.getSobrenome(), a.getSexo()))
                        .toList();
            }
            case HISTORICO_CANCELADO -> {
                return contratoRepository.findAlunosComCancelamentoNoHistorico()
                        .stream()
                        .map(a -> new AlunoResponseWithoutID(a.getNome(), a.getSobrenome(), a.getSexo()))
                        .toList();
            }
            // [refactor] antes: IllegalCredentialsException (o filtro de status é que é inválido -> 400)
            case null, default -> throw new InvalidRequestException("Insira credenciais validas para o contrato!!");

        }


        // checar se essa logica aqui ta correta e ja implementar as 2RFS que ele ta falando e anotar tudo no caderninho
        // pedir para o claude arrumar as classe de dto pq isso dai eh boilerplate + arrumar todas as exceções no
        // exception handler e criar novas exceptions onde é necessário

    }



    private Endereco searchByNumComplCep(AlunoRequest alunoRequest, String cepSemCaracteres, String complementoNormalizado) {


        return enderecoRepository.findByNumeroAndComplementoAndCep(
                        alunoRequest.endereco().numero(),
                        complementoNormalizado, //  por enquanto ele ta aceitando ""
                        cepSemCaracteres)

                .orElse(new Endereco(alunoRequest.endereco().rua(),
                        alunoRequest.endereco().numero(),
                        complementoNormalizado,
                        alunoRequest.endereco().bairro(),
                        alunoRequest.endereco().municipio(),
                        alunoRequest.endereco().estado(),
                        alunoRequest.endereco().pais(),
                        cepSemCaracteres));


    }

    private void checkCpf(String cpf) {
        if (alunoRepository.existsByCpf(cpf)) {
            throw new DuplicateAlunoException("Erro na hora de salvar aluno, cheque as credenciais e tente novamente!");
            // aqui eu nao quero falar q o erro foi no CPF, para não dar informações a pessoas maliciosas
        }
    }

    // provavelmente esses dois de baixo sao boilerplate, ver dps se da pra elimina-los
    private void checkEmail(String email) {
        if (alunoRepository.existsByEmail(email)) {
            throw new DuplicateAlunoException("Erro na hora de salvar aluno, cheque as credenciais e tente novamente!");

        }
    }

    private void checkTelefone(String telefone) {
        if (alunoRepository.existsByTelefone(telefone)) {
            throw new DuplicateAlunoException("Erro na hora de salvar aluno, cheque as credenciais e tente novamente!");

        }
    }

    private LocalDateTime getDataAtual() {
        return LocalDateTime.now(clock);
    }
}
