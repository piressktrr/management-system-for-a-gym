CREATE TABLE comprovante_pagamento
(
    id                  UUID                                                  NOT NULL,
    id_pagamento        UUID                                                  NOT NULL,
    texto_agradecimento varchar(100) DEFAULT 'Obrigado pela confiança em nossa academia!!' NOT NULL,
    proxima_renovacao   date                                                  NOT NULL,
    data_hora_pagamento TIMESTAMP(6) WITHOUT TIME ZONE                        NOT NULL,
    valor_pagamento     DECIMAL                                               NOT NULL,
    cnpj_academia       varchar(100) DEFAULT '64.261.115/0001-12'                          NOT NULL,
    CONSTRAINT pk_comprovante_pagamento PRIMARY KEY (id)
);


ALTER TABLE comprovante_pagamento
    ADD CONSTRAINT fk_comprovante_pagamento_on_id_pagamento FOREIGN KEY (id_pagamento) REFERENCES pagamento (id);

