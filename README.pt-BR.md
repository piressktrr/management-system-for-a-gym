![Java 25](https://img.shields.io/badge/Java_25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot 4.1](https://img.shields.io/badge/Spring_Boot_4.1-6DB33F?style=for-the-badge&logo=springboot&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white) ![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL_17-4169E1?style=for-the-badge&logo=postgresql&logoColor=white) ![Flyway](https://img.shields.io/badge/Flyway-CC0200?style=for-the-badge&logo=flyway&logoColor=white) ![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white) ![Grafana](https://img.shields.io/badge/Grafana-F46800?style=for-the-badge&logo=grafana&logoColor=white) ![Loki](https://img.shields.io/badge/Loki-F46800?style=for-the-badge&logo=grafana&logoColor=white) ![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white) ![Testcontainers](https://img.shields.io/badge/Testcontainers-291A3F?style=for-the-badge&logo=testcontainers&logoColor=white) ![Swagger](https://img.shields.io/badge/Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=white) ![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)

[![CI](https://github.com/piressktrr/management-system-for-a-gym/actions/workflows/maven.yml/badge.svg)](https://github.com/piressktrr/management-system-for-a-gym/actions/workflows/maven.yml)

# API de Gestão de Academia

[🇺🇸 Read in English](README.md)

API REST para a recepção de uma academia: cadastro de alunos, matrículas, planos, contratos, cobranças, pagamentos, rotina diária de inadimplência e trilha de auditoria de tudo o que a recepcionista altera.

Feito sozinho como projeto de estudo, do levantamento de requisitos ao CI, em cerca de **2 meses (out–dez de 2026, 148 commits)**.

---

## Arquitetura

![Diagrama de arquitetura](docs/architecture.svg)

Detalhes em [architecture.md](architecture.md) (em inglês).

---

## Tecnologias

**Núcleo**
- Java 25
- Spring Boot 4.1 (Web MVC)
- Spring Data JPA + Hibernate
- Spring Security + JWT (jjwt): access token + refresh token com rotação
- Spring Validation (Bean Validation)
- Spring Scheduling (rotina diária com `@Scheduled`)
- Spring Events (`@TransactionalEventListener` para os logs de auditoria)
- Spring Profiles (`dev` / `prod`: segurança, nível de log e destino dos logs separados por ambiente)
- `ApplicationRunner` (cria o primeiro admin ao subir, a partir de variáveis de ambiente)
- Hibernate Envers (histórico interno de alterações)
- springdoc-openapi (Swagger UI)
- Lombok

**Dados**
- PostgreSQL 17
- Flyway (13 migrations versionadas; CHECK constraints e índices únicos parciais garantem regras de negócio no próprio banco)

**Observabilidade**
- SLF4J + Logback (layout JSON, MDC com ID da requisição e usuário)
- loki4j (appender do Logback que envia os logs para o Loki)
- Grafana Loki (retenção separada para logs técnicos e de auditoria)
- Grafana

**Testes e entrega**
- Testes unitários: JUnit 5, Mockito, AssertJ (regras de negócio isoladas do banco)
- Testes de integração: Spring Boot Test + Testcontainers (aplicação subindo contra um PostgreSQL real em container)
- Docker + Docker Compose
- GitHub Actions (CI)

**Ferramentas**
- IntelliJ IDEA
- Postman (testes manuais da API e pagamentos simulados)
- Claude Code: usado para boilerplate, documentação e revisão de código durante o desenvolvimento. As regras de negócio, a modelagem e o código principal foram escritos por mim.

---

## Banco de dados

Tabelas usadas pela aplicação (as tabelas do Flyway e do Envers foram omitidas).

```mermaid
erDiagram
    endereco ||--o{ aluno : "lives at"
    aluno ||--o{ matricula : has
    matricula ||--|| contrato : signs
    matricula ||--o{ matricula_plano : "plan history"
    plano ||--o{ matricula_plano : ""
    matricula_plano ||--o{ cobranca : "monthly bills"
    matricula ||--o{ cobranca_matricula : "enrollment fee"
    cobranca ||--o{ pagamento : ""
    cobranca_matricula ||--o{ pagamento : ""
    usuario |o--o{ pagamento : "confirms cash"
    pagamento ||--o| comprovante_pagamento : receipt
    cobranca ||--o| aviso : "blocked notice"
    usuario ||--o{ refresh_token : sessions

    endereco {
        uuid id PK
        string rua
        string numero
        string complemento
        string bairro
        string municipio
        string estado
        string pais
        string cep
    }
    aluno {
        uuid id PK
        uuid id_endereco FK
        string cpf UK
        string nome
        string sobrenome
        string sexo
        date data_nascimento
        string telefone UK
        string email UK
    }
    matricula {
        uuid id PK
        uuid id_aluno FK
        text descricao_saude
        timestamp data_matricula
        decimal valor_matricula
        string status "ATIVA | INATIVA | CANCELADA"
        string motivo_desligamento
        timestamp data_desligamento
    }
    contrato {
        uuid id PK
        uuid id_matricula FK
        text descricao_contratual
        timestamp data_assinatura
        string assinatura
        timestamp data_encerramento
    }
    plano {
        bigint id PK
        string tipo_plano "MENSAL | TRIMESTRAL | SEMESTRAL"
        decimal valor_plano
        int duracao_meses
        boolean permite_pessoa_extra
    }
    matricula_plano {
        uuid id PK
        uuid id_matricula FK
        bigint id_plano FK
        date data_inicio "billing anchor"
        date data_fim
    }
    cobranca {
        uuid id PK
        uuid id_matricula_plano FK
        date data_de_vencimento_cobranca
        decimal valor_a_pagar
        string tipo_de_cobranca "MENSALIDADE"
        string status_da_cobranca "PENDENTE | PAGA | CANCELADA"
    }
    cobranca_matricula {
        uuid id PK
        uuid id_matricula FK
        date data_cobranca
        decimal valor_a_pagar
        string tipo_cobranca "TAXA"
        string status_cobranca
    }
    pagamento {
        uuid id PK
        uuid id_cobranca FK "exactly one of the two"
        uuid id_cobranca_matricula FK
        uuid id_usuario FK "required for cash"
        string metodo_pagamento "DINHEIRO | PIX | CARTAO_*"
        string status_pagamento "APROVADO | RECUSADO"
        decimal valor_a_pagar
        timestamp data_pagamento
    }
    comprovante_pagamento {
        uuid id PK
        uuid id_pagamento FK
        date proxima_renovacao
        timestamp data_hora_pagamento
        decimal valor_pagamento
        string texto_agradecimento
        string cnpj_academia
    }
    aviso {
        bigint id PK
        uuid id_cobranca FK
        string cpf_aluno
        timestamp dia_do_aviso
    }
    usuario {
        uuid id PK
        string nome
        string sobrenome
        string email_login UK
        string senha "BCrypt hash"
        string role "ADMIN | RECEPCIONISTA"
    }
    refresh_token {
        bigint id PK
        uuid id_usuario FK
        string hash_token UK "SHA-256"
        timestamp data_expiracao
        timestamp revogado_em
    }
```

---

## Engenharia de requisitos

Antes de escrever código, escrevi uma especificação ([`Backend Academia Docs.md`](Backend%20Academia%20Docs.md)) e fui revisando ao longo do desenvolvimento:

- **Escopo:** Fase 1 (recepção: alunos, matrículas, cobranças, pagamentos, rotina diária, logs), Fase 2 (biometria, acesso, pessoa extra) e o que fica explicitamente fora (pagamento real, e-mail/WhatsApp, RH).
- **Atores:** recepcionista (= administrador = usuário) e o próprio sistema (rotina diária).
- **Glossário:** definição precisa de cada termo (matrícula, contrato, cobrança, dívida, ativo, bloqueado, cancelado, âncora, rematrícula…), para o código e a spec usarem as mesmas palavras.
- **27 regras de negócio, 19 requisitos funcionais e 8 não funcionais**, por exemplo:
  - o próximo vencimento é calculado pela data de início do plano (âncora) + n ciclos, então o dia 31 cai em 28/02 e depois volta para 31/03;
  - só existe uma cobrança pendente por aluno; a próxima só nasce depois que a anterior é paga;
  - bloqueado com 20 dias de atraso (reversível), cancelado com 50 dias (irreversível);
  - a rotina diária pode rodar mais de uma vez no dia sem duplicar nada;
  - nada é apagado: os registros são cancelados ou encerrados e ficam no histórico.
- **Estado guardado x estado calculado:** decidi quais estados são gravados e quais são derivados, para não ter dado que pode ficar dessincronizado:
  - **guardado:** status da matrícula, da cobrança e do pagamento, data de revogação do token (eventos que aconteceram);
  - **calculado:** contrato "bloqueado", dívida, "aluno pode entrar", token expirado (tudo derivado de datas comparadas com hoje, no fuso de Brasília).

---

## Funcionalidades

- Cadastro do aluno com endereço, matrícula, contrato e cobrança da taxa numa única transação
- Planos mensal, trimestral e semestral; troca de plano, cancelamento e rematrícula (meia taxa)
- Pagamento por PIX, cartão (simulados) ou dinheiro (confirmado pela recepcionista logada); tentativas recusadas ficam registradas
- Comprovante e próxima cobrança gerados automaticamente após um pagamento aprovado
- Rotina diária (07:01, horário de Brasília): registra avisos de contratos bloqueados e cancela matrículas com mais de 50 dias de atraso; idempotente
- Consultas: dívidas por CPF, contratos bloqueados, histórico de pagamentos, planos e matrículas, resumo de contagens
- Autenticação JWT com refresh token em cookie HttpOnly, rotação, detecção de reuso e logout
- Log de auditoria (quem, o quê, antes e depois) enviado ao Loki só depois do commit, guardado por 5 anos
- ID de requisição em todo request (MDC + header `X-Request-ID`), pesquisável no Grafana
- Erros padronizados com `ProblemDetail` (RFC 9457)

---

## Como rodar

**Pré-requisitos:** Java 25 e Docker.

1. Crie um arquivo `.env` na raiz do projeto, a partir do `.env.example`:

   ```properties
   POSTGRES_DATABASE=gym
   POSTGRES_USER=gym
   POSTGRES_PASSWORD=troque-isto
   JWT_KEY=<chave base64 aleatória com pelo menos 32 bytes>
   ADMIN_LOGIN=admin@academia.com
   ADMIN_PASSWORD=troque-isto-tambem
   ```

   Para gerar a chave: `openssl rand -base64 32`

2. Suba o PostgreSQL, o Loki e o Grafana:

   ```bash
   docker compose up -d
   ```

3. Rode a aplicação. O perfil `dev` é o padrão (use `prod` para a configuração de segurança completa). Ao subir, o Flyway cria o schema e, se ainda não existir admin, o primeiro usuário `ADMIN` é criado com `ADMIN_LOGIN` / `ADMIN_PASSWORD`:

   ```bash
   ./mvnw spring-boot:run
   ```

| O quê | URL |
|---|---|
| API | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/api/swagger-ui/index.html |
| Grafana (admin / admin) | http://localhost:3000 (adicione o Loki como data source em `http://loki:3100`) |

**Testes**

```bash
./mvnw test
```

Os testes unitários rodam sem banco. O teste de integração (`contextLoads`) sobe um PostgreSQL com Testcontainers, então o Docker precisa estar rodando.

---

## Limitações

- **A descrição de saúde não é criptografada** (a RNF02 foi atendida só em parte): fica em texto puro, mas nunca é devolvida pela API nem escrita nos logs.
- Depois do logout, o access token atual continua válido até expirar (validade curta de propósito); só o refresh token é revogado.
- Os pagamentos são simulados; comprovantes e avisos são apenas registrados (sem e-mail ou WhatsApp).
- A Fase 2 (biometria, acesso, pessoa extra) não foi implementada.
- Roda apenas localmente; o Grafana usa as credenciais padrão.
- Poucos testes, focados nos fluxos críticos (pagamentos, tokens, cálculo de vencimento).

---

## O que eu aprendi

Esse projeto me levou bem além do CRUD, e muita coisa eu aprendi errando primeiro:

- **Requisitos antes do código:** escrever a spec, o glossário e as regras primeiro mostrou contradições cedo; separar estado guardado de estado calculado eliminou uma classe inteira de bugs.
- **Banco como última linha de defesa:** CHECK constraints, índices únicos parciais (uma matrícula ativa por aluno, uma cobrança pendente) e versionamento com Flyway, incluindo descobrir que um underscore a menos no nome do arquivo faz o Flyway ignorá-lo sem avisar.
- **Tempo é uma dependência:** injetar um `Clock` com fuso fixo, ler o "agora" uma vez por operação, e por que misturar UTC com `LocalDateTime` local desloca toda comparação em 3 horas.
- **Transações:** regras de rollback, `noRollbackFor` para o pagamento recusado continuar gravado, ordem do `flush`, e eventos `AFTER_COMMIT` para a auditoria nunca registrar algo que sofreu rollback.
- **Segurança:** JWT é stateless e não pode ser revogado, daí o refresh token guardado como hash, com rotação e detecção de reuso; cookies HttpOnly / Secure / SameSite; hash (BCrypt, SHA-256) x criptografia (AES); os matchers do Spring Security ignoram o context path.
- **Observabilidade:** logs estruturados em JSON, MDC, correlação de requisições, labels de baixa cardinalidade no Loki, e separar logs técnicos de uma trilha de auditoria com retenção própria.
- **Testes:** isolar regras de negócio com Mockito, Testcontainers para testar com banco real, e como um teste encontrou um `NullPointerException` que quebrava todo pagamento de taxa de matrícula.
- **Organização por domínio:** reorganizar de camadas (controller / service / repository) para domínios (student, matricula, financy, user).
