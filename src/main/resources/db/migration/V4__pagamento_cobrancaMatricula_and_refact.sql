CREATE TABLE cobranca_matricula  (
    id UUID not null,
    id_matricula uuid not null,
    data_cobranca DATE NOT NULL,
    valor_a_pagar DECIMAL(10,2) NOT NULL,
    tipo_cobranca VARCHAR(30) NOT NULL,
    status_cobranca VARCHAR(30) NOT NULL,

    CONSTRAINT pk_cobranca_matricula PRIMARY KEY (id),
    CONSTRAINT fk_matricula FOREIGN KEY (id_matricula) REFERENCES matricula (id),
    CONSTRAINT ck_cobranca_matricula_tipo_cobranca CHECK (tipo_cobranca IN ('TAXA')),
    CONSTRAINT ck_cobranca_matricula_status_cobranca CHECK (status_cobranca IN('PAGA', 'PENDENTE', 'CANCELADA'))

);


CREATE TABLE pagamento (
    id UUID not null,
    id_cobranca uuid,
    id_cobranca_matricula uuid,
    metodo_pagamento VARCHAR(30) NOT NULL,
    status_pagamento VARCHAR(30) NOT NULL,
    valor_a_pagar DECIMAL(10,2) NOT NULL,
    data_pagamento TIMESTAMP(6) WITHOUT TIME ZONE NOT NULL ,

    CONSTRAINT pk_pagamento PRIMARY KEY(id),
    CONSTRAINT fk_cobranca FOREIGN KEY (id_cobranca) REFERENCES cobranca (id),
    CONSTRAINT fk_cobranca_matricula FOREIGN KEY (id_cobranca_matricula) REFERENCES cobranca_matricula (id),
    CONSTRAINT ck_pagamento_metodo_pagamento CHECK (metodo_pagamento IN ('DINHEIRO','CARTAO_DEBITO','CARTAO_CREDITO','PIX')),
    CONSTRAINT ck_status_pagamento CHECK (status_pagamento IN('APROVADO', 'RECUSADO')),
    CONSTRAINT ck_id_cobranca_id_cobranca_matricula CHECK((id_cobranca IS NULL) <> (id_cobranca_matricula IS NULL))
);

ALTER TABLE cobranca DROP CONSTRAINT ck_cobranca_tipo_plano;

ALTER TABLE cobranca ADD CONSTRAINT ck_cobranca_tipo_plano CHECK (cobranca.tipo_de_cobranca IN  ('MENSALIDADE'));