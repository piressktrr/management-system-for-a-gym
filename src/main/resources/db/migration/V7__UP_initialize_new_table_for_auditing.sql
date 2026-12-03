CREATE TABLE aluno_aud
(
    rev             INTEGER NOT NULL,
    revtype         SMALLINT,
    id              UUID    NOT NULL,
    id_endereco     UUID,
    cpf             VARCHAR(11),
    nome            VARCHAR(100),
    sobrenome       VARCHAR(100),
    sexo            VARCHAR(30),
    data_nascimento date,
    telefone        VARCHAR(11),
    email           VARCHAR(254),
    CONSTRAINT pk_aluno_aud PRIMARY KEY (rev, id)
);

CREATE TABLE endereco_aud
(
    rev         INTEGER NOT NULL,
    revtype     SMALLINT,
    id          UUID    NOT NULL,
    rua         VARCHAR(100),
    numero      VARCHAR(10),
    complemento VARCHAR(50),
    bairro      VARCHAR(100),
    municipio   VARCHAR(100),
    estado      VARCHAR(2),
    pais        VARCHAR(60),
    cep         VARCHAR(8),
    CONSTRAINT pk_endereco_aud PRIMARY KEY (rev, id)
);

ALTER TABLE aluno_aud
    ADD CONSTRAINT FK_ALUNO_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);

ALTER TABLE endereco_aud
    ADD CONSTRAINT FK_ENDERECO_AUD_ON_REV FOREIGN KEY (rev) REFERENCES revinfo (rev);