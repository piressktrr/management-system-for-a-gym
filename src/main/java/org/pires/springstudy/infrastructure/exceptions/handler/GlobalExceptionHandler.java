package org.pires.springstudy.infrastructure.exceptions.handler;

import org.jspecify.annotations.NonNull;
import org.pires.springstudy.infrastructure.exceptions.BusinessRuleException;
import org.pires.springstudy.infrastructure.exceptions.InvalidRefreshTokenException;
import org.pires.springstudy.infrastructure.exceptions.InvalidRequestException;
import org.pires.springstudy.infrastructure.exceptions.PaymentRefusedException;
import org.pires.springstudy.infrastructure.exceptions.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

//
//
// 1. Um handler por familia. Cada base de exceção é um status HTTP:
//      ResourceNotFoundException  -> 404 (AlunoNotFound, PlanoNotFound herdam dela)
//      BusinessRuleException      -> 409 (Duplicate*, Cobranca*, Invalid* herdam dela)
//      InvalidRequestException    -> 400
//      PaymentRefusedException    -> 422
//    Exceção nova que herdar de uma base já sai com o status certo, sem mexer aqui.
//
// 2. Corpo da resposta em ProblemDetail (padrão RFC 9457 que o Spring já suporta), em vez de String:
//      { "type": "about:blank", "title": "Conflict", "status": 409, "detail": "<mensagem>", "instance": "/v1/..." }
//
// 3. Estende ResponseEntityExceptionHandler: os erros do próprio Spring MVC (JSON malformado,
//    parâmetro com tipo errado, rota inexistente) continuam com o status certo (400, 404, 405...)
//    em vez de caírem no handler genérico e virarem 500.
//
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404: o recurso pedido não existe
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    // 409: o pedido é válido, mas conflita com o estado atual (cobrança já paga, matrícula cancelada, CPF repetido...)
    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail handleBusinessRule(BusinessRuleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    // 400: o pedido em si está errado (ex.: status de contrato inválido no filtro)
    @ExceptionHandler(InvalidRequestException.class)
    public ProblemDetail handleInvalidRequest(InvalidRequestException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    // 422: o pagamento foi processado e recusado (a tentativa fica gravada, RN11)
    @ExceptionHandler(PaymentRefusedException.class)
    public ProblemDetail handlePaymentRefused(PaymentRefusedException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_ACCEPTABLE, e.getMessage());
    }

    // 401: refresh token inválido. A mensagem é genérica de propósito: não diz se expirou, se foi revogado
    // ou se nunca existiu, para não dar pista a quem está testando tokens roubados.
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ProblemDetail handleInvalidRefreshToken(InvalidRefreshTokenException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Sessão inválida ou expirada. Faça login novamente.");
    }

    // 409: constraint do banco violada (UNIQUE, CHECK, FK). Rede de segurança caso uma validação
    // do service deixe passar. A mensagem do banco não vai para o cliente, porque expõe nomes de tabela.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException e) {
        log.warn("Violação de integridade no banco", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Os dados conflitam com um registro existente.");
    }

    // 401: login com usuário ou senha errados (o authenticate() do AuthController lança dentro do controller,
    // então a exceção passa por aqui; sem este handler, o handler genérico abaixo transformaria em 500)
    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Credenciais inválidas.");
    }

    // 403: autenticado, mas sem permissão. Mesmo motivo do 401: evita cair no genérico.
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Acesso negado.");
    }

    // 400 do @Valid no @RequestBody: devolve também QUAL campo falhou e por quê
    // ex.: "erros": { "cpf": "Cpf inválido, digite um válido para prosseguir" }
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  @NonNull HttpHeaders headers,
                                                                  @NonNull HttpStatusCode status,
                                                                  @NonNull WebRequest request) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Campos inválidos.");
        Map<String, String> erros = new LinkedHashMap<>();
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            erros.putIfAbsent(erro.getField(), erro.getDefaultMessage());
        }
        body.setProperty("erros", erros);
        return ResponseEntity.badRequest().body(body);
    }

    // 500: qualquer coisa não prevista. Loga o stack trace no servidor e devolve uma mensagem genérica,
    // para não vazar detalhes internos (nome de classe, SQL) para o cliente.
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception e) {
        log.error("Erro não tratado", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
    }
}
