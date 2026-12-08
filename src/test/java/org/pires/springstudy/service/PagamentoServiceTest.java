package org.pires.springstudy.service;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.pires.springstudy.financy.dto.pagamento.PagamentoRequest;
import org.pires.springstudy.financy.entity.Cobranca;
import org.pires.springstudy.financy.repository.CobrancaRepository;
import org.pires.springstudy.financy.repository.ComprovantePagamentoRepository;
import org.pires.springstudy.financy.repository.PagamentoRepository;
import org.pires.springstudy.financy.service.PagamentoService;
import org.pires.springstudy.matricula.entity.CobrancaMatricula;
import org.pires.springstudy.financy.entity.Pagamento;
import org.pires.springstudy.infrastructure.entity.enums.MetodoPagamento;
import org.pires.springstudy.infrastructure.entity.enums.StatusCobranca;
import org.pires.springstudy.infrastructure.entity.enums.StatusPagamento;
import org.pires.springstudy.infrastructure.entity.enums.TipoCobranca;
import org.pires.springstudy.infrastructure.exceptions.CobrancaAlreadyPaidException;
import org.pires.springstudy.infrastructure.exceptions.PaymentRefusedException;
import org.pires.springstudy.infrastructure.exceptions.UserNotAuthenticated;
import org.pires.springstudy.infrastructure.logs.AuditoriaLogger;
import org.pires.springstudy.matricula.repository.CobrancaMatriculaRepository;
import org.pires.springstudy.user.repository.UsuarioRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Regras de pagamento de mensalidade (RN11, RN12) testadas sem banco: repositórios são mocks.
@ExtendWith(MockitoExtension.class)
class PagamentoServiceTest {

    @Mock private CobrancaRepository cobrancaRepository;
    @Mock private PagamentoRepository pagamentoRepository;
    @Mock private CobrancaMatriculaRepository cobrancaMatriculaRepository;
    @Mock private ComprovantePagamentoRepository comprovantePagamentoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private EntityManager entityManager;
    @Mock private AuditoriaLogger auditoriaLogger;
    @Mock private ApplicationEventPublisher eventPublisher;

    private PagamentoService service;
    private final UUID idCobranca = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        service = new PagamentoService(Clock.system(ZoneId.of("America/Sao_Paulo")), cobrancaRepository,
                pagamentoRepository, cobrancaMatriculaRepository, comprovantePagamentoRepository,
                usuarioRepository, entityManager, auditoriaLogger);
        // o publisher é injetado por campo (@Autowired) no service, então é setado por reflexão
        ReflectionTestUtils.setField(service, "applicationEventPublisher", eventPublisher);
    }

    @AfterEach
    void limparSecurityContext() {
        SecurityContextHolder.clearContext(); // o contexto é estático: não pode vazar para o próximo teste
    }

    private Cobranca cobrancaNoBanco(StatusCobranca status) {
        Cobranca cobranca = new Cobranca(null, LocalDate.now(), new BigDecimal("100.00"), TipoCobranca.MENSALIDADE, status);
        when(cobrancaRepository.findById(idCobranca)).thenReturn(Optional.of(cobranca));
        return cobranca;
    }

    @Test
    void naoPermitePagarCobrancaJaPaga() {
        cobrancaNoBanco(StatusCobranca.PAGA);

        assertThatThrownBy(() -> service.payCobranca(idCobranca, new PagamentoRequest(MetodoPagamento.PIX, true)))
                .isInstanceOf(CobrancaAlreadyPaidException.class);

        verifyNoInteractions(pagamentoRepository); // nenhum pagamento gravado
    }

    @Test
    void pagamentoRecusadoFicaGravadoECobrancaContinuaPendente() {
        // RN11: a tentativa recusada é registrada e a cobrança continua aberta para nova tentativa
        Cobranca cobranca = cobrancaNoBanco(StatusCobranca.PENDENTE);
        when(pagamentoRepository.save(any(Pagamento.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> service.payCobranca(idCobranca, new PagamentoRequest(MetodoPagamento.PIX, false)))
                .isInstanceOf(PaymentRefusedException.class);

        ArgumentCaptor<Pagamento> salvo = ArgumentCaptor.forClass(Pagamento.class);
        verify(pagamentoRepository).save(salvo.capture());
        assertThat(salvo.getValue().getStatus()).isEqualTo(StatusPagamento.RECUSADO);
        assertThat(cobranca.getStatusCobranca()).isEqualTo(StatusCobranca.PENDENTE);
    }

    @Test
    void pagamentoEmDinheiroExigeRecepcionistaAutenticada() {
        // RN12: dinheiro precisa saber QUEM recebeu. Sem usuário logado, nada é gravado.
        cobrancaNoBanco(StatusCobranca.PENDENTE);
        SecurityContextHolder.getContext().setAuthentication(new AnonymousAuthenticationToken(
                "chave", "anonymousUser", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        assertThatThrownBy(() -> service.payCobranca(idCobranca, new PagamentoRequest(MetodoPagamento.DINHEIRO, false)))
                .isInstanceOf(UserNotAuthenticated.class);

        verifyNoInteractions(pagamentoRepository);
    }

    @Test
    void taxaDeMatriculaRecusadaFicaGravadaSemQuebrar() {
        // Regressão: o evento lia pagamento.getCobranca(), que é null em taxa de matrícula -> NullPointerException,
        // rollback e a tentativa recusada não era gravada (quebrava a RN11).
        CobrancaMatricula taxa = new CobrancaMatricula(null, LocalDate.now(), new BigDecimal("50.00"),
                TipoCobranca.TAXA, StatusCobranca.PENDENTE);
        when(cobrancaMatriculaRepository.findById(idCobranca)).thenReturn(Optional.of(taxa));
        when(pagamentoRepository.save(any(Pagamento.class))).thenAnswer(inv -> inv.getArgument(0));

        // tem que ser a exceção de negócio (406), não um NullPointerException (500)
        assertThatThrownBy(() -> service.payCobrancaMatricula(idCobranca, new PagamentoRequest(MetodoPagamento.PIX, false)))
                .isInstanceOf(PaymentRefusedException.class);

        verify(pagamentoRepository).save(any(Pagamento.class));
        verify(eventPublisher).publishEvent(any(Object.class)); // a auditoria recebeu o evento
    }
}
