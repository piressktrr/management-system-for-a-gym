package org.pires.springstudy.service;

import lombok.extern.slf4j.Slf4j;
import org.pires.springstudy.dtos.ContratoRequestSearch;
import org.pires.springstudy.dtos.request.alunoRegister.AlunoRequest;
import org.pires.springstudy.dtos.response.alunoRegister.AlunoResponse;
import org.pires.springstudy.dtos.response.alunoSearch.AlunoResponseSearch;
import org.pires.springstudy.dtos.response.alunoSearch.AlunoResponseSearchWithCobrancas;
import org.pires.springstudy.infrastructure.entity.*;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusContrato;
import org.pires.springstudy.infrastructure.entity.enums.StatusMatricula;
import org.pires.springstudy.infrastructure.exceptions.ConflictByCreateAluno;
import org.pires.springstudy.infrastructure.exceptions.IllegalCredentialsException;
import org.pires.springstudy.infrastructure.exceptions.ResourceNotFoundException;
import org.pires.springstudy.infrastructure.repository.AlunoRepository;
import org.pires.springstudy.infrastructure.repository.CobrancaRepository;
import org.pires.springstudy.infrastructure.repository.ContratoRepository;
import org.pires.springstudy.infrastructure.repository.EnderecoRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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

    public LocalDateTime getDataAtual() {
        return LocalDateTime.now(clock);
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

    public List<AlunoResponseSearch> searchAlunoByName(@RequestParam String nome) {

        return alunoRepository.findAllByNome(nome)
                .stream()
                .map(aluno -> new AlunoResponseSearch(
                        aluno.getId(),
                        aluno.getNome(),
                        aluno.getSobrenome(),
                        aluno.getSexo()
                ))
                .toList();

    }

    public AlunoResponseSearchWithCobrancas searchAlunoByCPFForCobrancas(@RequestParam String cpf) {
        var aluno = alunoRepository.findByCpf(cpf.replaceAll("\\D", ""))
                .orElseThrow(() -> new ResourceNotFoundException("Cpf Não cadastrado"));

        // talvez seja melhor fazer isso com a busca por nome, por ser menos invasivo
        var cobrancas = cobrancaRepository.findAllByMatriculaPlano_Matricula_Aluno_Cpf(cpf);
        return new AlunoResponseSearchWithCobrancas(
                aluno.getId(),
                aluno.getNome(),
                aluno.getSobrenome(),
                aluno.getSexo(), cobrancas);

    }

    public List<AlunoResponse> searchAlunoByStatusCobranca(StatusCobranca statusCobranca) {

        return cobrancaRepository.findAlunosByStatusCobranca(statusCobranca)
                .stream()
                .map(a -> new AlunoResponse(a.getNome(), a.getSobrenome(), a.getSexo()))
                .toList();
    }

    public List<AlunoResponse> searchAlunoByCobrancaVencida() {


        return cobrancaRepository.findAlunosByStatusCobrancaPendenteAndDataVencimentoBeforeActualDate(
                        StatusCobranca.PENDENTE, getDataAtual()) // aplica o fuso do horario de brasilia
                .stream()
                .map(a -> new AlunoResponse(a.getNome(), a.getSobrenome(), a.getSexo()))
                .toList();
    }

    public List<AlunoResponse> searchAlunosByContratoStatus(StatusContrato statusContrato) {

        switch (statusContrato) {
            case CANCELADO -> {
                return contratoRepository.findAlunosByContratoDataEncerramentoBecauseStatusIsCancel()
                        .stream()
                        .map(c ->
                                new AlunoResponse(c.getNome(),
                                        c.getSobrenome(),
                                        c.getSexo()))
                        .toList();
            }
            case BLOQUEADO ->  {
                // contrato bloqueado = cobranca pendente ha mais de 20 dias + matricula ativa
                LocalDate limite = LocalDate.from(getDataAtual().minusDays(20));
                List<Aluno> alunosByContratoMatriculaId =
                        cobrancaRepository.findMatriculasByStatusCobranca_PendenteAndStatusMatricula_Ativa(limite);


                return alunosByContratoMatriculaId.stream()
                        .map(c ->
                                new AlunoResponse(c.getNome(),
                                        c.getSobrenome(),
                                        c.getSexo()))
                        .toList();
            }
            case ATIVO -> {
                return contratoRepository.findAll()
                        .stream()
                        .map(ct -> new AlunoResponse(ct.getMatricula().getAluno().getNome(),
                                ct.getMatricula().getAluno().getSobrenome(),
                                ct.getMatricula().getAluno().getSexo()
                        ))
                        .toList();
            }
            case null, default -> throw new IllegalCredentialsException("Insira credenciais validas para o contrato!!");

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
            throw new ConflictByCreateAluno("Erro na hora de salvar aluno, cheque as credenciais e tente novamente!");
            // aqui eu nao quero falar q o erro foi no CPF, para não dar informações a pessoas maliciosas
        }
    }

    // provavelmente esses dois de baixo sao boilerplate, ver dps se da pra elimina-los
    private void checkEmail(String email) {
        if (alunoRepository.existsByEmail(email)) {
            throw new ConflictByCreateAluno("Erro na hora de salvar aluno, cheque as credenciais e tente novamente!");

        }
    }

    private void checkTelefone(String telefone) {
        if (alunoRepository.existsByTelefone(telefone)) {
            throw new ConflictByCreateAluno("Erro na hora de salvar aluno, cheque as credenciais e tente novamente!");

        }
    }
}
